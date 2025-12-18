package tbp;

public class MonoMap implements Map {
    private final int tile_id;
    public MonoMap(int tile_id) {
        this.tile_id = tile_id;
    }
    public int getTile(int x, int y) { return tile_id; }
    
}
