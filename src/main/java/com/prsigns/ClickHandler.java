package com.prsigns;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public class ClickHandler {
    @SubscribeEvent
    public void onClick(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.LEFT_CLICK_BLOCK || event.world.isRemote
                || !event.entityPlayer.isSneaking()) return;
        Block block = event.world.getBlock(event.x, event.y, event.z);
        boolean sign = block instanceof BlockSign && ((BlockSign) block).editable();
        if (!sign && !(block instanceof BlockGuide)) return;

        event.setCanceled(true);
        event.world.markBlockForUpdate(event.x, event.y, event.z);
        event.entityPlayer.openGui(PRSigns.instance, sign ? 0 : 1, event.world, event.x, event.y, event.z);
    }
}
