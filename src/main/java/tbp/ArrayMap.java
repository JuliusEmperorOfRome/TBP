package tbp;

public class ArrayMap implements Map {
    private int[][] tiles;
    
    public ArrayMap(int[][] tiles) {
        this.tiles = tiles;
    }

    public int getTile(int x, int y) {
        try {
            return tiles[x][y];
        } catch (IndexOutOfBoundsException e) {
            return 0;
        }
    }

    public final static class Tile {
        public final int x;
        public final int y;
        Tile(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public Tile getStartAndMakeCheckpoint() {
        for(int x = 0; x < tiles.length; ++x) {
            final var col = tiles[x];
            for(int y = 0; y < col.length; ++y) {
                if(col[y] == Tileset.START_TILE) {
                    col[y] = Tileset.CHECKPOINT_TILE;
                    return new Tile(x, y);
                }
            }
        }
        throw new RuntimeException("Map doesn't have a start");
    }
}
