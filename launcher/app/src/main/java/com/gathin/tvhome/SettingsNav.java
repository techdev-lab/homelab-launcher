package com.gathin.tvhome;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Places and remote keys of the settings screen (docs/SETTINGS_GLASS.md): a rail of sections and, for the section showing,
 * a grid of tiles {@link #COLUMNS} columns wide. Tiles and columns are counted in reading order, so on the mirrored (Arabic)
 * screen column 0 is at the right and the horizontal keys swap. The key toward the rail goes one tile toward the start and
 * from the first tile of a row to the rail; nothing wraps. The last tile of each section is remembered. Pure Java.
 */
final class SettingsNav {
    static final int UP = 0, DOWN = 1, LEFT = 2, RIGHT = 3;
    static final int COLUMNS = 6;
    /** The tile number of a section's rail item. */
    static final int RAIL = -1;

    static final class Spot {
        final int section, tile;

        Spot(int section, int tile) {
            this.section = section;
            this.tile = tile;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Spot && ((Spot) o).section == section && ((Spot) o).tile == tile;
        }

        @Override
        public int hashCode() {
            return section * 31 + tile;
        }

        @Override
        public String toString() {
            return "Spot(" + section + ", " + tile + ")";
        }
    }

    private final int[][] spans;
    private final int[][][] rows;
    private final int[] last;
    private final boolean rtl;
    /** The vertical moves made in a row, as {section, from, to, dir}: the opposite key walks them back. */
    private final Deque<int[]> trail = new ArrayDeque<>();

    /** {@code spans[s][t]} is how many columns tile {@code t} of section {@code s} takes; only tiles that are shown. */
    SettingsNav(int[][] spans, boolean rtl) {
        if (spans == null || spans.length == 0) throw new IllegalArgumentException("no sections");
        this.spans = new int[spans.length][];
        this.rows = new int[spans.length][][];
        this.last = new int[spans.length];
        for (int s = 0; s < spans.length; s++) {
            this.spans[s] = spans[s].clone();
            this.rows[s] = pack(this.spans[s]);
        }
        this.rtl = rtl;
    }

    /** Fills rows in order: a tile that does not fit in what is left of a row starts the next one. */
    static int[][] pack(int[] spans) {
        List<int[]> out = new ArrayList<>();
        int start = 0, used = 0;
        for (int i = 0; i <= spans.length; i++) {
            if (i < spans.length && (spans[i] < 1 || spans[i] > COLUMNS)) throw new IllegalArgumentException("span");
            if (i == spans.length || used + spans[i] > COLUMNS) {
                if (i > start) {
                    int[] row = new int[i - start];
                    for (int k = 0; k < row.length; k++) row[k] = start + k;
                    out.add(row);
                }
                start = i;
                used = 0;
            }
            if (i < spans.length) used += spans[i];
        }
        return out.toArray(new int[0][]);
    }

    int[][] rows(int section) {
        return rows[section];
    }

    /** The tile focus returns to when the section is entered from the rail. */
    int last(int section) {
        return last[section];
    }

    void remember(int section, int tile) {
        if (section >= 0 && section < spans.length && tile >= 0 && tile < spans[section].length) last[section] = tile;
    }

    /** The answer to a key at {@code from}; the same place when the key does nothing. */
    Spot move(Spot from, int dir) {
        int s = Math.max(0, Math.min(from.section, spans.length - 1));
        int t = Math.max(RAIL, Math.min(from.tile, spans[s].length - 1));
        boolean vertical = dir == UP || dir == DOWN;
        boolean forward = (dir == RIGHT) != rtl;
        if (!vertical || t == RAIL) trail.clear();
        if (t == RAIL) {
            if (vertical) {
                int to = s + (dir == DOWN ? 1 : -1);
                return new Spot(to < 0 || to >= spans.length ? s : to, RAIL);
            }
            return new Spot(s, forward && spans[s].length > 0 ? last[s] : RAIL);
        }
        int r = 0, i = 0;
        for (int a = 0; a < rows[s].length; a++) {
            for (int b = 0; b < rows[s][a].length; b++) {
                if (rows[s][a][b] == t) {
                    r = a;
                    i = b;
                }
            }
        }
        if (!vertical) {
            int to = i + (forward ? 1 : -1);
            if (to < 0) return new Spot(s, RAIL);
            return new Spot(s, to < rows[s][r].length ? rows[s][r][to] : t);
        }
        int[] back = trail.peek();
        if (back != null && back[0] == s && back[2] == t && back[3] != dir) {
            trail.pop();
            return new Spot(s, back[1]);
        }
        if (back != null && (back[0] != s || back[2] != t)) trail.clear();    // focus moved some other way
        int next = r + (dir == DOWN ? 1 : -1);
        if (next < 0 || next >= rows[s].length) return new Spot(s, t);
        int to = under(s, r, i, t, next);
        trail.push(new int[]{s, t, to, dir});
        return new Spot(s, to);
    }

    private int under(int s, int r, int i, int t, int next) {
        // The tile under (or over) the middle of this one; past the end of a short row, its last tile.
        int middle = 2 * column(s, rows[s][r], i) + spans[s][t];
        for (int tile : rows[s][next]) {
            int start = column(s, rows[s][next], tile - rows[s][next][0]);
            if (middle <= 2 * (start + spans[s][tile])) return tile;
        }
        return rows[s][next][rows[s][next].length - 1];
    }

    private int column(int section, int[] row, int index) {
        int c = 0;
        for (int k = 0; k < index; k++) c += spans[section][row[k]];
        return c;
    }

    /**
     * Whether OK on an open tile saves: only a listed value that differs from the saved one. A saved value that is not
     * listed is -1, the tile opens on -1 and stays there until Left or Right, so OK twice changes nothing.
     */
    static boolean saves(int saved, int preview) {
        return preview >= 0 && preview != saved;
    }

    /** The value shown after Left or Right while a tile is open: one step, stopping at both ends. */
    static int step(int index, int count, int dir, boolean rtl) {
        if (dir != LEFT && dir != RIGHT) return index;
        int to = index + ((dir == RIGHT) != rtl ? 1 : -1);
        return Math.max(0, Math.min(to, count - 1));
    }
}
