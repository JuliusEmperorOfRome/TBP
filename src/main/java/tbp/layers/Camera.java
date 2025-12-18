package tbp.layers;

import tbp.Position;
import static tbp.Renderer.*;
import static org.lwjgl.opengl.GL33.*;

/**
 * Camera
 *
 * Sets the active camera for following {@link tbp.Renderer.Layer Layers}.
 */
public class Camera implements Layer {
    private Position camera, player;
    private int UBO;

    private float[] genUBOData() {
        return new float[] {
                camera.x(), camera.y(),
                NDC_TILE_WIDTH, NDC_TILE_HEIGHT,
                player.x() - 0.5f, player.y(),
        };
    }

    public Camera(Position camera, Position player) {
        this.camera = camera;
        this.player = player;
        UBO = glGenBuffers();
        glBindBuffer(GL_UNIFORM_BUFFER, UBO);
        glBufferData(GL_UNIFORM_BUFFER, genUBOData(), GL_DYNAMIC_DRAW);
        glBindBufferBase(GL_UNIFORM_BUFFER, 0, UBO);
    }

    public void draw() {
        glBindBuffer(GL_UNIFORM_BUFFER, UBO);
        glBufferSubData(GL_UNIFORM_BUFFER, 0, genUBOData());
        glBindBufferBase(GL_UNIFORM_BUFFER, 0, UBO);
    }

    public void teardown() {
        glDeleteBuffers(UBO);
    }

}
