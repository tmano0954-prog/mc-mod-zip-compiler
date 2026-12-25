package com.prsigns;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class SignRenderer implements ISimpleBlockRenderingHandler {
    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
            RenderBlocks renderer) {
        int meta = world.getBlockMetadata(x, y, z);
        double d = (meta & 8) != 0 ? 0.5 : 0.0625;
        Tessellator t = Tessellator.instance;
        t.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        t.setColorOpaque_F(0.9F, 0.9F, 0.9F);

        // u runs left to right as the viewer sees the front of the sign
        IIcon f = block.getIcon(0, 0);
        vertex(t, x, y, z, meta, 0, 0, d, f.getMinU(), f.getMaxV());
        vertex(t, x, y, z, meta, 1, 0, d, f.getMaxU(), f.getMaxV());
        vertex(t, x, y, z, meta, 1, 1, d, f.getMaxU(), f.getMinV());
        vertex(t, x, y, z, meta, 0, 1, d, f.getMinU(), f.getMinV());

        IIcon b = ((BlockSign) block).getBackIcon();
        double e = d - 0.005;
        vertex(t, x, y, z, meta, 1, 0, e, b.getMinU(), b.getMaxV());
        vertex(t, x, y, z, meta, 0, 0, e, b.getMaxU(), b.getMaxV());
        vertex(t, x, y, z, meta, 0, 1, e, b.getMaxU(), b.getMinV());
        vertex(t, x, y, z, meta, 1, 1, e, b.getMinU(), b.getMinV());
        return true;
    }

    /** Rotates (across, up, out-from-wall) into world space for the facing. */
    private void vertex(Tessellator t, int x, int y, int z, int meta, double across, double up, double out,
            double u, double v) {
        double px, pz;
        switch (meta & 7) {
            case 2: px = 1 - across; pz = 1 - out; break;
            case 4: px = 1 - out; pz = across; break;
            case 5: px = out; pz = 1 - across; break;
            default: px = across; pz = out;
        }
        t.addVertexWithUV(x + px, y + up, z + pz, u, v);
    }

    @Override
    public void renderInventoryBlock(Block block, int meta, int modelId, RenderBlocks renderer) {}

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false; // show the flat sign picture as the item icon
    }

    @Override
    public int getRenderId() {
        return PRSigns.renderId;
    }
}
