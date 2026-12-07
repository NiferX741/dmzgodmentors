package com.niferx.dmzgodmentors.client;

import com.dragonminez.client.events.DMZClientEvent;
import com.dragonminez.client.gui.dialogue.DialogueOption;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.util.GodRitualHelper;
import com.niferx.dmzgodmentors.DmzGodMentorsMod;
import com.niferx.dmzgodmentors.mentor.FormGate;
import com.niferx.dmzgodmentors.mentor.SaiyanMentors;
import com.niferx.dmzgodmentors.network.InviteMentorC2S;
import com.niferx.dmzgodmentors.network.ModNetwork;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DmzGodMentorsMod.MOD_ID, value = Dist.CLIENT)
public final class MentorDialogue {
    private MentorDialogue() {
    }

    @SubscribeEvent
    public static void onOptions(DMZClientEvent.NpcDialogueOptionsEvent event) {
        if (SaiyanMentors.byMasterName(event.getNpcId()) == null) {
            return;
        }
        DialogueOption option = DialogueOption.of(
                "god_ritual",
                Component.translatable("gui.dmzgodmentors.invite_ritual"),
                () -> ModNetwork.CHANNEL.sendToServer(new InviteMentorC2S(event.getNpcId())));
        StatsData stats = event.getStats();
        if (stats == null || !GodRitualHelper.isSaiyan(stats)) {
            option = option.locked(Component.translatable("message.dmzgodmentors.not_saiyan"), List.of());
        } else {
            var missing = FormGate.missing(stats);
            if (!missing.isEmpty()) {
                option = option.locked(Component.translatable("message.dmzgodmentors.need_forms"), missing);
            }
        }
        event.getOptions().add(option);
    }
}
