package tetris.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

/**
 * A floating "+points" label that rumbles (by a given intensity, possibly none) when it appears and drifts up while fading out.
 * A Tetris (wave = true) instead ripples as a travelling sine wave across its letters.
 */
public class ScorePopup {
    private static final long DURATION_MS = 1100;
    private static final long RUMBLE_MS = 400;

    private final String text;
    private final int x;
    private final int y;
    private final boolean wave;
    private final double rumble;
    private final long start = System.nanoTime();

    public ScorePopup(String text, int centerX, int centerY, boolean wave, double rumble) {
        this.text = text;
        this.x = centerX;
        this.y = centerY;
        this.wave = wave;
        this.rumble = rumble;
    }

    private long elapsedMs() {
        return (System.nanoTime() - start) / 1_000_000;
    }

    public boolean isAlive() {
        return elapsedMs() < DURATION_MS;
    }

    public void draw(Graphics2D g) {
        long t = elapsedMs();
        double progress = Math.min(1.0, (double) t / DURATION_MS);
        float alpha = (float) Math.min(1.0, 2.0 * (1.0 - progress));
        float size = wave ? 28f : 18f;
        g.setFont(g.getFont().deriveFont(Font.BOLD, size));
        FontMetrics fm = g.getFontMetrics();
        int baseY = y - (int) (progress * 30);
        int left = x - fm.stringWidth(text) / 2;

        if (wave) {
            int cx = left;
            for (int i = 0; i < text.length(); i++) {
                String ch = String.valueOf(text.charAt(i));
                double offset = Math.sin(t / 90.0 - i * 0.9) * 8;
                Color c = Color.getHSBColor(((t / 600f) + i * 0.1f) % 1f, 0.8f, 1f);
                drawText(g, ch, cx, baseY + (int) offset, c, alpha);
                cx += fm.stringWidth(ch);
            }
        } else {
            double decay = Math.max(0, 1.0 - (double) t / RUMBLE_MS);
            int dx = (int) Math.round(Math.sin(t / 15.0) * 4 * decay * rumble);
            int dy = (int) Math.round(Math.cos(t / 11.0) * 3 * decay * rumble);
            drawText(g, text, left + dx, baseY + dy, Color.WHITE, alpha);
        }
    }

    private static void drawText(Graphics2D g, String s, int px, int py, Color color, float alpha) {
        g.setColor(new Color(0f, 0f, 0f, alpha * 0.8f));
        g.drawString(s, px + 1, py + 1);
        g.setColor(new Color(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, alpha));
        g.drawString(s, px, py);
    }
}
