package tetris.model;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;

/** The mutable grid of locked cells. Exposes itself read-only through {@link BoardView}. */
public class Board implements BoardView {
    private final int width;
    private final int height;
    private final PieceType[][] grid;

    public Board(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Board size must be positive");
        }
        this.width = width;
        this.height = height;
        this.grid = new PieceType[height][width];
    }

    @Override
    public int width() {
        return width;
    }

    @Override
    public int height() {
        return height;
    }

    @Override
    public Optional<PieceType> cellAt(int x, int y) {
        return Optional.ofNullable(grid[y][x]);
    }

    /** True if every cell is inside the board and unoccupied. */
    public boolean fits(Collection<Position> cells) {
        for (Position p : cells) {
            if (p.x() < 0 || p.x() >= width || p.y() < 0 || p.y() >= height || grid[p.y()][p.x()] != null) {
                return false;
            }
        }
        return true;
    }

    public void lock(Collection<Position> cells, PieceType type) {
        for (Position p : cells) {
            grid[p.y()][p.x()] = type;
        }
    }

    /** Removes full rows, shifting everything above down. Returns how many were removed. */
    public int clearFullLines() {
        int cleared = 0;
        for (int y = height - 1; y >= 0; y--) {
            if (isFull(y)) {
                for (int row = y; row > 0; row--) {
                    grid[row] = grid[row - 1];
                }
                grid[0] = new PieceType[width];
                cleared++;
                y++;
            }
        }
        return cleared;
    }

    public void clear() {
        for (PieceType[] row : grid) {
            Arrays.fill(row, null);
        }
    }

    /** An immutable copy, safe to hand to observers on other threads. */
    public BoardView snapshot() {
        PieceType[][] copy = new PieceType[height][];
        for (int y = 0; y < height; y++) {
            copy[y] = grid[y].clone();
        }
        return new Snapshot(width, height, copy);
    }

    private boolean isFull(int y) {
        for (PieceType cell : grid[y]) {
            if (cell == null) {
                return false;
            }
        }
        return true;
    }

    private record Snapshot(int width, int height, PieceType[][] cells) implements BoardView {
        @Override
        public Optional<PieceType> cellAt(int x, int y) {
            return Optional.ofNullable(cells[y][x]);
        }
    }
}
