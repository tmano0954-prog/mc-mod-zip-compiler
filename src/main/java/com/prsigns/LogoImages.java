package com.prsigns;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

/**
 * The two logo slots: textures/gui/logo1.png and logo2.png. Put any size of PNG there; blank white
 * or transparent margins are trimmed and the picture keeps its shape.
 */
public final class LogoImages {
    public static class Logo {
        public ResourceLocation texture;
        public float u0, v0, u1 = 1, v1 = 1, aspect = 8 / 3F;
    }

    private static final Logo[] CACHE = new Logo[2];

    public static Logo get(int slot) {
        slot = slot == 1 ? 1 : 0;
        if (CACHE[slot] == null) CACHE[slot] = load("textures/gui/logo" + (slot + 1) + ".png");
        return CACHE[slot];
    }

    private static Logo load(String path) {
        Logo logo = new Logo();
        logo.texture = new ResourceLocation(PRSigns.MODID, path);
        try {
            InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(logo.texture)
                    .getInputStream();
            BufferedImage image;
            try {
                image = ImageIO.read(in);
            } finally {
                in.close();
            }
            int w = image.getWidth(), h = image.getHeight(), x0 = w, y0 = h, x1 = 0, y1 = 0;
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int c = image.getRGB(x, y);
                    boolean empty = c >>> 24 < 16
                            || (c >> 16 & 255) > 245 && (c >> 8 & 255) > 245 && (c & 255) > 245;
                    if (!empty) {
                        x0 = Math.min(x0, x);
                        y0 = Math.min(y0, y);
                        x1 = Math.max(x1, x + 1);
                        y1 = Math.max(y1, y + 1);
                    }
                }
            }
            if (x1 > x0 && y1 > y0) {
                logo.u0 = x0 / (float) w;
                logo.v0 = y0 / (float) h;
                logo.u1 = x1 / (float) w;
                logo.v1 = y1 / (float) h;
                logo.aspect = (x1 - x0) / (float) (y1 - y0);
            }
        } catch (Exception e) {
            System.err.println("[prsigns] Could not read " + path + ": " + e);
        }
        return logo;
    }
}
