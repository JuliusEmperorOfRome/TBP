package tbp;

import org.lwjgl.glfw.*;
import org.lwjgl.opengl.GL;
import static org.lwjgl.opengl.GL33.*;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.system.MemoryUtil.NULL;

public class Renderer {
    public static final int WIDTH_TILES = 16;
    public static final int HEIGHT_TILES = 9;
    public static final int TILE_SIZE = 32;
    public static final int SCALE = 3;
    public static final int WIDTH = SCALE * TILE_SIZE * WIDTH_TILES;
    public static final int HEIGHT = SCALE * TILE_SIZE * HEIGHT_TILES;
    public static final float NDC_TILE_WIDTH = 2.f / WIDTH_TILES;
    public static final float NDC_TILE_HEIGHT = 2.f / HEIGHT_TILES;

    public static interface Layer {
        /// Called after rendering is done;
        public void teardown();

        /// Called every iteration of the render loop
        public void draw();
    }

    public static interface RenderTarget {
        /// Called before rendering starts in the OpenGL context
        public Layer[] createLayers();
        /// Called before the layers are rendered every frame
        public void update();
        /// Called after tearing down layers
        default void teardown() {}
    }

    private long window;

    static void initGlfw() {
        GLFWErrorCallback.createPrint().set();
        glfwInitHint(GLFW_WAYLAND_LIBDECOR, GLFW_WAYLAND_DISABLE_LIBDECOR);
        // glfw and wayland fractional content scaling is WEIRD!!
        if (glfwPlatformSupported(GLFW_PLATFORM_X11))
            glfwInitHint(GLFW_PLATFORM, GLFW_PLATFORM_X11);
        if (!glfwInit()) {
            throw new RuntimeException("Couldn't initialise GLFW");
        }
    }

    static void uninitGlfw() {
        glfwTerminate();
    }

    void teardown() {
        glfwDestroyWindow(window);
    }

    Renderer() {
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 4);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 2);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_FALSE);
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        window = glfwCreateWindow(WIDTH, HEIGHT, "Hello, Window!", NULL, NULL);
        if (window == NULL) {
            throw new RuntimeException("Couldn't create window");
        }

        glfwMakeContextCurrent(window);
        GL.createCapabilities();
        glfwSwapInterval(1);

        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        GLFWVidMode vidmode = java.util.Objects.requireNonNull(glfwGetVideoMode(glfwGetPrimaryMonitor()));
        glfwSetWindowPos(
                this.window,
                (vidmode.width() - WIDTH) / 2,
                (vidmode.height() - HEIGHT) / 2);
    }

    public void run(RenderTarget rt) {
        glfwMakeContextCurrent(window);
        GL.createCapabilities();
        Layer[] layers = rt.createLayers();

        glfwShowWindow(window);
        glfwSetWindowShouldClose(this.window, false);

        while (!glfwWindowShouldClose(window)) {
            rt.update();
            for (Layer layer : layers) {
                layer.draw();
            }
            glfwSwapBuffers(window);
            glfwPollEvents();
        }

        for (Layer layer : layers) {
            layer.teardown();
        }

        rt.teardown();
    }

    public void stop() {
        glfwSetWindowShouldClose(window, true);
    }

    public long GlfwHandle() {
        return this.window;
    }
}
