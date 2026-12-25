package com.prsigns;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import net.minecraftforge.common.MinecraftForge;

@Mod(modid = PRSigns.MODID, name = "Puerto Rico Route Signs", version = "1.0.0")
public class PRSigns {
    public static final String MODID = "prsigns";

    @SidedProxy(clientSide = "com.prsigns.ClientProxy", serverSide = "com.prsigns.CommonProxy")
    public static CommonProxy proxy;

    public static int renderId;
    private static BlockSign first;

    public static final CreativeTabs TAB = new CreativeTabs(MODID) {
        @Override
        public Item getTabIconItem() {
            return Item.getItemFromBlock(first);
        }
    };

    @Mod.Instance(MODID)
    public static PRSigns instance;

    public static SimpleNetworkWrapper network;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.registerRenderer();
        GameRegistry.registerTileEntity(TileGantry.class, "prsigns:gantry");
        GameRegistry.registerTileEntity(TileSign.class, "prsigns:sign");
        network = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        network.registerMessage(GuideMessage.Handler.class, GuideMessage.class, 1, Side.SERVER);
        GameRegistry.registerBlock(new BlockGuide(), ItemGuide.class, "guide_sign");
        GameRegistry.registerTileEntity(TileGuide.class, "prsigns:guide");
        network.registerMessage(EditMessage.Handler.class, EditMessage.class, 0, Side.SERVER);
        NetworkRegistry.INSTANCE.registerGuiHandler(this, proxy);
        MinecraftForge.EVENT_BUS.register(new ClickHandler());
        for (String name : SignList.NAMES) {
            BlockSign block = new BlockSign(name);
            GameRegistry.registerBlock(block, name);
            if (first == null) first = block;
        }
        for (String name : BlockGantry.NAMES) {
            BlockGantry gantry = new BlockGantry(name);
            GameRegistry.registerBlock(gantry, name);
            proxy.registerGantry(gantry, name);
        }
    }
}
