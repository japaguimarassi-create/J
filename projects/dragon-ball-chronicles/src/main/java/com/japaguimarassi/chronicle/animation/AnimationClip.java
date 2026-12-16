package com.japaguimarassi.chronicle.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AnimationClip {
    public record Keyframe(float time, Vec3f value) {}
    public record BoneChannels(List<Keyframe> position, List<Keyframe> rotation, List<Keyframe> scale) {}
    public record BonePose(Vec3f position, Vec3f rotation, Vec3f scale) {}

    private final float length;
    private final boolean loop;
    private final Map<String, BoneChannels> bones;

    private AnimationClip(float length, boolean loop, Map<String, BoneChannels> bones) {
        this.length = Math.max(0.001f, length);
        this.loop = loop;
        this.bones = Map.copyOf(bones);
    }

    public static AnimationClip read(Reader reader) {
        JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
        float length = root.has("length") ? root.get("length").getAsFloat() : 1.0f;
        boolean loop = !root.has("loop") || root.get("loop").getAsBoolean();
        Map<String, BoneChannels> bones = new LinkedHashMap<>();
        JsonObject sourceBones = root.getAsJsonObject("bones");
        if (sourceBones != null) {
            for (Map.Entry<String, JsonElement> entry : sourceBones.entrySet()) {
                JsonObject source = entry.getValue().getAsJsonObject();
                bones.put(entry.getKey(), new BoneChannels(
                        readChannel(source.getAsJsonArray("position")),
                        readChannel(source.getAsJsonArray("rotation")),
                        readChannel(source.getAsJsonArray("scale"))
                ));
            }
        }
        return new AnimationClip(length, loop, bones);
    }

    private static List<Keyframe> readChannel(JsonArray array) {
        if (array == null) return List.of();
        List<Keyframe> frames = new ArrayList<>();
        for (JsonElement element : array) {
            JsonObject frame = element.getAsJsonObject();
            JsonArray values = frame.getAsJsonArray("value");
            frames.add(new Keyframe(frame.get("time").getAsFloat(),
                    new Vec3f(values.get(0).getAsFloat(), values.get(1).getAsFloat(), values.get(2).getAsFloat())));
        }
        frames.sort(Comparator.comparingDouble(Keyframe::time));
        return List.copyOf(frames);
    }

    public Map<String, BonePose> sample(float elapsedSeconds) {
        float time = loop ? elapsedSeconds % length : Math.min(elapsedSeconds, length);
        Map<String, BonePose> result = new LinkedHashMap<>();
        bones.forEach((name, channels) -> result.put(name, new BonePose(
                sampleChannel(channels.position(), time, Vec3f.ZERO),
                sampleChannel(channels.rotation(), time, Vec3f.ZERO),
                sampleChannel(channels.scale(), time, Vec3f.ONE)
        )));
        return result;
    }

    private static Vec3f sampleChannel(List<Keyframe> frames, float time, Vec3f fallback) {
        if (frames.isEmpty()) return fallback;
        if (time <= frames.get(0).time()) return frames.get(0).value();
        for (int i = 1; i < frames.size(); i++) {
            Keyframe next = frames.get(i);
            if (time <= next.time()) {
                Keyframe previous = frames.get(i - 1);
                float span = Math.max(0.0001f, next.time() - previous.time());
                return Vec3f.lerp(previous.value(), next.value(), (time - previous.time()) / span);
            }
        }
        return frames.get(frames.size() - 1).value();
    }

    public float length() { return length; }
    public boolean loops() { return loop; }
    public Map<String, BoneChannels> bones() { return bones; }
}