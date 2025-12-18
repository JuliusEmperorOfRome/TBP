package tbp.layers;

import tbp.*;
import tbp.Renderer.Layer;

import static org.lwjgl.opengl.GL33.*;

import java.nio.file.Paths;

public class Player implements Layer {
    private Tileset tileset;
    private int frame;
    private int VBO, VAO, prog;

    private static float[] genVBOData(Tileset tileset, int[] tiles) {
        float[] data = new float[16 * tiles.length];
        for (int i = 0; i < tiles.length; ++i) {
            var UV = tileset.getUV(tiles[i]);
            data[16 * i + 0] = 0.0f;
            data[16 * i + 1] = 0.0f;
            data[16 * i + 2] = UV.left();
            data[16 * i + 3] = UV.top();
            data[16 * i + 4] = 0.0f;
            data[16 * i + 5] = 1.0f;
            data[16 * i + 6] = UV.left();
            data[16 * i + 7] = UV.bottom();
            data[16 * i + 8] = 1.0f;
            data[16 * i + 9] = 0.0f;
            data[16 * i + 10] = UV.right();
            data[16 * i + 11] = UV.top();
            data[16 * i + 12] = 1.0f;
            data[16 * i + 13] = 1.0f;
            data[16 * i + 14] = UV.right();
            data[16 * i + 15] = UV.bottom();
        }

        return data;
    }

    public Player(Tileset tileset, int[] tiles) {
        this.tileset = tileset;
        initVertices(tiles);
        initProgram();
    }

    public void setFrame(int anim_frame) {
        frame = anim_frame;
    }

    public void teardown() {
        glDeleteBuffers(VBO);
        glDeleteVertexArrays(VAO);
        glDeleteProgram(prog);
    }

    public void draw() {
        glUseProgram(prog);
        tileset.bind();
        glBindVertexArray(VAO);
        glDrawArrays(GL_TRIANGLE_STRIP, 4 * frame, 4);
    }

    private void initVertices(int[] tiles) {
        VAO = glGenVertexArrays();
        glBindVertexArray(VAO);

        VBO = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, VBO);
        glBufferData(GL_ARRAY_BUFFER, genVBOData(tileset, tiles), GL_STATIC_DRAW);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 4, GL_FLOAT, false, 0, 0);

        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);
    }

    private void initProgram() {
        prog = Util.createTexturedProgramFromFile(Paths.get("res/layers/player.vert"));
    }
}
