import * as THREE from "three";
import { OrbitControls } from "three/addons/controls/OrbitControls.js";
import { GLTFLoader } from "three/addons/loaders/GLTFLoader.js";
import { WORLD_LIMIT } from "./simulation.js";

export class SimulationScene {
  constructor(host) {
    this.host = host;
    this.scene = new THREE.Scene();
    this.scene.background = new THREE.Color("#0a1424");
    this.scene.fog = new THREE.Fog("#0a1424", 23, 48);
    this.camera = new THREE.PerspectiveCamera(43, 1, 0.1, 100);
    this.camera.position.set(18, 18, 20);
    this.renderer = new THREE.WebGLRenderer({ antialias: true, alpha: false, powerPreference: "low-power" });
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.5));
    this.renderer.outputColorSpace = THREE.SRGBColorSpace;
    this.renderer.toneMapping = THREE.ACESFilmicToneMapping;
    this.renderer.toneMappingExposure = 1.2;
    host.appendChild(this.renderer.domElement);
    this.controls = new OrbitControls(this.camera, this.renderer.domElement);
    this.controls.enableDamping = true;
    this.controls.dampingFactor = 0.06;
    this.controls.target.set(0, 0, 0);
    this.controls.minDistance = 12;
    this.controls.maxDistance = 35;
    this.controls.maxPolarAngle = Math.PI * 0.48;
    this.scene.add(new THREE.HemisphereLight(0xa8ccff, 0x17233a, 1.8));
    const key = new THREE.DirectionalLight(0xffffff, 2.2);
    key.position.set(8, 16, 10);
    this.scene.add(key);
    const rim = new THREE.PointLight(0x327fff, 22, 30, 2);
    rim.position.set(-9, 5, -7);
    this.scene.add(rim);
    const redFill = new THREE.PointLight(0xff476a, 12, 24, 2);
    redFill.position.set(8, 4, 7);
    this.scene.add(redFill);
    this.buildArena();
    this.collector = this.createAgent(0x58aaff, 0x123c79, 0.78);
    this.pursuer = this.createAgent(0xff6179, 0x681c38, 0.63);
    this.pickup = this.createPickup();
    this.clock = new THREE.Clock();
    this.resizeObserver = new ResizeObserver(() => this.resize());
    this.resizeObserver.observe(host);
    this.resize();
    this.loadTripoAssets();
    this.animate();
  }

  buildArena() {
    const size = WORLD_LIMIT * 2;
    const floor = new THREE.Mesh(
      new THREE.PlaneGeometry(size, size),
      new THREE.MeshStandardMaterial({ color: 0x111d2f, roughness: 0.88, metalness: 0.18 })
    );
    floor.rotation.x = -Math.PI / 2;
    floor.position.y = -0.82;
    this.scene.add(floor);
    const grid = new THREE.GridHelper(size, 24, 0x345174, 0x1e3048);
    grid.position.y = -0.805;
    this.scene.add(grid);
    const outline = new THREE.LineSegments(
      new THREE.EdgesGeometry(new THREE.BoxGeometry(size, 1.2, size)),
      new THREE.LineBasicMaterial({ color: 0x3b6a95, transparent: true, opacity: 0.8 })
    );
    outline.position.y = -0.2;
    this.scene.add(outline);
    const wallMaterial = new THREE.MeshStandardMaterial({ color: 0x1d3652, transparent: true, opacity: 0.48, roughness: 0.55, metalness: 0.25 });
    const walls = [
      [size, 1.2, 0.18, 0, -0.2, -WORLD_LIMIT],
      [size, 1.2, 0.18, 0, -0.2, WORLD_LIMIT],
      [0.18, 1.2, size, -WORLD_LIMIT, -0.2, 0],
      [0.18, 1.2, size, WORLD_LIMIT, -0.2, 0]
    ];
    for (const [w, h, d, x, y, z] of walls) {
      const wall = new THREE.Mesh(new THREE.BoxGeometry(w, h, d), wallMaterial);
      wall.position.set(x, y, z);
      this.scene.add(wall);
    }
    const centerRing = new THREE.Mesh(
      new THREE.RingGeometry(2.8, 2.84, 80),
      new THREE.MeshBasicMaterial({ color: 0x375b82, transparent: true, opacity: 0.28, side: THREE.DoubleSide })
    );
    centerRing.rotation.x = -Math.PI / 2;
    centerRing.position.y = -0.79;
    this.scene.add(centerRing);
    const gridMarks = new THREE.Group();
    const markMaterial = new THREE.MeshBasicMaterial({ color: 0x37638d, transparent: true, opacity: 0.55 });
    for (let i = -10; i <= 10; i += 2) {
      for (const z of [-WORLD_LIMIT + 0.08, WORLD_LIMIT - 0.08]) {
        const mark = new THREE.Mesh(new THREE.BoxGeometry(0.3, 0.035, 0.035), markMaterial);
        mark.position.set(i, -0.18, z);
        gridMarks.add(mark);
      }
      for (const x of [-WORLD_LIMIT + 0.08, WORLD_LIMIT - 0.08]) {
        const mark = new THREE.Mesh(new THREE.BoxGeometry(0.035, 0.035, 0.3), markMaterial);
        mark.position.set(x, -0.18, i);
        gridMarks.add(mark);
      }
    }
    this.scene.add(gridMarks);
  }

  createAgent(color, emissive, radius) {
    const group = new THREE.Group();
    const material = new THREE.MeshStandardMaterial({ color, emissive, emissiveIntensity: 1.15, roughness: 0.23, metalness: 0.52 });
    const sphere = new THREE.Mesh(new THREE.SphereGeometry(radius, 32, 24), material);
    sphere.castShadow = true;
    sphere.userData.fallback = true;
    group.add(sphere);
    const ring = new THREE.Mesh(
      new THREE.TorusGeometry(radius + 0.15, 0.035, 8, 48),
      new THREE.MeshBasicMaterial({ color, transparent: true, opacity: 0.82 })
    );
    ring.rotation.x = Math.PI / 2;
    ring.position.y = -0.54;
    group.add(ring);
    const halo = new THREE.Mesh(
      new THREE.TorusGeometry(radius + 0.32, 0.012, 6, 64),
      new THREE.MeshBasicMaterial({ color, transparent: true, opacity: 0.42 })
    );
    halo.rotation.x = Math.PI / 2;
    halo.position.y = -0.57;
    group.add(halo);
    const light = new THREE.PointLight(color, 3.4, 4.6, 2);
    light.position.y = 0.05;
    group.add(light);
    this.scene.add(group);
    group.userData.baseRadius = radius;
    return group;
  }

  createPickup() {
    const group = new THREE.Group();
    const material = new THREE.MeshStandardMaterial({ color: 0xffd778, emissive: 0xa96817, emissiveIntensity: 1.5, roughness: 0.27, metalness: 0.52 });
    const cube = new THREE.Mesh(new THREE.BoxGeometry(0.58, 0.58, 0.58), material);
    cube.castShadow = true;
    group.add(cube);
    const glow = new THREE.Mesh(
      new THREE.BoxGeometry(0.82, 0.82, 0.82),
      new THREE.MeshBasicMaterial({ color: 0xffc85e, wireframe: true, transparent: true, opacity: 0.48 })
    );
    group.add(glow);
    const light = new THREE.PointLight(0xffbd56, 4, 5, 2);
    group.add(light);
    this.scene.add(group);
    return group;
  }

  async loadTripoAssets() {
    const loader = new GLTFLoader();
    const assets = [
      ["collector", "./public/models/collector.glb", this.collector],
      ["pursuer", "./public/models/pursuer.glb", this.pursuer],
      ["pickup", "./public/models/energy-cell.glb", this.pickup]
    ];
    for (const [name, url, target] of assets) {
      try {
        const gltf = await loader.loadAsync(url);
        const model = gltf.scene;
        const bounds = new THREE.Box3().setFromObject(model);
        const size = new THREE.Vector3();
        bounds.getSize(size);
        const longest = Math.max(size.x, size.y, size.z, 0.001);
        const targetSize = name === "pickup" ? 0.95 : target.userData.baseRadius * 2.1;
        model.scale.setScalar(targetSize / longest);
        const center = new THREE.Vector3();
        bounds.getCenter(center);
        model.position.sub(center.multiplyScalar(targetSize / longest));
        for (const child of [...target.children]) {
          if (child.userData.fallback || name === "pickup") {
            if (child.geometry) child.geometry.dispose();
            target.remove(child);
          }
        }
        target.add(model);
      } catch {
        // Primitive geometry remains active when no Tripo model has been generated yet.
      }
    }
  }

  update(state, time) {
    this.collector.position.set(state.collector.x, 0, state.collector.z);
    this.pursuer.position.set(state.pursuer.x, 0, state.pursuer.z);
    this.pickup.position.set(state.pickup.x, 0.05 + Math.sin(time * 2.5) * 0.1, state.pickup.z);
    this.collector.rotation.y += 0.006;
    this.pursuer.rotation.y -= 0.008;
    this.pickup.rotation.set(time * 0.32, time * 0.75, time * 0.2);
    const energyRatio = state.energy / 250;
    this.collector.scale.setScalar(0.92 + energyRatio * 0.08);
  }

  resize() {
    const width = Math.max(1, this.host.clientWidth);
    const height = Math.max(1, this.host.clientHeight);
    this.camera.aspect = width / height;
    this.camera.updateProjectionMatrix();
    this.renderer.setSize(width, height, false);
  }

  animate() {
    this.animationFrame = requestAnimationFrame(() => this.animate());
    this.controls.update();
    this.renderer.render(this.scene, this.camera);
  }

  dispose() {
    cancelAnimationFrame(this.animationFrame);
    this.resizeObserver.disconnect();
    this.controls.dispose();
    this.renderer.dispose();
    this.renderer.domElement.remove();
  }
}
