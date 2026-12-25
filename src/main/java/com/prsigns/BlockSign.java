package com.prsigns;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Flat sign. Metadata bits 0-2: facing (2 north, 3 south, 4 west, 5 east).
 * Bit 3: centered in the block (placed on top of a post) instead of against a wall.
 */
public class BlockSign extends Block {
    @SideOnly(Side.CLIENT)
    private IIcon front, back;

    /** Text area on blank signs as {x, y, width, height, default colour}, or null. */
    public final int[] area;

    private final String signName;

    public BlockSign(String name) {
        super(Material.iron);
        area = Editable.area(name);
        signName = name;
        setBlockName(PRSigns.MODID + "." + name);
        setBlockTextureName(PRSigns.MODID + ":" + name);
        setCreativeTab(PRSigns.TAB);
        setHardness(1.0F);
        setStepSound(soundTypeMetal);
    }

    /** Takes typed text, a logo choice, or both. */
    public boolean editable() {
        return area != null || Editable.logo(signName) != null;
    }

    public String getSignName() {
        return signName;
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return editable();
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileSign();
    }

    /** Sneak-hitting a blank sign edits it, so it must not break then. */
    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        if (editable() && player.isSneaking()) return false;
        return super.removedByPlayer(world, player, x, y, z, willHarvest);
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hx, float hy, float hz, int meta) {
        return side >= 2 ? side : 8;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        if ((world.getBlockMetadata(x, y, z) & 7) != 0) return;
        int dir = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        int[] facing = {2, 5, 3, 4}; // face the player
        world.setBlockMetadataWithNotify(x, y, z, 8 | facing[dir], 2);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        float d = (meta & 8) != 0 ? 0.5F : 0.0625F;
        float a = d - 0.0625F, b = d;
        switch (meta & 7) {
            case 2: setBlockBounds(0, 0, 1 - b, 1, 1, 1 - a); break;
            case 4: setBlockBounds(1 - b, 0, 0, 1 - a, 1, 1); break;
            case 5: setBlockBounds(a, 0, 0, b, 1, 1); break;
            default: setBlockBounds(0, 0, a, 1, 1, b);
        }
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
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
        return PRSigns.renderId;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        front = register.registerIcon(getTextureName());
        back = register.registerIcon(getTextureName() + "_back");
        blockIcon = front;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return front;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getBackIcon() {
        return back;
    }
}
