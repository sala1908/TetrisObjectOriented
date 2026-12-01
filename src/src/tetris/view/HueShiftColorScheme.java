package tetris.view;

import tetris.model.PieceType;

import java.awt.Color;

/** Re-themes another scheme by rotating the hue of every colour. */
public class HueShiftColorScheme implements ColorScheme {
    private final ColorScheme base;
    private final float shift;

    public HueShiftColorScheme(ColorScheme base, float shift) {
        this.base = base;
        this.shift = shift;
    }

    @Override
    public Color background() {
        return rotate(base.background());
    }

    @Override
    public Color gridLine() {
        return rotate(base.gridLine());
    }

    @Override
    public Color colorFor(PieceType type) {
        return rotate(base.colorFor(type));
    }

    private Color rotate(Color c) {
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        return Color.getHSBColor((hsb[0] + shift) % 1f, hsb[1], hsb[2]);
    }
}
