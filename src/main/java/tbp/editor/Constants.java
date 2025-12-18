package tbp.editor;

import static tbp.Tileset.makeTileID;

import java.util.Arrays;

class Constants {
    static final int SELECTOR_SIZE = 16;
    static final int AIR_CURSOR_INDEX = SELECTOR_SIZE * 3;
    static final int[] SELECTOR1 = {
            // Start tile
            makeTileID(0, 4),
            // Sand tiles
            makeTileID(2, 0),
            makeTileID(2, 1),
            makeTileID(2, 2),
            makeTileID(2, 3),
            makeTileID(2, 4),
            makeTileID(2, 5),
            makeTileID(2, 6),
            makeTileID(2, 7),
            makeTileID(5, 0),
            makeTileID(5, 1),
            makeTileID(5, 2),
            makeTileID(5, 3),
            makeTileID(5, 4),
            makeTileID(5, 5),
            makeTileID(5, 6),
            makeTileID(5, 7),
    };

    static final int[] SELECTOR2 = {
            // Checkpoint tile
            makeTileID(0, 1), // checkpoint
            // Dirt tiles
            makeTileID(3, 0),
            makeTileID(3, 1),
            makeTileID(3, 2),
            makeTileID(3, 3),
            makeTileID(3, 4),
            makeTileID(3, 5),
            makeTileID(3, 6),
            makeTileID(3, 7),
            makeTileID(6, 0),
            makeTileID(6, 1),
            makeTileID(6, 2),
            makeTileID(6, 3),
            makeTileID(6, 4),
            makeTileID(6, 5),
            makeTileID(6, 6),
            makeTileID(6, 7),
    };

    static final int[] SELECTOR3 = {
            // Finish tile
            makeTileID(0, 2),
            // Rock tiles
            makeTileID(4, 0),
            makeTileID(4, 1),
            makeTileID(4, 2),
            makeTileID(4, 3),
            makeTileID(4, 4),
            makeTileID(4, 5),
            makeTileID(4, 6),
            makeTileID(4, 7),
            makeTileID(7, 0),
            makeTileID(7, 1),
            makeTileID(7, 2),
            makeTileID(7, 3),
            makeTileID(7, 4),
            makeTileID(7, 5),
            makeTileID(7, 6),
            makeTileID(7, 7),
    };

    static final int[] CURSOR_TILES;
    static {
        assert SELECTOR1.length == SELECTOR_SIZE;
        assert SELECTOR2.length == SELECTOR_SIZE;
        assert SELECTOR3.length == SELECTOR_SIZE;

        CURSOR_TILES = Arrays.copyOf(SELECTOR1, 3 * SELECTOR_SIZE + 1);
        System.arraycopy(SELECTOR2, 0, CURSOR_TILES, SELECTOR_SIZE, SELECTOR_SIZE);
        System.arraycopy(SELECTOR3, 0, CURSOR_TILES, 2 * SELECTOR_SIZE, SELECTOR_SIZE);
        CURSOR_TILES[AIR_CURSOR_INDEX] = makeTileID(0, 3);
    }
}
