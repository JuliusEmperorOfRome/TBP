package tbp;

import java.nio.IntBuffer;
import java.io.IOException;
import java.nio.ByteBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.system.MemoryStack;
import static org.lwjgl.system.MemoryStack.stackPush;
import static org.lwjgl.stb.STBImage.*;
import static org.lwjgl.opengl.GL33.*;

public class Tileset {
    public static final int EMPTY_TILE = 0;
    public static final int CHECKPOINT_TILE = 1;
    public static final int FINISH_TILE = 2;
    public static final int START_TILE = 4;
    public static final int COLLISION_BOUND = 8;
    static public record UV(float left, float right, float top, float bottom) {
    }

    private final int texture;
    public final float inv_width_tiles, inv_height_tiles;
    public final int width_tiles, height_tiles;
    public final int width_pixels, height_pixels;

    public Tileset(String fpath, int tile_size) {
        this(fpath, tile_size, tile_size);
    }

    public Tileset(String fpath, int tile_width, int tile_height) {
        try (MemoryStack stack = stackPush()) {
            IntBuffer width = stack.mallocInt(1);
            IntBuffer height = stack.mallocInt(1);
            IntBuffer channels = stack.mallocInt(1);
            byte[] image_data = getClass().getResourceAsStream(fpath).readAllBytes();
            ByteBuffer image = BufferUtils.createByteBuffer(image_data.length);
            image.put(image_data);
            image.flip();
            ByteBuffer img = stbi_load_from_memory(image, width, height, channels, 4);
            if (img == null) {
                throw new RuntimeException("Failed to load " + fpath);
            }
            if (channels.get(0) < 3) {
                throw new RuntimeException(fpath + " had less than 3 channels");
            }

            width_pixels = width.get(0);
            height_pixels = height.get(0);
            width_tiles = width.get(0) / tile_width;
            height_tiles = height.get(0) / tile_height;
            inv_width_tiles = 1.f / width_tiles;
            inv_height_tiles = 1.f / height_tiles;

            if (width_pixels % tile_width != 0) {
                System.err.println("WARNING: bad tileset width");
            }
            if (height_pixels % tile_height != 0) {
                System.err.println("WARNING: bad tileset height");
            }

            texture = glGenTextures();
            glBindTexture(GL_TEXTURE_2D, texture);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
            var format = channels.get(0) == 3 ? GL_RGB : GL_RGBA;
            glTexImage2D(GL_TEXTURE_2D, 0, format, width_pixels, height_pixels, 0,
                    format, GL_UNSIGNED_BYTE, img);
        } catch(IOException e) {
            throw new RuntimeException("failed to load " + fpath, e);
        }
    }

    public static int makeTileID(int x, int y) {
        if(x < 0 || x > 0xFFFF || y < 0 || y > 0xFFFF)
            throw new RuntimeException("Bad tileid requested");
        return y | (x << 16);
    }

    public UV getUV(int tileid) {
        int x = tileid >>> 16;
        int y = tileid & 0xFFFF;
        float bottom = y * inv_height_tiles;
        float left = x * inv_width_tiles;
        return new UV(left, left + inv_width_tiles, bottom + inv_height_tiles, bottom);
    }

    public void bind() {
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, texture);
    }

    public void release() {
        glDeleteTextures(texture);
    }
}
