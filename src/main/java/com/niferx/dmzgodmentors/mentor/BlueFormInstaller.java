package com.niferx.dmzgodmentors.mentor;

import com.niferx.dmzgodmentors.DmzGodMentorsMod;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.minecraftforge.fml.loading.FMLPaths;

public final class BlueFormInstaller {
    private BlueFormInstaller() {
    }

    public static void install() {
        installRace("saiyan");
        if (HalfSaiyanCompat.installed()) {
            installRace(HalfSaiyanCompat.RACE_ID);
        }
    }

    private static void installRace(String race) {
        Path directory = FMLPaths.CONFIGDIR.get().resolve("dragonminez").resolve("races").resolve(race).resolve("forms");
        write(directory.resolve("ssjblue.json"), "/data/dmzgodmentors/forms/ssjblue.json", "\"formType\": \"superforms\"");
        write(directory.resolve("ssjgod.json"), "/data/dmzgodmentors/forms/ssjgod.json", "\"groupName\": \"ssjgod\"");
    }

    private static void write(Path file, String resource, String marker) {
        try (InputStream input = BlueFormInstaller.class.getResourceAsStream(resource)) {
            if (input == null) {
                return;
            }
            if (Files.exists(file) && Files.readString(file).contains(marker)) {
                return;
            }
            Files.createDirectories(file.getParent());
            Files.copy(input, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception exception) {
            DmzGodMentorsMod.LOGGER.warn("Could not install {}", file.getFileName(), exception);
        }
    }
}
