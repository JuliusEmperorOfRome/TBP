package tbp;

import static org.lwjgl.glfw.GLFW.glfwSetWindowShouldClose;

import java.io.File;
import java.nio.file.Paths;

import tbp.editor.Editor;
import tbp.game.Game;

public class Main implements Renderer.RenderTarget {
    private static final String[] LEVELS = {
            "res/level1.map",
            "res/level2.map",
            "res/level3.map",
            "res/level4.map",
            "res/level5.map",
    };
    private static final String USAGE = """
            Argumens:
              <no arguments> - play the levels in order.
              play <filename> - play the level saved in <filename>
              script <scriptfile> <levelfile> - play <levelfile> with <scriptfile> inputs
              create <filename> - create a new level at <filename>
              edit <filename> - edit the level saved in <filename>
            """;

    // Recursive Renderer::run calls let the editor draw the game over itself :)
    private static Renderer.RenderTarget renderTargetFromArgs(String[] args, Renderer renderer) {
        if (args.length == 0) {
            return new Main(renderer);
        } else if (args.length == 2) {
            File file = Paths.get(args[1]).toFile();
            var emap = new ArrayListMap();
            switch (args[0]) {
                case "play":
                    var map = ArrayListMap.load_from_file(file).toArrayMap();
                    return new Game(renderer, map);
                case "edit":
                    emap = ArrayListMap.load_from_file(file);
                case "create":
                    return new Editor(emap, renderer, file);
            }
        } else if (args.length == 3) {
            File scriptfile = Paths.get(args[1]).toFile();
            File mapfile = Paths.get(args[2]).toFile();
            var map = ArrayListMap.load_from_file(mapfile).toArrayMap();
            return new Game(renderer, map, scriptfile);
        }
        System.err.println(USAGE);
        System.exit(1);
        // This should genuinely never happen :)
        throw new RuntimeException("System.exit failed.\n" + USAGE);
    }

    public static void main(String[] args) {
        System.err.println("Running LWJGL " + org.lwjgl.Version.getVersion());
        Renderer.initGlfw();
        Renderer renderer = new Renderer();
        renderer.run(renderTargetFromArgs(args, renderer));
        Renderer.uninitGlfw();
    }

    private final Renderer renderer;

    Main(Renderer renderer) {
        this.renderer = renderer;
    }

    public Renderer.Layer[] createLayers() {
        for (String level : LEVELS) {
            ArrayMap map = ArrayListMap.load_from_file(Paths.get(level).toFile()).toArrayMap();
            renderer.run(new Game(renderer, map));
        }
        return new Renderer.Layer[] {};
    }

    public void update() {
        glfwSetWindowShouldClose(renderer.GlfwHandle(), true);
    }
}
