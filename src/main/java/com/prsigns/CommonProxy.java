package com.prsigns;

import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.world.World;

public class CommonProxy implements IGuiHandler {
    public void registerRenderer() {}

    public void registerGantry(BlockGantry block, String name) {}

    /** An empty container: without one, Forge never tells the client to open the screen. */
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return new Container() {
            @Override
            public boolean canInteractWith(EntityPlayer p) {
                return true;
            }
        };
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }
}
