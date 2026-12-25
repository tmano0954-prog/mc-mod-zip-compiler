package com.prsigns;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class ClientProxy extends CommonProxy {
    @Override
    public void registerRenderer() {
        PRSigns.renderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new SignRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileSign.class, new TextRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileGuide.class, new GuideRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileGantry.class, new GantryRenderer());
    }

    @Override
    public void registerGantry(BlockGantry block, String name) {
        GantryRenderer.register(block, name);
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == 2) { // the held guide sign item
            ItemStack stack = player.getHeldItem();
            if (stack == null || !(stack.getItem() instanceof ItemGuide)) return null;
            GuideData data = new GuideData();
            if (stack.hasTagCompound()) data.read(stack.getTagCompound().getCompoundTag("guide"));
            return new GuiGuide(null, data);
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileGuide) return new GuiGuide((TileGuide) tile, ((TileGuide) tile).data);
        return tile instanceof TileSign ? new GuiSign((TileSign) tile) : null;
    }
}
