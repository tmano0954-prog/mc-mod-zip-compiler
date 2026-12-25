package com.prsigns;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** The design is stored on the item, so it can be edited before placing. */
public class ItemGuide extends ItemBlock {
    public ItemGuide(Block block) {
        super(block);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote && player.isSneaking()) {
            player.openGui(PRSigns.instance, 2, world, 0, 0, 0);
        }
        return stack;
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
            float hx, float hy, float hz, int meta) {
        if (!super.placeBlockAt(stack, player, world, x, y, z, side, hx, hy, hz, meta)) return false;
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileGuide && stack.hasTagCompound()) {
            ((TileGuide) tile).data.read(stack.getTagCompound().getCompoundTag("guide"));
            tile.markDirty();
            world.markBlockForUpdate(x, y, z);
        }
        return true;
    }
}
