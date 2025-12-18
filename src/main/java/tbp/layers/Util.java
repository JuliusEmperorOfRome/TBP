package tbp.layers;

import static org.lwjgl.opengl.GL33.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Util {
    public static final String TEXTURED_FRAGMENT_SHADER = """
            #version 420 core
            in vec2 texcoord;
            out vec4 color;
            layout(binding = 0) uniform sampler2D uTex;
            void main() {
                color=texture(uTex,texcoord);
            }
            """;

    private static int createShader(String code, int type, int prog) {
        int shader = glCreateShader(type);
        if (shader == 0) {
            throw new RuntimeException("Error creating shader");
        }
        glShaderSource(shader, code);
        glCompileShader(shader);

        if (glGetShaderi(shader, GL_COMPILE_STATUS) == 0) {
            throw new RuntimeException("Error compiling shader: " + glGetShaderInfoLog(shader));
        }
        glAttachShader(prog, shader);

        return shader;
    }

    /// Creates an OpenGL program from a vertex and fragment shader.
    ///
    /// <p>Note: the program remains bound after this call.</p>
    public static int createProgram(String vertexShader, String fragmentShader) {
        int prog = glCreateProgram();
        int vert = createShader(vertexShader, GL_VERTEX_SHADER, prog);
        int frag = createShader(fragmentShader, GL_FRAGMENT_SHADER, prog);
        glLinkProgram(prog);
        if (glGetProgrami(prog, GL_LINK_STATUS) == 0) {
            throw new RuntimeException("Error linking program: " + glGetProgramInfoLog(prog));
        }
        glDetachShader(prog, vert);
        glDeleteShader(vert);
        glDetachShader(prog, frag);
        glDeleteShader(frag);

        return prog;
    }

    public static int createTexturedProgramFromRes(String path) {
        try {
            return createProgram(
                    new String(Util.class.getResourceAsStream(path).readAllBytes(), StandardCharsets.UTF_8),
                    TEXTURED_FRAGMENT_SHADER);
        } catch (IOException e) {
            throw new RuntimeException("Couldn't load shaders", e);
        }
    }
}
