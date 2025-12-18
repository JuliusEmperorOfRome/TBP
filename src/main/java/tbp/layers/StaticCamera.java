package tbp.layers;

import static tbp.Renderer.*;
import static org.lwjgl.opengl.GL33.*;

/**
 * StaticCamera
 *
 * Sets the active camera for following {@link tbp.Renderer.Layer Layers}.
 */
public class StaticCamera implements Layer {
    private int UBO;

    public StaticCamera(float cx, float cy, float px, float py) {
        this(cx, cy, px, py, NDC_TILE_WIDTH, NDC_TILE_HEIGHT);
    }

    public StaticCamera(float cx, float cy, float px, float py, float ndc_width, float ndc_height) {
        UBO = glGenBuffers();
        glBindBuffer(GL_UNIFORM_BUFFER, UBO);
        glBufferData(GL_UNIFORM_BUFFER, new float[] {
                cx, cy, ndc_width, ndc_height, px, py
        }, GL_STATIC_DRAW);
        glBindBufferBase(GL_UNIFORM_BUFFER, 0, UBO);
    }

    public void draw() {
        glBindBufferBase(GL_UNIFORM_BUFFER, 0, UBO);
    }

    public void teardown() {
        glDeleteBuffers(UBO);
    }

}
