package com.rivenmc.tool;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public class RivenToolPlugin extends JavaPlugin {

    private static final double PRICE_MULTIPLIER = 5.0;
    private static final Set<String> PRICE_KEYS = Set.of(
            "price", "buy", "sell", "buy-price", "sell-price", "cost", "worth", "starting-price", "min-price"
    );

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("RivenTool 1.21.4 aktif.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("rivenreload")) {
            return false;
        }

        sender.sendMessage("RivenTool: Eklentiler yedekleniyor, sifirdan yaziliyor ve fiyatlar 5x yapiliyor...");

        File pluginsDir = getDataFolder().getParentFile();
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        File backupRoot = new File(getDataFolder(), "backups/" + stamp);

        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            int folderCount = 0;
            int fileCount = 0;
            int priceCount = 0;

            try {
                File[] entries = pluginsDir.listFiles();
                if (entries != null) {
                    for (File dir : entries) {
                        if (!dir.isDirectory() || dir.equals(getDataFolder())) {
                            continue;
                        }

                        folderCount++;
                        copyDirectory(dir, new File(backupRoot, dir.getName()));

                        deleteContentsOnly(dir);
                        buildForPlugin(dir);

                        int[] stats = applyTransforms(dir);
                        fileCount += stats[0];
                        priceCount += stats[1];
                    }
                }

                final int fFolders = folderCount;
                final int fFiles = fileCount;
                final int fPrices = priceCount;

                Bukkit.getScheduler().runTask(this, () -> {
                    sender.sendMessage("RivenTool tamamlandi: " + fFolders + " klasor, "
                            + fFiles + " dosya, " + fPrices + " 5x fiyat. Sunucu yeniden baslatiliyor...");
                    Bukkit.getScheduler().runTaskLater(this,
                            () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "restart"), 40L);
                });
            } catch (Exception ex) {
                getLogger().severe("RivenTool hatasi: " + ex.getMessage());
                Bukkit.getScheduler().runTask(this, () ->
                        sender.sendMessage("RivenTool hata verdi (yedekler guvende): " + ex.getMessage()));
            }
        });

        return true;
    }

    private void buildForPlugin(File dir) throws IOException {
        switch (dir.getName().toLowerCase()) {
            case "economyshopgui" -> writeEconomyShopGui(dir);
            case "nightcore" -> writeNightcore(dir);
            case "authme" -> writeAuthMe(dir);
            case "essentials" -> writeEssentials(dir);
            case "excellentcrates" -> writeExcellentCrates(dir);
            case "floodgate" -> writeFloodgate(dir);
            case "geyser-spigot" -> writeGeyserSpigot(dir);
            case "grimac" -> writeGrimAc(dir);
            case "lpc" -> writeLpc(dir);
            case "luckperms" -> writeLuckPerms(dir);
            case "placeholderapi" -> writePlaceholderApi(dir);
            case "playerauctions" -> writePlayerAuctions(dir);
            case "skript" -> writeSkript(dir);
            case "tab" -> writeTab(dir);
            case "vault" -> writeVault(dir);
            case "viaversion" -> writeViaVersion(dir);
            default -> writeGeneric(dir);
        }
    }

    private void writeEconomyShopGui(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("shop-system.enabled", true);
            cfg.set("shop-system.currency", "VAULT");
            cfg.set("shop-system.multiplier", 5.0);
            cfg.set("debug", false);
        });
        saveYaml(new File(dir, "shops/main.yml"), cfg -> {
            cfg.set("items.diamond.buy", 500.0);
            cfg.set("items.diamond.sell", 100.0);
            cfg.set("items.emerald.buy", 350.0);
            cfg.set("items.emerald.sell", 75.0);
            cfg.set("items.gold_ingot.buy", 150.0);
            cfg.set("items.gold_ingot.sell", 30.0);
        });
    }

    private void writeNightcore(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("plugin.prefix", "&6&lRIVENMC");
            cfg.set("plugin.language", "en");
            cfg.set("debug", false);
        });
    }

    private void writeAuthMe(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("settings.restrictions.maxNicknameLength", 16);
            cfg.set("settings.restrictions.minNicknameLength", 3);
            cfg.set("settings.security.minPasswordLength", 6);
            cfg.set("debug", false);
        });
    }

    private void writeEssentials(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("ops-name-color", "none");
            cfg.set("teleport-safety", true);
            cfg.set("auto-afk", -1);
            cfg.set("starting-balance", 500.0);
            cfg.set("debug", false);
        });
    }

    private void writeExcellentCrates(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("crates.opening-speed", 1);
            cfg.set("crates.use-holograms", true);
            cfg.set("debug", false);
        });
        saveYaml(new File(dir, "crates/starter.yml"), cfg -> {
            cfg.set("name", "&aBaslangic Kasasi");
            cfg.set("price", 250.0);
        });
    }

    private void writeFloodgate(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("username-prefix", ".");
            cfg.set("replace-spaces", true);
            cfg.set("debug", false);
        });
    }

    private void writeGeyserSpigot(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("bedrock.port", 19132);
            cfg.set("remote.auth-type", "floodgate");
            cfg.set("debug", false);
        });
    }

    private void writeGrimAc(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("alerts.enable-console", true);
            cfg.set("alerts.enable-ingame", true);
            cfg.set("debug", false);
        });
    }

    private void writeLpc(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("chat-format", "{prefix}{displayname}&7: &f{message}");
            cfg.set("debug", false);
        });
    }

    private void writeLuckPerms(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("server", "rivenmc-1-21-4");
            cfg.set("storage-method", "h2");
            cfg.set("auto-push-updates", true);
            cfg.set("debug", false);
        });
    }

    private void writePlaceholderApi(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("check_updates", false);
            cfg.set("cloud_enabled", true);
            cfg.set("boolean.true", "Evet");
            cfg.set("boolean.false", "Hayir");
            cfg.set("debug", false);
        });
    }

    private void writePlayerAuctions(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("settings.max-listings-per-player", 10);
            cfg.set("settings.listing-duration-hours", 48);
            cfg.set("settings.min-price", 50.0);
            cfg.set("debug", false);
        });
    }

    private void writeSkript(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("execute-commands-on-chunk-load", false);
            cfg.set("auto-save-interval", 300);
            cfg.set("debug", false);
        });
        File scriptsDir = new File(dir, "scripts");
        scriptsDir.mkdirs();
        Files.writeString(new File(scriptsDir, "riven_info.sk").toPath(),
                "command /rivenbilgi:\n    trigger:\n        send \"&6RivenMC 1.21.4 aktif!\"\n",
                StandardCharsets.UTF_8);
    }

    private void writeTab(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("header-footer.enabled", true);
            cfg.set("header-footer.header", List.of("&6&lRIVENMC &8| &f1.21.4", "&eSifirdan Kuruldu"));
            cfg.set("header-footer.footer", List.of("&aRivenTool Aktif"));
            cfg.set("tablist-name-formatting.enabled", true);
            cfg.set("scoreboard.enabled", false);
            cfg.set("bossbar.enabled", false);
            cfg.set("debug", false);
        });
    }

    private void writeVault(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("update-check", false);
            cfg.set("debug", false);
        });
    }

    private void writeViaVersion(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("check-for-updates", false);
            cfg.set("suppress-conversion-warnings", true);
            cfg.set("debug", false);
        });
    }

    private void writeGeneric(File dir) throws IOException {
        saveYaml(new File(dir, "config.yml"), cfg -> {
            cfg.set("plugin", dir.getName());
            cfg.set("mc-version", "1.21.4");
            cfg.set("price", 100.0);
            cfg.set("debug", false);
        });
    }

    @FunctionalInterface
    private interface YamlBuilder {
        void accept(YamlConfiguration cfg);
    }

    private void saveYaml(File file, YamlBuilder builder) throws IOException {
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        YamlConfiguration cfg = new YamlConfiguration();
        builder.accept(cfg);
        cfg.save(file);
    }

    private int[] applyTransforms(File pluginDir) throws IOException {
        int[] stats = new int[]{0, 0};
        try (Stream<Path> walk = Files.walk(pluginDir.toPath())) {
            List<Path> files = walk.filter(Files::isRegularFile).toList();
            for (Path p : files) {
                String name = p.getFileName().toString().toLowerCase();
                File f = p.toFile();
                if (name.endsWith(".yml") || name.endsWith(".yaml")) {
                    YamlConfiguration cfg = YamlConfiguration.loadConfiguration(f);
                    stats[1] += scalePrices(cfg, PRICE_MULTIPLIER);
                    if (cfg.contains("debug")) {
                        cfg.set("debug", false);
                    }
                    cfg.save(f);
                    stats[0]++;
                } else if (name.endsWith(".json")) {
                    String raw = Files.readString(p, StandardCharsets.UTF_8);
                    Files.writeString(p, raw, StandardCharsets.UTF_8);
                    stats[0]++;
                }
            }
        }
        return stats;
    }

    private int scalePrices(ConfigurationSection section, double multiplier) {
        int count = 0;
        for (String key : section.getKeys(false)) {
            if (section.isConfigurationSection(key)) {
                ConfigurationSection sub = section.getConfigurationSection(key);
                if (sub != null) {
                    count += scalePrices(sub, multiplier);
                }
            } else if (PRICE_KEYS.contains(key.toLowerCase())) {
                if (section.isInt(key)) {
                    section.set(key, (int) Math.round(section.getInt(key) * multiplier));
                    count++;
                } else if (section.isDouble(key)) {
                    section.set(key, section.getDouble(key) * multiplier);
                    count++;
                }
            }
        }
        return count;
    }

    private void deleteContentsOnly(File dir) throws IOException {
        if (!dir.exists()) {
            return;
        }
        try (Stream<Path> walk = Files.walk(dir.toPath())) {
            List<Path> toDelete = walk
                    .filter(path -> !path.equals(dir.toPath()))
                    .sorted(Comparator.reverseOrder())
                    .toList();
            for (Path p : toDelete) {
                Files.deleteIfExists(p);
            }
        }
    }

    private void copyDirectory(File source, File target) throws IOException {
        if (!source.exists()) {
            return;
        }
        try (Stream<Path> walk = Files.walk(source.toPath())) {
            for (Path src : walk.toList()) {
                Path rel = source.toPath().relativize(src);
                Path dst = target.toPath().resolve(rel);
                if (Files.isDirectory(src)) {
                    Files.createDirectories(dst);
                } else {
                    Files.createDirectories(dst.getParent());
                    Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }
}
