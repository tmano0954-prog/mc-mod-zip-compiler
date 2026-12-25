package com.prsigns;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class GuideRenderer extends TileEntitySpecialRenderer {
    private static final float[] ANGLE = {180, 90, 0, -90};

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        GuideData d = ((TileGuide) tile).data;
        double depth = d.depth / 16.0;
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5, y, z + 0.5);
        GL11.glRotatef(ANGLE[tile.getBlockMetadata() & 3], 0, 1, 0);
        GL11.glTranslated(-d.width / 2.0, d.height, -0.499 + depth);
        GL11.glScalef(1F / GuideData.PX, -1F / GuideData.PX, 1);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        box(d.width * GuideData.PX, d.height * GuideData.PX, depth);
        GuideDraw.draw(d);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    /** Grey back and sides. */
    private void box(int w, int h, double depth) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setColorOpaque(130, 134, 138);
        double b = -depth;
        double[][] p = {{4, 4}, {w - 4, 4}, {w - 4, h - 4}, {4, h - 4}};
        for (double[] c : p) t.addVertex(c[0], c[1], b);
        for (int i = 0; i < 4; i++) {
            double[] a = p[i], c = p[(i + 1) % 4];
            t.addVertex(a[0], a[1], b);
            t.addVertex(c[0], c[1], b);
            t.addVertex(c[0], c[1], -0.001);
            t.addVertex(a[0], a[1], -0.001);
        }
        t.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }
}
