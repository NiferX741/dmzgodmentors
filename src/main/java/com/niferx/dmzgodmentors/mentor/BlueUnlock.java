package com.niferx.dmzgodmentors.mentor;

import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.skills.Skill;
import com.dragonminez.common.util.GodRitualHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class BlueUnlock {
    public static final double REQUIRED = 25.0D;
    private static final String FLAG = "dmzgodmentors_blue_unlocked";
    private static final String EVOLVED_FLAG = "dmzgodmentors_blue_evolved_unlocked";

    private BlueUnlock() {
    }

    public static void tick(ServerPlayer player) {
        StatsData data = StatsAccess.get(player);
        if (data == null || data.getCharacter() == null || !GodRitualHelper.isSaiyan(data)) {
            return;
        }
        double mastery = data.getCharacter().getFormMasteries().getMastery("godritual", "supersaiyangodritual");
        if (mastery < REQUIRED) {
            return;
        }
        Skill skill = data.getSkills().getSkill("godforms");
        if (skill == null) {
            data.getSkills().setSkillLevel("godforms", 0);
            skill = data.getSkills().getSkill("godforms");
        }
        if (skill == null) {
            return;
        }
        boolean changed = false;
        if (skill.getMaxLevel() < 1) {
            skill.setMaxLevel(1);
            changed = true;
        }
        if (skill.getLevel() < 1) {
            skill.setLevel(1);
            changed = true;
        }
        if (!player.getPersistentData().getBoolean(FLAG)) {
            player.getPersistentData().putBoolean(FLAG, true);
            data.getCharacter().setSelectedFormGroup("ssjblue");
            data.getCharacter().setSelectedForm("supersaiyanblue");
            player.displayClientMessage(Component.translatable("message.dmzgodmentors.blue_unlocked"), false);
            changed = true;
        }
        double blueMastery = data.getCharacter().getFormMasteries().getMastery("ssjblue", "supersaiyanblue");
        if (blueMastery >= REQUIRED && !player.getPersistentData().getBoolean(EVOLVED_FLAG)) {
            player.getPersistentData().putBoolean(EVOLVED_FLAG, true);
            data.getCharacter().setSelectedFormGroup("ssjblue");
            data.getCharacter().setSelectedForm("supersaiyanblueevolved");
            player.displayClientMessage(Component.translatable("message.dmzgodmentors.blue_evolved_unlocked"), false);
            changed = true;
        }
        if (changed) {
            StatsAccess.sync(player);
        }
    }
}
