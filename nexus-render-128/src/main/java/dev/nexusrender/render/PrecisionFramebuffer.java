package dev.nexusrender.render;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class PrecisionFramebuffer implements AutoCloseable {
    public enum Format {
        RGBA32F(128, GL30.GL_RGBA32F, GL11.GL_FLOAT),
        RGBA16F(64, GL30.GL_RGBA16F, GL11.GL_FLOAT),
        RGBA8(32, GL11.GL_RGBA8, GL11.GL_UNSIGNED_BYTE);

        private final int bitsPerPixel;
        private final int internalFormat;
        private final int dataType;

        Format(int bitsPerPixel, int internalFormat, int dataType) {
            this.bitsPerPixel = bitsPerPixel;
            this.internalFormat = internalFormat;
            this.dataType = dataType;
        }

        public int bitsPerPixel() {
            return bitsPerPixel;
        }
    }

    private int framebuffer;
    private int texture;
    private int width;
    private int height;
    private Format format;

    public boolean create(int requestedWidth, int requestedHeight, boolean allow128Bit) {
        close();
        if (requestedWidth < 1 || requestedHeight < 1) return false;

        int oldFramebuffer = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
        int oldTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int maxTexture = GL11.glGetInteger(GL11.GL_MAX_TEXTURE_SIZE);
        int w = Math.min(requestedWidth, maxTexture);
        int h = Math.min(requestedHeight, maxTexture);

        framebuffer = GL30.glGenFramebuffers();
        texture = GL11.glGenTextures();
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12Compat.CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12Compat.CLAMP_TO_EDGE);

        Format[] formats = allow128Bit
                ? new Format[]{Format.RGBA32F, Format.RGBA16F, Format.RGBA8}
                : new Format[]{Format.RGBA16F, Format.RGBA8};

        for (Format candidate : formats) {
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, candidate.internalFormat, w, h, 0,
                    GL11.GL_RGBA, candidate.dataType, 0L);
            GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0,
                    GL11.GL_TEXTURE_2D, texture, 0);
            if (GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER) == GL30.GL_FRAMEBUFFER_COMPLETE) {
                width = w;
                height = h;
                format = candidate;
                GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, oldFramebuffer);
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, oldTexture);
                return true;
            }
        }

        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, oldFramebuffer);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, oldTexture);
        close();
        return false;
    }

    public int framebufferId() { return framebuffer; }
    public int textureId() { return texture; }
    public int width() { return width; }
    public int height() { return height; }
    public Format format() { return format; }

    @Override
    public void close() {
        if (framebuffer != 0) GL30.glDeleteFramebuffers(framebuffer);
        if (texture != 0) GL11.glDeleteTextures(texture);
        framebuffer = 0;
        texture = 0;
        width = 0;
        height = 0;
        format = null;
    }

    private static final class GL12Compat {
        private static final int CLAMP_TO_EDGE = 0x812F;
    }
}
