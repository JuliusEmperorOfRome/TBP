package tbp.editor;

import static org.lwjgl.glfw.GLFW.*;

import java.io.File;
import java.nio.file.Paths;

import tbp.*;
import tbp.game.Game;

import static tbp.Renderer.*;
import static tbp.Tileset.makeTileID;
import static tbp.editor.Constants.*;

public class Editor implements RenderTarget {

    private class Point implements Position {
        public float x, y;

        Point() {
        }

        Point(float x, float y) {
            this.x = x;
            this.y = y;
        }

        public float x() {
            return x;
        }

        public float y() {
            return y;
        }
    }

    private Renderer renderer;
    private ArrayListMap map;
    private File save_file;
    private Point camera, cursor;
    private int cursorIndex = AIR_CURSOR_INDEX, selectorIndex;
    private boolean tab_last_frame;
    private int startX, startY;
    private tbp.layers.Player cursorLayer, selector1, selector2, selector3;

    public Editor(ArrayListMap map, Renderer renderer, File save_file) {
        glfwSetInputMode(renderer.GlfwHandle(), GLFW_CURSOR, GLFW_CURSOR_HIDDEN);
        this.map = map;
        this.renderer = renderer;
        this.save_file = save_file;
        this.camera = new Point(7.5f, 3.5f);
        this.cursor = new Point();
        var start = map.getStart();
        startX = start.x;
        startY = start.y;
    }

    public Layer[] createLayers() {
        Tileset tileset = new Tileset(Paths.get("res/tiles.png").toAbsolutePath().toString(), Renderer.TILE_SIZE);
        var gridmap = new Map() {
            public int getTile(int x, int y) {
                return (x >= 0 && y >= 0) ? 3 : 0;
            }
        };
        this.cursorLayer = new tbp.layers.Player(tileset, CURSOR_TILES);
        cursorLayer.setFrame(cursorIndex);
        return new Layer[] {
                new tbp.layers.Camera(camera, cursor),
                new tbp.layers.Background(0.529f, 0.808f, 0.922f),
                new tbp.layers.Tiles(camera, tileset, map),
                new tbp.layers.Tiles(camera, tileset, gridmap),
                this.cursorLayer,
                new tbp.layers.StaticCamera(0, 0, -8, 3.5f),
                new tbp.layers.Player(tileset, new int[] { makeTileID(0, 3) }),
                new tbp.layers.StaticCamera(0, 0, -7, 3.5f),
                (selector1 = new tbp.layers.Player(tileset, SELECTOR1)),
                new tbp.layers.StaticCamera(0, 0, -6, 3.5f),
                (selector2 = new tbp.layers.Player(tileset, SELECTOR2)),
                new tbp.layers.StaticCamera(0, 0, -5, 3.5f),
                (selector3 = new tbp.layers.Player(tileset, SELECTOR3)),
        };
    }

    private void tryPlaceTile(int x, int y) {
        if (x < 0 || y < 0)
            return;
        int tile = cursorIndex == AIR_CURSOR_INDEX
                ? Tileset.EMPTY_TILE
                : CURSOR_TILES[cursorIndex];
        map.setTile(x, y, tile);
    }

    private void selectTile(int selector) {
        if (selector == 0) {
            cursorIndex = AIR_CURSOR_INDEX;
        } else {
            cursorIndex = selectorIndex + (selector - 1) * SELECTOR_SIZE;
        }

        cursorLayer.setFrame(cursorIndex);
    }

    public void update() {
        var window = renderer.GlfwHandle();
        if (glfwGetKey(window, GLFW_KEY_ENTER) == GLFW_PRESS) {
            renderer.run(new Game(renderer, map.toArrayMap()));
            glfwSetWindowShouldClose(window, false);
        }
        final var cam_speed = 0.125f;
        if (glfwGetKey(window, GLFW_KEY_A) == GLFW_PRESS)
            camera.x -= cam_speed;
        if (glfwGetKey(window, GLFW_KEY_D) == GLFW_PRESS)
            camera.x += cam_speed;
        if (glfwGetKey(window, GLFW_KEY_W) == GLFW_PRESS)
            camera.y += cam_speed;
        if (glfwGetKey(window, GLFW_KEY_S) == GLFW_PRESS)
            camera.y -= cam_speed;

        if (glfwGetKey(window, GLFW_KEY_TAB) == GLFW_PRESS) {
            if (!tab_last_frame) {
                selectorIndex += 1;
                if (selectorIndex == SELECTOR_SIZE)
                    selectorIndex = 0;
                selector1.setFrame(selectorIndex);
                selector2.setFrame(selectorIndex);
                selector3.setFrame(selectorIndex);
                tab_last_frame = true;
            }
        } else
            tab_last_frame = false;

        var xbuf = new double[1];
        var ybuf = new double[1];
        glfwGetCursorPos(window, xbuf, ybuf);
        float x = (float) xbuf[0];
        float y = (float) ybuf[0];
        final float XSCALE = ((float) WIDTH_TILES) / WIDTH;
        final float YSCALE = ((float) HEIGHT_TILES) / HEIGHT;
        x = (x - WIDTH / 2) * XSCALE;
        y = (HEIGHT / 2 - y) * YSCALE;
        cursor.x = camera.x + x;
        cursor.y = camera.y + y;

        if (glfwGetMouseButton(window, GLFW_MOUSE_BUTTON_LEFT) == GLFW_PRESS) {
            final int tile_px = TILE_SIZE * SCALE;
            if (xbuf[0] < 4 * tile_px && ybuf[0] < 1.5f * tile_px) {
                selectTile((int) Math.floor(xbuf[0] / tile_px));
            } else
                tryPlaceTile((int) Math.floor(cursor.x), (int) Math.ceil(cursor.y));
        }
    }

    public void teardown() {
        map.write_to_file(save_file);
    }
}
