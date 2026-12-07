package com.niferx.dmzgodmentors.mentor;

import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.util.GodRitualHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;

public final class MentorInviteAction {
    private static final double RANGE = 10.0D;

    private MentorInviteAction() {
    }

    public static void toggle(ServerPlayer player, String masterName) {
        if (player == null) {
            return;
        }
        ResourceLocation id = SaiyanMentors.byMasterName(masterName);
        if (id == null || !nearMentor(player, id)) {
            return;
        }
        StatsData data = StatsAccess.get(player);
        if (data == null || !GodRitualHelper.isSaiyan(data)) {
            player.displayClientMessage(Component.translatable("message.dmzgodmentors.not_saiyan"), true);
            return;
        }
        var missingForms = FormGate.missing(data);
        if (!missingForms.isEmpty()) {
            MutableComponent message = Component.translatable("message.dmzgodmentors.need_forms");
            for (Component form : missingForms) {
                message.append(" ").append(form);
            }
            player.displayClientMessage(message, false);
            return;
        }
        boolean invited = MentorInvites.toggle(player, id);
        if (invited) {
            player.displayClientMessage(Component.translatable("message.dmzgodmentors.invited",
                    SaiyanMentors.name(id), MentorInvites.get(player).size(), MentorRitualService.neededDonors()), true);
        } else {
            player.displayClientMessage(Component.translatable("message.dmzgodmentors.uninvited",
                    SaiyanMentors.name(id)), true);
        }
    }

    private static boolean nearMentor(ServerPlayer player, ResourceLocation id) {
        EntityType<?> type = SaiyanMentors.type(id);
        if (type == null) {
            return false;
        }
        AABB box = player.getBoundingBox().inflate(RANGE);
        for (Entity entity : player.level().getEntities(player, box, candidate -> candidate.getType() == type)) {
            if (!MentorRitualService.isClone(entity)) {
                return true;
            }
        }
        return false;
    }
}
