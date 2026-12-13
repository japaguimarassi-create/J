#version 150

uniform sampler2D SceneSampler;
uniform sampler2D HistorySampler;
uniform sampler2D MotionSampler;
uniform vec2 InverseSize;
uniform float HistoryWeight;
uniform float MotionScale;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 currentColor = texture(SceneSampler, texCoord);
    vec2 motion = texture(MotionSampler, texCoord).xy * MotionScale;
    vec2 historyUv = clamp(texCoord - motion, vec2(0.001), vec2(0.999));
    vec4 historyColor = texture(HistorySampler, historyUv);
    vec3 neighborhoodMin = vec3(1.0);
    vec3 neighborhoodMax = vec3(0.0);
    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            vec2 uv = clamp(texCoord + vec2(x, y) * InverseSize, vec2(0.001), vec2(0.999));
            vec3 sampleColor = texture(SceneSampler, uv).rgb;
            neighborhoodMin = min(neighborhoodMin, sampleColor);
            neighborhoodMax = max(neighborhoodMax, sampleColor);
        }
    }
    vec3 clampedHistory = clamp(historyColor.rgb, neighborhoodMin, neighborhoodMax);
    fragColor = vec4(mix(currentColor.rgb, clampedHistory, clamp(HistoryWeight, 0.0, 0.92)), currentColor.a);
}
