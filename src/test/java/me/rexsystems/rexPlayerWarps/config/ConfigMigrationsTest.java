package me.rexsystems.rexPlayerWarps.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigMigrationsTest {

    @Test
    void replacesOnlyListsThatStillMatchTheOldDefault() {
        YamlConfiguration user = new YamlConfiguration();
        user.set("messages.help", ConfigMigrations.V1_HELP);
        user.set("messages.warp-lore", List.of("<gray>My own lore"));
        YamlConfiguration defaults = new YamlConfiguration();
        defaults.set("messages.help", List.of("new help"));
        defaults.set("messages.warp-lore", List.of("new lore"));

        int changed = ConfigMigrations.refreshUntouched(user, defaults);

        assertEquals(1, changed);
        assertEquals(List.of("new help"), user.getStringList("messages.help"));
        assertEquals(List.of("<gray>My own lore"), user.getStringList("messages.warp-lore"));
    }
}
