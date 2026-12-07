package com.niferx.dmzgodmentors.mentor;

import com.dragonminez.common.config.FormConfig;
import com.dragonminez.common.util.GodRitualHelper;

public final class GodFormMastery {
    private GodFormMastery() {
    }

    public static void ensure() {
        FormConfig.FormData form = GodRitualHelper.formData();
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
