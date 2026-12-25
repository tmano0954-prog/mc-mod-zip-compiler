package com.prsigns;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

public class TileSign extends TileEntity {
    public static final int MAX_LENGTH = 24;

    public String text = "";
    public int font = 3; // Series D
    public int color = -1; // -1 = the sign's default
    public int logo;

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setString("text", text);
        tag.setInteger("font", font);
        tag.setInteger("color", color);
        tag.setInteger("logo", logo);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        text = tag.getString("text");
        font = tag.getInteger("font");
        color = tag.getInteger("color");
        logo = tag.getInteger("logo");
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }
}
