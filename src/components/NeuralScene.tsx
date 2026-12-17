import { useEffect, useRef, useState } from "react";
import * as THREE from "three";
import { OrbitControls } from "three/addons/controls/OrbitControls.js";

export type NeuralNode = { id: string; sex: "male" | "female"; x: number; y: number; z: number };
export type NeuralEdge = { source: string; target: string; weight: number };
export type NeuralGraph = { nodes: NeuralNode[]; edges: NeuralEdge[]; metadata: Record<string, unknown> };

function disposeScene(scene: THREE.Scene) {
  scene.traverse((item) => {
    if (item instanceof THREE.Mesh || item instanceof THREE.Points || item instanceof THREE.LineSegments) {
      item.geometry.dispose();
      if (Array.isArray(item.material)) item.material.forEach((material) => material.dispose());
      else item.material.dispose();
    }
  });
}

function createSceneContent(scene: THREE.Scene, graph: NeuralGraph | null) {
  const group = new THREE.Group();
  if (!graph?.nodes.length) {
    const rings = [
      [1.4, 0x72e3dd, [0.4, 0.1, 0.2]],
      [1.08, 0xa48cff, [1.2, 0.8, 0.4]],
      [0.72, 0x72e3dd, [0.1, 1.1, 0.8]]
    ] as const;
    rings.forEach(([radius, color, rotation]) => {
      const mesh = new THREE.Mesh(
        new THREE.TorusGeometry(radius, 0.006, 8, 144),
        new THREE.MeshBasicMaterial({ color, wireframe: true, transparent: true, opacity: 0.68 })
      );
      mesh.rotation.set(rotation[0], rotation[1], rotation[2]);
      group.add(mesh);
    });
    group.add(new THREE.Mesh(
      new THREE.IcosahedronGeometry(0.42, 2),
      new THREE.MeshBasicMaterial({ color: 0x72e3dd, wireframe: true, transparent: true, opacity: 0.32 })
    ));
    scene.add(group);
    return group;
  }

  const nodes = graph.nodes.slice(0, 100000);
  const nodeIndex = new Map<string, number>();
  const min = [Infinity, Infinity, Infinity];
  const max = [-Infinity, -Infinity, -Infinity];
  for (const node of nodes) {
    min[0] = Math.min(min[0], node.x); max[0] = Math.max(max[0], node.x);
    min[1] = Math.min(min[1], node.y); max[1] = Math.max(max[1], node.y);
    min[2] = Math.min(min[2], node.z); max[2] = Math.max(max[2], node.z);
  }
  const center = min.map((value, index) => (value + max[index]) / 2);
  const scale = 4.8 / Math.max(max[0] - min[0], max[1] - min[1], max[2] - min[2], 1e-6);
  const positions = new Float32Array(nodes.length * 3);
  const colors = new Float32Array(nodes.length * 3);

  nodes.forEach((node, index) => {
    nodeIndex.set(node.id, index);
    const offset = index * 3;
    positions[offset] = (node.x - center[0]) * scale;
    positions[offset + 1] = (node.y - center[1]) * scale;
    positions[offset + 2] = (node.z - center[2]) * scale;
    const color = new THREE.Color(node.sex === "male" ? 0x72e3dd : 0xa48cff);
    colors[offset] = color.r;
    colors[offset + 1] = color.g;
    colors[offset + 2] = color.b;
  });

  const pointGeometry = new THREE.BufferGeometry();
  pointGeometry.setAttribute("position", new THREE.BufferAttribute(positions, 3));
  pointGeometry.setAttribute("color", new THREE.BufferAttribute(colors, 3));
  group.add(new THREE.Points(pointGeometry, new THREE.PointsMaterial({
    size: 0.018, sizeAttenuation: true, vertexColors: true, transparent: true, opacity: 0.94, depthWrite: false
  })));

  const linePositions: number[] = [];
  graph.edges.slice(0, 180000).forEach((edge) => {
    const source = nodeIndex.get(edge.source);
    const target = nodeIndex.get(edge.target);
    if (source === undefined || target === undefined) return;
    const a = source * 3;
    const b = target * 3;
    linePositions.push(positions[a], positions[a + 1], positions[a + 2], positions[b], positions[b + 1], positions[b + 2]);
  });
  if (linePositions.length) {
    const lineGeometry = new THREE.BufferGeometry();
    lineGeometry.setAttribute("position", new THREE.Float32BufferAttribute(linePositions, 3));
    group.add(new THREE.LineSegments(lineGeometry, new THREE.LineBasicMaterial({
      color: 0x71859f, transparent: true, opacity: 0.13, depthWrite: false
    })));
  }
  scene.add(group);
  return group;
}

export default function NeuralScene({ graph }: { graph: NeuralGraph | null }) {
  const hostRef = useRef<HTMLDivElement>(null);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    const host = hostRef.current;
    if (!host) return;
    let renderer: THREE.WebGLRenderer;
    try {
      renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true, powerPreference: "low-power" });
    } catch {
      setFailed(true);
      return;
    }

    setFailed(false);
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.6));
    renderer.setClearColor(0x080b12, 0);
    renderer.outputColorSpace = THREE.SRGBColorSpace;
    host.replaceChildren(renderer.domElement);

    const scene = new THREE.Scene();
    const camera = new THREE.PerspectiveCamera(38, 1, 0.1, 100);
    camera.position.set(0, 0, 8);
    const controls = new OrbitControls(camera, renderer.domElement);
    controls.enableDamping = true;
    controls.dampingFactor = 0.045;
    controls.enablePan = false;
    controls.autoRotate = true;
    controls.autoRotateSpeed = 0.42;
    controls.minDistance = 3;
    controls.maxDistance = 18;

    const content = createSceneContent(scene, graph);
    const resize = () => {
      const width = Math.max(host.clientWidth, 1);
      const height = Math.max(host.clientHeight, 1);
      camera.aspect = width / height;
      camera.updateProjectionMatrix();
      renderer.setSize(width, height, false);
    };
    const observer = new ResizeObserver(resize);
    observer.observe(host);
    resize();
    renderer.setAnimationLoop(() => {
      if (!graph?.nodes.length) content.rotation.y += 0.0014;
      controls.update();
      renderer.render(scene, camera);
    });

    return () => {
      observer.disconnect();
      renderer.setAnimationLoop(null);
      controls.dispose();
      disposeScene(scene);
      renderer.dispose();
      host.replaceChildren();
    };
  }, [graph]);

  return <div className="neural-scene-shell"><div className="neural-scene-canvas" ref={hostRef} />{failed && <div className="neural-scene-fallback">WebGL indisponível neste dispositivo.</div>}</div>;
}
