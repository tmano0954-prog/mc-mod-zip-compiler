package com.prsigns;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/** Client to server: save a guide sign design to the held item or a placed sign. */
public class GuideMessage implements IMessage {
    private boolean held;
    private int x, y, z;
    private NBTTagCompound tag;

    public GuideMessage() {}

    public GuideMessage(TileGuide tile, GuideData data) {
        held = tile == null;
        if (!held) {
            x = tile.xCoord;
            y = tile.yCoord;
            z = tile.zCoord;
        }
        tag = data.write();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(held);
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
        ByteBufUtils.writeTag(buf, tag);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        held = buf.readBoolean();
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
        tag = ByteBufUtils.readTag(buf);
    }

    public static class Handler implements IMessageHandler<GuideMessage, IMessage> {
        @Override
        public IMessage onMessage(GuideMessage m, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            GuideData clean = new GuideData();
            clean.read(m.tag);
            if (m.held) {
                ItemStack stack = player.getHeldItem();
                if (stack == null || !(stack.getItem() instanceof ItemGuide)) return null;
                if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
                stack.getTagCompound().setTag("guide", clean.write());
                player.inventoryContainer.detectAndSendChanges();
            } else if (player.getDistanceSq(m.x + 0.5, m.y + 0.5, m.z + 0.5) <= 64
                    && player.worldObj.blockExists(m.x, m.y, m.z)
                    && player.worldObj.canMineBlock(player, m.x, m.y, m.z)) {
                TileEntity tile = player.worldObj.getTileEntity(m.x, m.y, m.z);
                if (tile instanceof TileGuide) {
                    ((TileGuide) tile).data.read(clean.write());
                    tile.markDirty();
                    player.worldObj.markBlockForUpdate(m.x, m.y, m.z);
                }
            }
            return null;
        }
    }
}
