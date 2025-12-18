package tbp.game;

import static tbp.Renderer.NDC_TILE_HEIGHT;
import static tbp.Renderer.NDC_TILE_WIDTH;

import java.nio.file.Paths;

import tbp.*;

public class Timer implements tbp.Renderer.Layer {
    static private class Digit {
        tbp.layers.StaticCamera camera;
        tbp.layers.Player digit;

        Digit(tbp.layers.StaticCamera cam, tbp.layers.Player digit) {
            this.camera = cam;
            this.digit = digit;
        }
    }

    private Tileset digits;
    private Digit[] timer;
    long start;

    Timer() {
        this.digits = new Tileset(Paths.get("res/digits.png").toAbsolutePath().toString(), 38, 66);
        int[] frames = new int[] {
                Tileset.makeTileID(0, 0),
                Tileset.makeTileID(1, 0),
                Tileset.makeTileID(2, 0),
                Tileset.makeTileID(3, 0),
                Tileset.makeTileID(4, 0),
                Tileset.makeTileID(0, 1),
                Tileset.makeTileID(1, 1),
                Tileset.makeTileID(2, 1),
                Tileset.makeTileID(3, 1),
                Tileset.makeTileID(4, 1),
        };

        final float ndc_width = NDC_TILE_WIDTH * (38.f / 66.f);
        float ndc_height = NDC_TILE_HEIGHT;
        this.timer = new Digit[] {
                new Digit(
                        new tbp.layers.StaticCamera(0, 0, -10.7f, 3.5f, ndc_width, ndc_height),
                        new tbp.layers.Player(digits, frames)),
                new Digit(
                        new tbp.layers.StaticCamera(0, 0, -11.7f, 3.5f, ndc_width, ndc_height),
                        new tbp.layers.Player(digits, frames)),
                new Digit(
                        new tbp.layers.StaticCamera(0, 0, -12.7f, 3.5f, ndc_width, ndc_height),
                        new tbp.layers.Player(digits, frames)),
                new Digit(
                        new tbp.layers.StaticCamera(0, 0, -13.7f, 3.5f, ndc_width, ndc_height),
                        new tbp.layers.Player(digits, frames)),
        };

        this.start = System.currentTimeMillis();
    }

    public void draw() {
        digits.bind();
        long curr = System.currentTimeMillis();
        long diff = (curr - start) / 1000;

        for(var d : timer) {
            int digit = (int)(diff % 10);
            diff /= 10;
            d.digit.setFrame(digit);
        }

        for (var d : timer) {
            d.camera.draw();
            d.digit.draw();
        }
    }

    public void teardown() {
        for (var d : timer) {
            d.digit.teardown();
            d.camera.teardown();
        }
        digits.release();
    }
}
