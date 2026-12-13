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
    vec3 historyColor = texture(HistorySampler, historyUv).rgb;
    vec3 minColor = vec3(1.0);
    vec3 maxColor = vec3(0.0);
    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            vec2 uv = clamp(texCoord + vec2(x, y) * InverseSize, vec2(0.001), vec2(0.999));
            vec3 sampleColor = texture(SceneSampler, uv).rgb;
            minColor = min(minColor, sampleColor);
            maxColor = max(maxColor, sampleColor);
        }
    }
    vec3 stableHistory = clamp(historyColor, minColor, maxColor);
    fragColor = vec4(mix(currentColor.rgb, stableHistory, clamp(HistoryWeight, 0.0, 0.92)), currentColor.a);
}
