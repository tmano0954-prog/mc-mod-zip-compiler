package com.prsigns;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Draws a guide sign in pixels, origin at the panel's top left, y down. */
public final class GuideDraw {
    private static final int[] LED = {0xFF3020, 0x30FF50, 0xFFB000, 0xFFFFFF};
    private static final int[] BACKGROUND_RGB = {0x007852, 0xFFFFFF, 0xFFCD00, 0x003F87, 0xBF0A30, 0x0A0A0A};
    public static final String[] LED_NAMES = {"Red LED", "Green LED", "Amber LED", "White LED"};

    public static void draw(GuideData d) {
        int w = d.width * GuideData.PX, h = d.height * GuideData.PX;
        panel(d.background, 0, 0, w, h);
        if (!d.exit.isEmpty()) {
            String label = d.exit.matches("[0-9]+[A-Za-z]?") ? "SALIDA " + d.exit : d.exit;
            int size = d.tabHeight / 2;
            int tw = Math.min(w, (int) SignText.width(label, 4, size, 1, 1) + 28 + d.tabExtra);
            int x = d.exitLeft ? 0 : w - tw;
            panel(d.background, x, -d.tabHeight, tw, d.tabHeight);
            GL11.glTranslatef(0, 0, 0.002F);
            text(label, 4, d.ink(), x + tw / 2F, -d.tabHeight / 2F, size, 1, 1, 0);
        }
        GL11.glPushMatrix();
        for (GuideData.Entry e : d.entries) {
            GL11.glTranslatef(0, 0, 0.004F);
            if (e.kind == GuideData.SIGN) sign(e);
            else if (e.kind == GuideData.ARROW) arrow(e, e.color < 0 ? d.ink() : e.color, d.background);
            else if (e.kind == GuideData.BANNER) banner(e, w);
            else if (e.kind == GuideData.PRICE) price(e);
            else if (e.kind == GuideData.ICON) {
                if (e.variant == 0) logo(e.logo, e.x - e.size * 1.5F, e.y - e.size / 2F, e.size * 3, e.size);
                else image("textures/gui/no_trucks.png", e.x - e.size / 2F, e.y - e.size / 2F, e.size, e.size);
            }
            else text(e.text, e.font, e.color < 0 ? d.ink() : e.color, e.x, e.y, e.size, e.stretch / 100F,
                    e.spacing / 100F, e.weight);
        }
        GL11.glPopMatrix();
    }

    /** Width and height of an entry, used for drawing and for mouse picking. */
    public static float[] bounds(GuideData d, GuideData.Entry e) {
        int w = d.width * GuideData.PX;
        if (e.kind == GuideData.BANNER) {
            // banner types 5 to 8 span the sign; Width - / + resizes any of them
            float natural = e.variant >= 5 && e.variant <= 8 ? w
                    : SignText.width(e.text.replace("|", "    "), e.font, e.size * 0.62F, 1, 1) + e.size;
            return new float[] {natural * e.stretch / 100F, e.size};
        }
        if (e.kind == GuideData.PRICE) {
            return new float[] {ledWidth(e) + e.size * 0.3F, e.size * ledHeight(e)};
        }
        if (e.kind == GuideData.ICON) return new float[] {e.variant == 0 ? e.size * 3 : e.size, e.size};
        if (e.kind == GuideData.TEXT) {
            return new float[] {SignText.width(e.text, e.font, e.size, e.stretch / 100F, e.spacing / 100F), e.size};
        }
        return new float[] {e.size, e.size};
    }

    private static void text(String s, int font, int color, float x, float y, float size, float stretch,
            float spacing, int weight) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0);
        int box = (int) Math.ceil(size / 0.85F);
        SignText.draw(s, font, color, new int[] {-5000, -box / 2, 10000, box, 1}, stretch, spacing, weight);
        GL11.glPopMatrix();
    }

    private static void banner(GuideData.Entry e, int signWidth) {
        float w = e.variant >= 5 && e.variant <= 8 ? signWidth * e.stretch / 100F
                : (SignText.width(e.text.replace("|", "    "), e.font, e.size * 0.62F, 1, 1) + e.size)
                        * e.stretch / 100F;
        float x = e.x - w / 2, y = e.y - e.size / 2F;
        int ink = e.color < 0 ? Banners.INK[e.variant] : e.color;
        int edge = SignColors.RGB[Banners.INK[e.variant]];
        rect(edge, x, y, w, e.size);
        GL11.glTranslatef(0, 0, 0.001F);
        rect(Banners.FILL[e.variant], x + 2, y + 2, w - 4, e.size - 4);
        GL11.glTranslatef(0, 0, 0.001F);

        float cap = e.size * 0.5F, gap = e.size * 0.3F;
        String[] part = e.text.split("\\|", -1);
        float left = SignText.width(part[0], e.font, cap, 1, 1);
        float right = part.length > 1 ? SignText.width(part[1], e.font, cap, 1, 1) : 0;
        float middle = part.length < 2 ? 0 : e.variant == 7 ? e.size * 2 : e.size * 0.7F;
        float total = left + middle + right + (part.length > 1 ? (right > 0 ? 2 : 1) * gap : 0);
        float squeeze = Math.min(1, (w - 10) / Math.max(1, total));
        float start = e.x - total * squeeze / 2;
        float spacing = e.spacing / 100F;
        text(part[0], e.font, ink, start + left * squeeze / 2, e.y, cap, squeeze, spacing, e.weight);
        if (part.length < 2) return;
        float mid = start + (left + gap + middle / 2) * squeeze;
        if (e.variant == 7) {
            float lh = e.size * 0.72F;
            rect(0xFFFFFF, mid - e.size, e.y - lh / 2, e.size * 2, lh);
            GL11.glTranslatef(0, 0, 0.001F);
            logo(e.logo, mid - e.size + 2, e.y - lh / 2 + 1, e.size * 2 - 4, lh - 2);
        }
        else shape(SignColors.RGB[ink], mid, e.y, e.size * 0.8F, 45); // arrow up and to the right
        if (right > 0) {
            text(part[1], e.font, ink, start + (left + middle + 2 * gap + right / 2) * squeeze, e.y, cap, squeeze,
                    spacing, e.weight);
        }
    }

    /** 0-7 point every 45 degrees; 8 lane split, 9 bear left, 10 bear right, 11 roundabout. */
    private static void arrow(GuideData.Entry e, int color, int background) {
        int rgb = SignColors.RGB[color];
        if (e.variant < 8) {
            shape(rgb, e.x, e.y, e.size, e.variant * 45);
            return;
        }
        GL11.glPushMatrix();
        GL11.glTranslatef(e.x, e.y, 0);
        GL11.glScalef(e.size, e.size, 1);
        if (e.variant == 11) {
            roundabout(rgb);
        } else {
            // lanes are lined with the panel's own colour
            int line = BACKGROUND_RGB[background];
            if (e.variant != 10) lane(rgb, line, -1, e.variant == 8 ? 0.11 : 0);
            if (e.variant != 9) lane(rgb, line, 1, e.variant == 8 ? 0.11 : 0);
        }
        GL11.glPopMatrix();
    }

    /** A thick curving lane with a head, drawn in a 1x1 box centred on 0,0. side is -1 or 1. */
    private static void lane(int rgb, int line, int side, double offset) {
        double[][] p = {{side * offset, 0.5}, {side * offset, 0.0}, {side * 0.14, -0.27}, {side * 0.34, -0.29}};
        double half = 0.11;
        double[] last = null;
        for (int i = 0; i <= 16; i++) {
            double t = i / 16.0, m = 1 - t;
            double x = m * m * m * p[0][0] + 3 * m * m * t * p[1][0] + 3 * m * t * t * p[2][0] + t * t * t * p[3][0];
            double y = m * m * m * p[0][1] + 3 * m * m * t * p[1][1] + 3 * m * t * t * p[2][1] + t * t * t * p[3][1];
            double dx = m * m * (p[1][0] - p[0][0]) + 2 * m * t * (p[2][0] - p[1][0]) + t * t * (p[3][0] - p[2][0]);
            double dy = m * m * (p[1][1] - p[0][1]) + 2 * m * t * (p[2][1] - p[1][1]) + t * t * (p[3][1] - p[2][1]);
            double len = Math.sqrt(dx * dx + dy * dy);
            double[] now = {x, y, -dy / len, dx / len};
            if (last != null) {
                strip(rgb, last, now, -half, half);
                if (i % 2 == 0) strip(line, last, now, -0.008, 0.008); // dashed lane line
            }
            last = now;
        }
        double nx = last[2], ny = last[3], tx = ny, ty = -nx;
        double x = last[0], y = last[1];
        fill(rgb, new double[] {x + nx * 0.2, y + ny * 0.2, x - nx * 0.2, y - ny * 0.2, x + tx * 0.2, y + ty * 0.2,
                x + tx * 0.2, y + ty * 0.2});
    }

    private static void strip(int rgb, double[] a, double[] b, double from, double to) {
        fill(rgb, new double[] {a[0] + a[2] * from, a[1] + a[3] * from, a[0] + a[2] * to, a[1] + a[3] * to,
                b[0] + b[2] * to, b[1] + b[3] * to, b[0] + b[2] * from, b[1] + b[3] * from});
    }

    /** Entry from below, a ring, and exits left, ahead and right. */
    private static void roundabout(int rgb) {
        double r = 0.17, half = 0.035;
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12, b = (i + 1) * Math.PI / 12;
            fill(rgb, new double[] {Math.cos(a) * (r - half), Math.sin(a) * (r - half), Math.cos(a) * (r + half),
                    Math.sin(a) * (r + half), Math.cos(b) * (r + half), Math.sin(b) * (r + half),
                    Math.cos(b) * (r - half), Math.sin(b) * (r - half)});
        }
        rect(rgb, -0.045, r, 0.09, 0.5 - r);
        for (int turn = -90; turn <= 90; turn += 90) {
            GL11.glPushMatrix();
            GL11.glRotatef(turn, 0, 0, 1);
            rect(rgb, -0.035, -0.36, 0.07, 0.36 - r);
            fill(rgb, new double[] {-0.11, -0.35, 0.11, -0.35, 0, -0.5, 0, -0.5});
            GL11.glPopMatrix();
        }
    }

    /** An arrow pointing up, turned clockwise by the given angle. */
    private static void shape(int rgb, float x, float y, float size, float angle) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0);
        GL11.glRotatef(angle, 0, 0, 1);
        GL11.glScalef(size, size, 1);
        fill(rgb, new double[] {-0.11, 0.48, 0.11, 0.48, 0.11, -0.08, -0.11, -0.08});
        fill(rgb, new double[] {-0.36, -0.04, 0.36, -0.04, 0, -0.48, 0, -0.48});
        GL11.glPopMatrix();
    }

    private static float ledWidth(GuideData.Entry e) {
        int longest = 1;
        for (String line : e.text.split("\\|")) longest = Math.max(longest, line.length());
        return longest * 6 * (e.size * 0.7F / 7);
    }

    /** Height of an LED board as a multiple of one line. */
    private static float ledHeight(GuideData.Entry e) {
        int lines = Math.max(1, e.text.split("\\|").length);
        return 1 + (lines - 1) * 0.9F;
    }

    /** Price tag or message board. Variant 0 black frame, 1 white frame, 2 no frame. */
    private static void price(GuideData.Entry e) {
        float dot = e.size * 0.7F / 7, w = ledWidth(e) + e.size * 0.3F, h = e.size * ledHeight(e);
        float x = e.x - w / 2, y = e.y - h / 2;
        if (e.variant != 2) {
            rect(e.variant == 0 ? 0x303030 : 0xFFFFFF, x, y, w, h);
            GL11.glTranslatef(0, 0, 0.001F);
            rect(0x080808, x + 2, y + 2, w - 4, h - 4);
            GL11.glTranslatef(0, 0, 0.001F);
        }
        int rgb = LED[e.color < 0 || e.color >= LED.length ? 0 : e.color];
        String[] lines = e.text.split("\\|");
        for (int n = 0; n < lines.length; n++) {
            float left = e.x - (lines[n].length() * 6 - 1) * dot / 2;
            float top = y + e.size * 0.15F + n * e.size * 0.9F;
            for (int i = 0; i < lines[n].length(); i++) {
                for (int row = 0; row < 7; row++) {
                    for (int col = 0; col < 5; col++) {
                        if (LedFont.lit(lines[n].charAt(i), col, row)) {
                            rect(rgb, left + (i * 6 + col) * dot, top + row * dot, dot * 0.8F, dot * 0.8F);
                        }
                    }
                }
            }
        }
    }

    /** Draws logo slot 0 or 1 as large as fits in the box, keeping its shape. */
    public static void logo(int slot, float x, float y, float w, float h) {
        LogoImages.Logo logo = LogoImages.get(slot);
        float fw = Math.min(w, h * logo.aspect), fh = fw / logo.aspect;
        bind(logo.texture);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        quad(t, x + (w - fw) / 2, y + (h - fh) / 2, fw, fh, logo.u0, logo.v0, logo.u1, logo.v1);
        t.draw();
    }

    private static void sign(GuideData.Entry e) {
        GL11.glPushMatrix();
        GL11.glTranslatef(e.x - e.size / 2F, e.y - e.size / 2F, 0);
        GL11.glScalef(e.size / 256F, e.size / 256F, 1);
        image("textures/blocks/" + e.sign + ".png", 0, 0, 256, 256);
        GL11.glTranslatef(0, 0, 0.001F);
        signLogo(e.sign, e.logo);
        Editable.draw(e.sign, e.text, e.font, e.color, e.stretch / 100F, e.spacing / 100F, e.weight);
        GL11.glPopMatrix();
    }

    /** The chosen logo in a sign's logo box, in 256x256 sign pixels. */
    public static void signLogo(String name, int slot) {
        int[] box = Editable.logo(name);
        if (box != null) logo(slot, box[0], box[1], box[2], box[3]);
    }

    private static void image(String path, float x, float y, float w, float h) {
        bind(new ResourceLocation("prsigns", path));
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        quad(t, x, y, w, h, 0, 0, 1, 1);
        t.draw();
    }

    /** Nine-slice, so the rounded border keeps its shape at any size. */
    private static void panel(int background, float x, float y, float w, float h) {
        bind(new ResourceLocation("prsigns", "textures/gui/guide_panel" + background + ".png"));
        int c = 14;
        float[] xs = {x, x + c, x + w - c, x + w}, ys = {y, y + c, y + h - c, y + h};
        float[] uv = {0, 0.25F, 0.75F, 1};
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                quad(t, xs[i], ys[j], xs[i + 1] - xs[i], ys[j + 1] - ys[j], uv[i], uv[j], uv[i + 1], uv[j + 1]);
            }
        }
        t.draw();
    }

    private static void bind(ResourceLocation texture) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static void quad(Tessellator t, double x, double y, double w, double h, double u0, double v0,
            double u1, double v1) {
        t.addVertexWithUV(x, y + h, 0, u0, v1);
        t.addVertexWithUV(x + w, y + h, 0, u1, v1);
        t.addVertexWithUV(x + w, y, 0, u1, v0);
        t.addVertexWithUV(x, y, 0, u0, v0);
    }

    /** Paints over an old word, just in front of the sign face. */
    public static void cover(int rgb, int[] a) {
        rect(rgb, a[0], a[1], a[2], a[3]);
        GL11.glTranslatef(0, 0, 0.001F);
    }

    private static void rect(int rgb, double x, double y, double w, double h) {
        fill(rgb, new double[] {x, y + h, x + w, y + h, x + w, y, x, y});
    }

    /** Solid four-cornered shape, corners given as x,y pairs. */
    private static void fill(int rgb, double[] p) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setColorOpaque_I(rgb);
        for (int i = 0; i < 8; i += 2) t.addVertex(p[i], p[i + 1], 0);
        t.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }
}
