package dev.nexusrender.render;

import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;

public final class GpuCapabilities {
    public static String summary() {
        try {
            var caps = GL.getCapabilities();
            int maxTexture = GL11.glGetInteger(GL11.GL_MAX_TEXTURE_SIZE);
            String api = caps.OpenGL43 ? "GL 4.3" : caps.OpenGL33 ? "GL 3.3" : caps.OpenGL30 ? "GL 3.0" : "GL 2.x";
            String floatTarget = caps.OpenGL30 || caps.GL_ARB_texture_float ? "FP32 capable" : "FP32 limited";
            return api + " / " + maxTexture + "px / " + floatTarget;
        } catch (IllegalStateException | NullPointerException ignored) {
            return "OpenGL context unavailable";
        }
    }

    private GpuCapabilities() {}
}
