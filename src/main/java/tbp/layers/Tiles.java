package tbp.layers;

import java.nio.file.Paths;

import tbp.*;
import tbp.Renderer.Layer;
import static tbp.Renderer.*;

import static org.lwjgl.opengl.GL33.*;

public class Tiles implements Layer {
    static void write2DVertinfo(float left, float right, float top, float bottom, int index, float[] out) {
        out[index + 0] = left;
        out[index + 1] = top;
        out[index + 2] = left;
        out[index + 3] = bottom;
        out[index + 4] = right;
        out[index + 5] = top;
        out[index + 6] = right;
        out[index + 7] = top;
        out[index + 8] = left;
        out[index + 9] = bottom;
        out[index + 10] = right;
        out[index + 11] = bottom;
    }

    private final Position camera;
    private final Tileset tileset;
    private final Map map;
    private int VAO, VBOpositions, VBOtexcoords, prog;

    private final static int VERTEX_COUNT = 6 * (WIDTH_TILES + 1) * (HEIGHT_TILES + 1);
    private static float[] positions = new float[2 * VERTEX_COUNT];
    private float[] texcoords = new float[2 * VERTEX_COUNT];

    static {
        for (int y = 0; y <= HEIGHT_TILES; ++y) {
            for (int x = 0; x <= WIDTH_TILES; ++x) {
                float left = NDC_TILE_WIDTH * x - 1;
                float right = left + NDC_TILE_WIDTH;
                float top = NDC_TILE_HEIGHT * y - 1;
                float bottom = top + NDC_TILE_HEIGHT;
                int index = 12 * (y * (WIDTH_TILES + 1) + x);
                write2DVertinfo(left, right, top, bottom, index, positions);
            }
        }
    }

    public Tiles(Position camera, Tileset tileset, Map map) {
        this.camera = camera;
        this.tileset = tileset;
        this.map = map;

        initProgram();
        initVertices();
    }

    private void initVertices() {
        VAO = glGenVertexArrays();
        glBindVertexArray(VAO);

        int[] buffers = new int[2];
        glGenBuffers(buffers);
        VBOpositions = buffers[0];
        VBOtexcoords = buffers[1];

        glBindBuffer(GL_ARRAY_BUFFER, VBOpositions);
        glBufferData(GL_ARRAY_BUFFER, positions, GL_STATIC_DRAW);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, 0);

        glBindBuffer(GL_ARRAY_BUFFER, VBOtexcoords);
        glBufferData(GL_ARRAY_BUFFER, texcoords, GL_DYNAMIC_DRAW);
        glEnableVertexAttribArray(1);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 0, 0);

        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);
    }

    private void initProgram() {
        prog = Util.createTexturedProgramFromFile(Paths.get("res/layers/tiles.vert"));
    }

    public void teardown() {
        glDeleteProgram(prog);
        glDeleteVertexArrays(VAO);
        glDeleteBuffers(VBOpositions);
        glDeleteBuffers(VBOtexcoords);
    }

    public void draw() {
        int x_begin = (int) Math.floor(camera.x()) - (Renderer.WIDTH_TILES / 2);
        int y_begin = (int) Math.floor(camera.y()) - (Renderer.HEIGHT_TILES / 2);

        for (int y = 0; y <= HEIGHT_TILES; ++y) {
            for (int x = 0; x <= WIDTH_TILES; ++x) {
                int tile = map.getTile(x + x_begin, y + y_begin);
                var uv = tileset.getUV(tile);
                int index = 12 * (y * (WIDTH_TILES + 1) + x);
                write2DVertinfo(uv.left(), uv.right(), uv.top(), uv.bottom(), index, texcoords);
            }
        }

        glBindBuffer(GL_ARRAY_BUFFER, VBOtexcoords);
        glBufferSubData(GL_ARRAY_BUFFER, 0, texcoords);

        glUseProgram(prog);
        tileset.bind();
        glBindVertexArray(VAO);

        glDrawArrays(GL_TRIANGLES, 0, VERTEX_COUNT);
    }
}
