package tbp;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

public class ArrayListMap implements Map {
    ArrayList<ArrayList<Integer>> tiles;

    public static ArrayListMap load_from_stream(InputStream stream) {
        try (var reader = new BufferedReader(new InputStreamReader(stream))) {
            return new ArrayListMap(reader.lines().map(line -> {
                if(line.length() == 0)
                    return new ArrayList<Integer>();
                return Arrays.stream(line.split(",")).map(Integer::parseInt)
                        .collect(Collectors.toCollection(ArrayList::new));
            }).collect(Collectors.toCollection(ArrayList::new)));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static ArrayListMap load_from_file(File file) {
        try (var reader = new BufferedReader(new FileReader(file))) {
            return new ArrayListMap(reader.lines().map(line -> {
                if(line.length() == 0)
                    return new ArrayList<Integer>();
                return Arrays.stream(line.split(",")).map(Integer::parseInt)
                        .collect(Collectors.toCollection(ArrayList::new));
            }).collect(Collectors.toCollection(ArrayList::new)));
        } catch (Exception e) {
            throw new RuntimeException("Couldn't open '%s'".formatted(file.toString()), e);
        }
    }

    public void write_to_file(File file) {
        try (var writer = new FileWriter(file)) {
            var lit = tiles.iterator();
            if (lit.hasNext()) {
                {
                    var it = lit.next().iterator();
                    if (it.hasNext()) {
                        writer.write(it.next().toString());
                        while (it.hasNext())
                            writer.write("," + it.next().toString());
                    }
                }
                while (lit.hasNext()) {
                    writer.write('\n');

                    var it = lit.next().iterator();
                    if (it.hasNext()) {
                        writer.write(it.next().toString());
                        while (it.hasNext())
                            writer.write("," + it.next().toString());
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Couldn't save '%s'".formatted(file.toString()), e);
        }
    }

    public ArrayListMap() {
        this.tiles = new ArrayList<>();
    }

    public ArrayListMap(ArrayList<ArrayList<Integer>> tiles) {
        this.tiles = tiles;
    }

    public ArrayMap toArrayMap() {
        int[][] tiles = new int[this.tiles.size()][];
        for (int x = 0; x < tiles.length; ++x) {
            tiles[x] = this.tiles.get(x).stream().mapToInt(i -> i).toArray();
        }
        return new ArrayMap(tiles);
    }

    public int getTile(int x, int y) {
        try {
            return tiles.get(x).get(y);
        } catch (IndexOutOfBoundsException e) {
            return 0;
        }
    }

    public void setTile(int x, int y, int tile) {
        if (tile == 0) {
            deleteTile(x, y);
            return;
        }
        tiles.ensureCapacity(x + 1);
        while (tiles.size() <= x) {
            tiles.add(new ArrayList<Integer>());
        }

        var column = tiles.get(x);
        column.ensureCapacity(y + 1);
        while (column.size() <= y) {
            column.add(Integer.valueOf(Tileset.EMPTY_TILE));
        }
        column.set(y, tile);
    }

    private void deleteTile(int x, int y) {
        if (x < tiles.size()) {
            var col = tiles.get(x);
            if (y < col.size()) {
                col.set(y, 0);
                if (y + 1 == col.size()) {
                    while (!col.isEmpty() && col.get(col.size() - 1) == 0) {
                        col.remove(col.size() - 1);
                    }
                }            }
            if (x + 1 == tiles.size()) {
                while (!tiles.isEmpty() && tiles.get(tiles.size() - 1).isEmpty()) {
                    tiles.remove(tiles.size() - 1);
                }
            }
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

    // Returns 0,0 if it doesn't find one
    public Tile getStart() {
        for(int x = 0; x < tiles.size(); ++x) {
            final var col = tiles.get(x);
            for(int y = 0; y < col.size(); ++y) {
                if(col.get(y) == Tileset.START_TILE) {
                    return new Tile(x, y);
                }
            }
        }
        return new Tile(0, 0);
    }
}
