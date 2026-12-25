package com.prsigns;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Client to server: the player pressed Done. */
public class EditMessage implements IMessage {
    private int x, y, z, font, color, logo;
    private String text;

    public EditMessage() {}

    public EditMessage(int x, int y, int z, String text, int font, int color, int logo) {
        this.logo = logo;
        this.x = x;
        this.y = y;
        this.z = z;
        this.text = text;
        this.font = font;
        this.color = color;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
        buf.writeInt(font);
        buf.writeInt(color);
        buf.writeInt(logo);
        ByteBufUtils.writeUTF8String(buf, text);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
        font = buf.readInt();
        color = buf.readInt();
        logo = buf.readInt();
        text = ByteBufUtils.readUTF8String(buf);
    }

    public static class Handler implements IMessageHandler<EditMessage, IMessage> {
        @Override
        public IMessage onMessage(EditMessage m, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            World world = player.worldObj;
            if (player.getDistanceSq(m.x + 0.5, m.y + 0.5, m.z + 0.5) > 64 || !world.blockExists(m.x, m.y, m.z)
                    || !world.canMineBlock(player, m.x, m.y, m.z)) return null;
            TileEntity tile = world.getTileEntity(m.x, m.y, m.z);
            if (!(tile instanceof TileSign)) return null;
            TileSign sign = (TileSign) tile;
            sign.text = m.text.substring(0, Math.min(m.text.length(), TileSign.MAX_LENGTH));
            sign.font = Math.max(0, Math.min(m.font, Fonts.NAMES.length - 1));
            sign.color = Math.max(0, Math.min(m.color, SignColors.RGB.length - 1));
            sign.logo = m.logo == 1 ? 1 : 0;
            sign.markDirty();
            world.markBlockForUpdate(m.x, m.y, m.z);
            return null;
        }
    }
}
