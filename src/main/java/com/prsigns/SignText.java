package com.prsigns;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Draws text centred in an area of the 256x256 sign, y pointing down. Used in the world and the menu. */
public final class SignText {
    private static final ResourceLocation[] SHEETS = new ResourceLocation[Fonts.NAMES.length];

    static {
        for (int i = 0; i < SHEETS.length; i++) {
            SHEETS[i] = new ResourceLocation(PRSigns.MODID, "textures/fonts/font" + i + ".png");
        }
    }

    /** Width of a line when its capitals are the given height. */
    public static float width(String text, int font, float capHeight, float stretch, float spacing) {
        return Math.max(0, measure(text, font, stretch, spacing) * capHeight / Fonts.CAPS[font][1]);
    }

    private static float measure(String text, int font, float stretch, float spacing) {
        int cap = Fonts.CAPS[font][1];
        float gap = cap * 0.18F * spacing, width = -gap;
        for (char c : text.toCharArray()) width += advance(Fonts.GLYPHS[font], c, cap * 0.5F) * stretch + gap;
        return width;
    }

    public static void draw(String text, int font, int color, int[] area) {
        draw(text, font, color, area, 1, 1, 0);
    }

    /** stretch and spacing are multipliers; weight 0-4 thickens the strokes. */
    public static void draw(String text, int font, int color, int[] area, float stretch, float spacing,
            int weight) {
        if (text.isEmpty()) return;
        int[] glyphs = Fonts.GLYPHS[font];
        int top = Fonts.CAPS[font][0], cap = Fonts.CAPS[font][1];
        float gap = cap * 0.18F * spacing, width = measure(text, font, stretch, spacing);
        if (width <= 0) return;

        float scale = Math.min(area[2] / width, area[3] * 0.85F / cap);
        float left = area[0] + (area[2] - width * scale) / 2;
        float y = area[1] + (area[3] - cap * scale) / 2 - top * scale;

        Minecraft.getMinecraft().getTextureManager().bindTexture(SHEETS[font]);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        Tessellator t = Tessellator.instance;
        java.util.List<double[]> marks = new java.util.ArrayList<double[]>();
        t.startDrawingQuads();
        t.setColorOpaque_I(SignColors.RGB[color < 0 ? area[4] : color]);
        float bold = cap * scale * 0.02F;
        // heavier weights repeat the line with small sideways and downward shifts
        for (int dx = 0; dx <= weight; dx++) {
            for (int dy = 0; dy <= weight / 2; dy++) {
                float x = left + (dx - weight / 2F) * bold, shift = y + dy * bold;
                for (char c : text.toCharArray()) {
                    int i = plain(c) - 33;
                    if (plain(c) != c) {
                        double half = advance(glyphs, c, cap * 0.5F) * stretch * scale / 2;
                        double head = shift + (top + (Character.isLowerCase(c) ? cap * 0.25 : 0)) * scale;
                        marks.add(new double[] {x + half, head, cap * scale, c == 'ñ' || c == 'Ñ' ? 1 : 0});
                    }
                    if (i >= 0 && i < 94) {
                        int u = glyphs[2 * i], w = glyphs[2 * i + 1], v = 29 + i / 10 * 48 + 2;
                        double x1 = x + w * scale * stretch, y0 = shift + 2 * scale, y1 = shift + 46 * scale;
                        t.addVertexWithUV(x, y1, 0, u / 512.0, (v + 44) / 512.0);
                        t.addVertexWithUV(x1, y1, 0, (u + w) / 512.0, (v + 44) / 512.0);
                        t.addVertexWithUV(x1, y0, 0, (u + w) / 512.0, v / 512.0);
                        t.addVertexWithUV(x, y0, 0, u / 512.0, v / 512.0);
                    }
                    x += (advance(glyphs, c, cap * 0.5F) * stretch + gap) * scale;
                }
            }
        }
        t.draw();
        if (!marks.isEmpty()) {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            t.startDrawingQuads();
            t.setColorOpaque_I(SignColors.RGB[color < 0 ? area[4] : color]);
            for (double[] m : marks) {
                double cx = m[0], y1 = m[1] - m[2] * 0.06, u = m[2] * 0.1;
                if (m[3] == 1) { // tilde
                    slant(t, cx - 2 * u, y1, 2 * u, u, u);
                    slant(t, cx, y1 - u, 2 * u, u, -u);
                } else { // acute
                    slant(t, cx - u, y1, u, 2 * u, 1.4 * u);
                }
            }
            t.draw();
            GL11.glEnable(GL11.GL_TEXTURE_2D);
        }
        GL11.glDisable(GL11.GL_BLEND);
    }

    private static char plain(char c) {
        int i = "ÁÉÍÓÚÜÑáéíóúüñ".indexOf(c);
        return i < 0 ? c : "AEIOUUNaeiouun".charAt(i);
    }

    /** A bar h tall whose top edge is moved sideways (or, for the tilde, sloped). */
    private static void slant(Tessellator t, double x, double bottom, double w, double h, double lean) {
        double dx = h > w ? lean : 0, dy = h > w ? 0 : lean;
        t.addVertex(x, bottom, 0);
        t.addVertex(x + w, bottom - dy, 0);
        t.addVertex(x + w + dx, bottom - h - dy, 0);
        t.addVertex(x + dx, bottom - h, 0);
    }

    private static float advance(int[] glyphs, char c, float space) {
        int i = plain(c) - 33;
        return i >= 0 && i < 94 ? glyphs[2 * i + 1] : space;
    }
}
