package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class MapData {
    private static final int GRID_SIZE = 24;
    private static final int GRID_SCALE = 2;

    private static final Color GRID = new Color(148, 186, 207);
    private static final Color BACKGROUND = Color.WHITE;
    private static final Color WALL_FILL = Color.LIGHT_GRAY;
    private static final Color WALL = Color.BLACK;
    private static final Color SPECIAL = Color.RED;

    private final int xDim;
    private final int yDim;
    private final Square[][] squares;

    private MapData(int xDim, int yDim, Square[][] squares) {
        this.xDim = xDim;
        this.yDim = yDim;
        this.squares = squares;
    }

    public static MapData from(byte[] data, int offset) {
        final int xDim = FileUtils.readWord(data, offset);
        final int yDim = FileUtils.readWord(data, offset + 2);
        final Square[][] squares = new Square[yDim][xDim];
        int o = offset + 4;
        for (int y = 0; y < yDim; y++) {
            for (int x = 0; x < xDim; x++) {
                squares[y][x] = new Square(FileUtils.readWord(data, o));
                o = o + 2;
            }
        }
        return new MapData(xDim, yDim, squares);
    }

    public record Square(int value) { }

    public BufferedImage draw() {
        final int xMax = (this.xDim + 2) * GRID_SIZE;
        final int yMax = (this.yDim + 2) * GRID_SIZE;

        final BufferedImage image = new BufferedImage(xMax, yMax, BufferedImage.TYPE_INT_ARGB);
        final Graphics2D gfx = image.createGraphics();
        gfx.getTransform().setToIdentity();
        gfx.setFont(new Font("Arial", Font.PLAIN, 3 * GRID_SCALE));

        gfx.setColor(BACKGROUND);
        gfx.fill(new Rectangle(0, 0, xMax, yMax));

        fillSquares(gfx);
        drawSpecials(gfx);
        drawGrid(gfx);
        drawWalls(gfx);
        drawDoors(gfx);

        return image;
    }

    private boolean isWall(int x, int y) {
        final int value = getSquare(x, y);
        return value == 1 || value == 2;
    }

    private boolean isDoor(int x, int y) {
        return getSquare(x, y) == 2;
    }

    private boolean isSpecial(int x, int y) {
        return getSquare(x, y) > 10;
    }

    private int getSquare(int x, int y) {
        if ((x < 0) || (y < 0) || (x >= this.xDim) || (y >= this.yDim)) return 1;
        return this.squares[y][x].value();
    }

    private void fillSquares(Graphics2D gfx) {
        for (int y = 0; y < this.yDim; y++) {
            for (int x = 0; x < this.xDim; x++) {
                final int xBox = (this.xDim - x) * GRID_SIZE;
                final int yBox = (y + 1) * GRID_SIZE;
                if (this.isWall(x, y)) gfx.setColor(WALL_FILL);
                else gfx.setColor(BACKGROUND);
                gfx.fill(new Rectangle(xBox, yBox, GRID_SIZE, GRID_SIZE));
            }
        }
    }

    private void drawGrid(Graphics2D gfx) {
        gfx.setColor(GRID);
        for (int y = 0; y < this.yDim + 1; y++) {
            gfx.fill(new Rectangle(GRID_SIZE - 1, ((y + 1) * GRID_SIZE) - 1, (this.xDim * GRID_SIZE) + 1, 1));
        }
        for (int x = 0; x < this.xDim + 1; x++) {
            gfx.fill(new Rectangle(((x + 1) * GRID_SIZE) - 1, GRID_SIZE - 1, 1, (this.yDim * GRID_SIZE) + 1));
        }
    }

    private void drawWalls(Graphics2D gfx) {
        gfx.setColor(WALL);
        for (int y = 0; y < this.yDim; y++) {
            for (int x = 0; x < this.xDim; x++) {
                if (!isWall(x, y)) continue;
                final int xBase = ((this.xDim - x) * GRID_SIZE) - 1;
                final int yBase = ((y + 1) * GRID_SIZE) - 1;

                if (!isWall(x-1, y)) {
                    gfx.fill(new Rectangle(xBase + GRID_SIZE, yBase, 1, GRID_SIZE + 1));
                }
                if (!isWall(x+1, y)) {
                    gfx.fill(new Rectangle(xBase, yBase, 1, GRID_SIZE + 1));
                }
                if (!isWall(x, y-1)) {
                    gfx.fill(new Rectangle(xBase, yBase, GRID_SIZE + 1, 1));
                }
                if (!isWall(x, y+1)) {
                    gfx.fill(new Rectangle(xBase, yBase + GRID_SIZE, GRID_SIZE + 1, 1));
                }
            }
        }
    }

    private void drawDoors(Graphics2D gfx) {
        final int offset = (GRID_SIZE / 2) - (GRID_SIZE / 8);
        final int depth = GRID_SCALE / 2;
        final int width = GRID_SIZE / 4;

        gfx.setColor(WALL);
        for (int y = 0; y < this.yDim; y++) {
            for (int x = 0; x < this.xDim; x++) {
                if (!isDoor(x, y)) continue;
                final int xBase = ((this.xDim - x) * GRID_SIZE) - 1;
                final int yBase = ((y + 1) * GRID_SIZE) - 1;

                if (!isWall(x-1, y)) {
                    gfx.draw(new Rectangle(xBase + GRID_SIZE - depth, yBase + offset, 2*depth, width));
                }
                if (!isWall(x+1, y)) {
                    gfx.draw(new Rectangle(xBase - depth, yBase + offset, 2*depth, width));
                }
                if (!isWall(x, y-1)) {
                    gfx.draw(new Rectangle(xBase + offset, yBase - depth, width, 2*depth));
                }
                if (!isWall(x, y+1)) {
                    gfx.draw(new Rectangle(xBase + offset, yBase + GRID_SIZE - depth, width, 2*depth));
                }
            }
        }
    }

    private void drawSpecials(Graphics2D gfx) {
        final float offset = ((float)GRID_SIZE / 2) - ((float)GRID_SIZE / 8);
        final float diameter = (float)GRID_SIZE / 4;

        gfx.setColor(SPECIAL);
        for (int y = 0; y < this.yDim; y++) {
            for (int x = 0; x < this.xDim; x++) {
                if (!isSpecial(x, y)) continue;
                final int xBase = ((this.xDim - x) * GRID_SIZE) - 1;
                final int yBase = ((y + 1) * GRID_SIZE) - 1;
                gfx.fill(new Ellipse2D.Float(xBase + offset, yBase + offset, diameter, diameter));
            }
        }
    }

    @Override
    public String toString() {
        final StringBuilder buf = new StringBuilder();
        buf.append(String.format("[%d x %d]\n", this.xDim, this.yDim));
        for (int y = 0; y < this.yDim; y++) {
            for (int x = this.xDim - 1; x >= 0; x--) {
                final int value = this.squares[y][x].value();
                final String rep = switch (value) {
                    case 0 -> "  ";
                    case 1 -> " #";
                    case 2 -> " O";
                    default -> (value > 0x8000) ? " *" : " ?";
                };
                buf.append(rep);
            }
            buf.append("\n");
        }
        return buf.toString();
    }

    static void main(String[] args) {
        final String path = args[0];
        for (int level = 0; level <= 9; level++) {
            final String infile = path + "/MAP" + level + ".DTA";
            final String outfile = path + "/map" + level + ".png";
            try (final RandomAccessFile f = new RandomAccessFile(infile, "r")) {
                final byte[] data = new byte[Math.toIntExact(f.length())];
                f.readFully(data);
                final MapData map = MapData.from(data, 0);
                ImageIO.write(FileUtils.scale(map.draw(), 2, AffineTransformOp.TYPE_NEAREST_NEIGHBOR),
                        "png", new File(outfile));
                System.out.println("Wrote " + outfile);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
