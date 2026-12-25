package com.prsigns;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Gantry piece. Metadata = the direction the player faced (0 south, 1 west, 2 north, 3 east). */
public class BlockGantry extends Block {
    public static final String[] NAMES = {"gantry_base", "gantry_pole", "gantry_start", "gantry_beam", "sign_pole"};

    public final String model;

    public BlockGantry(String name) {
        super(Material.iron);
        model = name;
        setBlockName(PRSigns.MODID + "." + name);
        setBlockTextureName(PRSigns.MODID + ":gantry_metal");
        setCreativeTab(PRSigns.TAB);
        setHardness(2.0F);
        setStepSound(soundTypeMetal);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        int dir = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, dir, 2);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        if (model.equals("gantry_pole")) setBlockBounds(0.28F, 0, 0.28F, 0.72F, 1, 0.72F);
        else if (model.equals("sign_pole")) setBlockBounds(0.43F, 0, 0.43F, 0.57F, 1, 0.57F);
        else setBlockBounds(0, 0, 0, 1, 1, 1);
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, net.minecraft.util.AxisAlignedBB mask,
            java.util.List list, net.minecraft.entity.Entity entity) {
        setBlockBoundsBasedOnState(world, x, y, z);
        super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileGantry();
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
    }
}
