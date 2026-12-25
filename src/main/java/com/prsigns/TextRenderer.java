package com.prsigns;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class TextRenderer extends TileEntitySpecialRenderer {
    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileSign sign = (TileSign) tile;
        Block block = sign.getBlockType();
        if (!(block instanceof BlockSign)) return;

        int meta = sign.getBlockMetadata();
        int facing = meta & 7;
        float angle = facing == 2 ? 180 : facing == 4 ? -90 : facing == 5 ? 90 : 0;
        double d = (meta & 8) != 0 ? 0.5 : 0.0625;

        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);
        GL11.glRotatef(angle, 0, 1, 0);
        GL11.glTranslated(-0.5, 0.5, d - 0.5 + 0.003);
        GL11.glScalef(1 / 256F, -1 / 256F, 1);
        GL11.glDisable(GL11.GL_LIGHTING);
        String name = ((BlockSign) block).getSignName();
        GuideDraw.signLogo(name, sign.logo);
        Editable.draw(name, sign.text, sign.font, sign.color, 1, 1, 0);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }
}
