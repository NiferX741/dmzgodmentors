package com.niferx.dmzgodmentors.mentor;

import com.dragonminez.common.config.ConfigManager;
import com.dragonminez.common.config.FormConfig;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.util.FormRequisites;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.network.chat.Component;

public final class FormGate {
    private static final Set<String> KNOWN = Set.of(
            "supersaiyan", "supersaiyangrade2", "supersaiyangrade3", "supersaiyanmastered",
            "supersaiyan2", "supersaiyan3");

    private FormGate() {
    }

    public static List<Component> missing(StatsData data) {
        ArrayList<Component> missing = new ArrayList<>();
        if (data == null || data.getCharacter() == null) {
            return missing;
        }
        String race = data.getCharacter().getRaceName();
        if (race == null || race.isEmpty()) {
            return missing;
        }
        var groups = ConfigManager.getAllFormsForRace(race);
        if (groups == null) {
            return missing;
        }
        for (FormConfig group : groups.values()) {
            if (group == null || group.getForms() == null) {
                continue;
            }
            for (FormConfig.FormData form : group.getForms().values()) {
                if (!required(group, form) || obtained(data, group, form)) {
                    continue;
                }
                missing.add(label(form.getName()));
            }
        }
        return missing;
    }

    public static boolean ready(StatsData data) {
        return missing(data).isEmpty() && data != null && data.getCharacter() != null;
    }

    private static boolean required(FormConfig group, FormConfig.FormData form) {
        if (form == null || form.getName() == null || form.getUnlockOnSkillLevel() == null) {
            return false;
        }
        if (form.getUnlockOnSkillLevel() <= 0) {
            return false;
        }
        String type = group.getFormType() == null ? "" : group.getFormType().toLowerCase(Locale.ROOT);
        String name = form.getName().toLowerCase(Locale.ROOT);
        if (!"superforms".equals(type)) {
            return false;
        }
        return !name.contains("oozaru") && !name.contains("4") && form.getUnlockOnSkillLevel() <= 6;
    }

    private static boolean obtained(StatsData data, FormConfig group, FormConfig.FormData form) {
        if (data.getCharacter().getFormsUsedBefore().getFormGroup(group.getGroupName()).contains(form.getName())) {
            return true;
        }
        int level = data.getSkills().getSkillLevel(group.getFormType());
        if (level < form.getUnlockOnSkillLevel()) {
            return false;
        }
        return !FormRequisites.check(data, form, false).isLocked();
    }

    private static Component label(String name) {
        if (name != null && KNOWN.contains(name.toLowerCase(Locale.ROOT))) {
            return Component.translatable("form.dmzgodmentors." + name.toLowerCase(Locale.ROOT));
        }
        return Component.literal(name == null ? "?" : name);
    }
}
