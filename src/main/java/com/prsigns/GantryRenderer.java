package com.prsigns;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

/** Draws the gantry .obj models in the world and as items. */
public class GantryRenderer extends TileEntitySpecialRenderer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(PRSigns.MODID, "models/gantry.png");
    private static final Map<String, IModelCustom> MODELS = new HashMap<String, IModelCustom>();
    private static final float[] ANGLE = {180, 90, 0, -90};

    private static final ResourceLocation POLE = new ResourceLocation(PRSigns.MODID, "models/sign_pole.png");

    private static ResourceLocation texture(String name) {
        return name.equals("sign_pole") ? POLE : TEXTURE;
    }

    public static void register(BlockGantry block, final String name) {
        final IModelCustom model = AdvancedModelLoader.loadModel(
                new ResourceLocation(PRSigns.MODID, "models/" + name + ".obj"));
        MODELS.put(name, model);
        MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(block), new IItemRenderer() {
            @Override
            public boolean handleRenderType(ItemStack item, ItemRenderType type) {
                return type != ItemRenderType.FIRST_PERSON_MAP;
            }

            @Override
            public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
                return true;
            }

            @Override
            public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
                GL11.glPushMatrix();
                if (type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY) {
                    GL11.glTranslatef(0, -0.5F, 0);
                } else {
                    GL11.glTranslatef(0.5F, 0, 0.5F);
                }
                Minecraft.getMinecraft().getTextureManager().bindTexture(texture(name));
                GL11.glShadeModel(GL11.GL_SMOOTH);
                model.renderAll();
                GL11.glShadeModel(GL11.GL_FLAT);
                GL11.glPopMatrix();
            }
        });
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        Block block = tile.getBlockType();
        if (!(block instanceof BlockGantry)) return;
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5, y, z + 0.5);
        GL11.glRotatef(ANGLE[tile.getBlockMetadata() & 3], 0, 1, 0);
        String name = ((BlockGantry) block).model;
        bindTexture(texture(name));
        GL11.glShadeModel(GL11.GL_SMOOTH);
        MODELS.get(name).renderAll();
        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glPopMatrix();
    }
}
