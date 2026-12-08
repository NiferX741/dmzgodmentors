package com.niferx.dmzgodmentors.mentor;

import com.dragonminez.common.config.ConfigManager;
import com.dragonminez.common.config.FormConfig;
import com.dragonminez.common.config.GeneralServerConfig;
import com.dragonminez.common.util.GodRitualHelper;

public final class GodFormMastery {
    private GodFormMastery() {
    }

    public static void ensure() {
        patch(GodRitualHelper.formData());
        if (!HalfSaiyanCompat.installed()) {
            return;
        }
        GeneralServerConfig.GodRitualConfig config = GodRitualHelper.config();
        if (config == null) {
            return;
        }
        FormConfig group = ConfigManager.getFormGroup(HalfSaiyanCompat.RACE_ID, config.getGroupName());
        if (group != null) {
            patch(group.getForm(config.getFormName()));
        }
    }

    private static void patch(FormConfig.FormData form) {
        if (form == null) {
            return;
        }
        if (form.getMaxMastery() == null || form.getMaxMastery() <= 0.0D) {
            form.setMaxMastery(100.0D);
            form.setMasteryPerHitDealt(0.025D);
            form.setMasteryPerHitReceived(0.025D);
            form.setPassiveMasteryEveryFiveSeconds(0.01D);
        }
        if (form.getStrMultiplier() == null || form.getStrMultiplier() <= 1.0D) {
            form.setStrMultiplier(4.0D);
            form.setSkpMultiplier(4.0D);
            form.setDefMultiplier(2.8D);
            form.setPwrMultiplier(4.0D);
        }
    }
}
