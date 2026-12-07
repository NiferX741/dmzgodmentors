package com.niferx.dmzgodmentors;

import com.mojang.logging.LogUtils;
import com.niferx.dmzgodmentors.entity.ModEntities;
import com.niferx.dmzgodmentors.entity.ModItems;
import com.niferx.dmzgodmentors.mentor.BlueFormInstaller;
import com.niferx.dmzgodmentors.network.ModNetwork;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(DmzGodMentorsMod.MOD_ID)
public class DmzGodMentorsMod {
    public static final String MOD_ID = "dmzgodmentors";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DmzGodMentorsMod() {
        BlueFormInstaller.install();
        ModNetwork.register();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
    }
}
