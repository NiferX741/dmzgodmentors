package com.niferx.dmzgodmentors.mentor;

import com.dragonminez.common.config.ConfigManager;
import com.dragonminez.common.config.SkillsConfig;
import com.niferx.dmzgodmentors.DmzGodMentorsMod;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod.EventBusSubscriber(modid = DmzGodMentorsMod.MOD_ID)
public final class GotenOfferings {
    private static final Logger LOG = LogManager.getLogger();

    private GotenOfferings() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        SkillsConfig config = ConfigManager.getSkillsConfig();
        if (config == null) {
            return;
        }
        Map<String, List<String>> offerings = config.getSkillOfferings();
        if (offerings.containsKey("goten")) {
            return;
        }
        ArrayList<String> skills = new ArrayList<>();
        skills.add("kamehameha");
        skills.add("fusion");
        skills.add("kicontrol");
        offerings.put("goten", skills);
        LOG.info("Goten can now teach kamehameha, fusion and ki control");
    }
}
