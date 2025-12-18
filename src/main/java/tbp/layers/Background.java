package tbp.layers;

import tbp.Renderer.Layer;

import static org.lwjgl.opengl.GL11.*;

public class Background implements Layer {
    private final float r, g, b;
    public Background(float red, float green, float blue) {
        r = red;
        g = green;
        b = blue;
    }

    public void teardown() {}
    public void draw() {
        glClearColor(r, g, b, 1.0f);
        glClear(GL_COLOR_BUFFER_BIT);
    }
    
}
