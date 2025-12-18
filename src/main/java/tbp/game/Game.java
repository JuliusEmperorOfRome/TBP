package tbp.game;

import static org.lwjgl.glfw.GLFW.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

import tbp.*;
import tbp.Renderer.*;

public class Game implements RenderTarget {
    private Renderer renderer;
    private Player player;
    private Camera camera;
    private Map map;
    private final ControlScript controlScript;

    public Renderer.Layer[] createLayers() {
        if (controlScript == null) {
            glfwSetKeyCallback(renderer.GlfwHandle(), (window, key, scancode, action, mods) -> {

                if (action == GLFW_PRESS) {
                    switch (key) {
                        case GLFW_KEY_R:
                            player.respawn();
                            break;
                        case GLFW_KEY_SPACE:
                            player.jump();
                            break;
                    }
                }
            });
        }

        Tileset tileset = new Tileset(Paths.get("res/tiles.png").toAbsolutePath().toString(), Renderer.TILE_SIZE);
        return new Renderer.Layer[] {
                new tbp.layers.Camera(camera, player),
                new tbp.layers.Background(0.529f, 0.808f, 0.922f),
                new tbp.layers.Tiles(this.camera, tileset, this.map),
                player.makeLayer(tileset),
                new Timer(),
        };
    }

    public Game(Renderer renderer, ArrayMap map, File script) {
        try {
            this.controlScript = script == null ? null : new ControlScript(script);
        } catch (IOException e) {
            System.err.println(e.getMessage());
            throw new RuntimeException(e);
        }
        this.map = map;
        var start = map.getStartAndMakeCheckpoint();
        this.player = new Player(this.map, start.x + 0.5f, start.y - 0.5f, () -> {
            glfwSetWindowShouldClose(renderer.GlfwHandle(), true);
        });
        this.camera = new Camera(this.player);
        this.renderer = renderer;
    }

    public Game(Renderer renderer, ArrayMap map) {
        this(renderer, map, null);
    }

    public void update() {
        if (controlScript == null) {
            var window = renderer.GlfwHandle();
            if (glfwGetKey(window, GLFW_KEY_A) == GLFW_PRESS) {
                player.goLeft();
            }
            if (glfwGetKey(window, GLFW_KEY_D) == GLFW_PRESS) {
                player.goRight();
            }
        } else {
            controlScript.control(player);
        }
        player.update();
        camera.update();
    }
}
