package com.altug.protectionenhancer;

import com.altug.protectionenhancer.listeners.DamageListener;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public final class ProtectionEnhancer extends JavaPlugin implements CommandExecutor, TabCompleter {

    private static ProtectionEnhancer instance;
    private double coefficient;
    private boolean isCalculationEnabled;
    private List<String> excludedCauses;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();
        loadConfiguration();

        // Register listener
        getServer().getPluginManager().registerEvents(new DamageListener(this), this);

        // Register command
        var cmd = getCommand("protectionenhancer");
        if (cmd != null) {
            cmd.setExecutor(this);
            cmd.setTabCompleter(this);
        }

        getLogger().info("ProtectionEnhancer successfully enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("ProtectionEnhancer disabled.");
    }

    /**
     * Loads/reloads the configuration values.
     */
    public void loadConfiguration() {
        reloadConfig();
        this.isCalculationEnabled = getConfig().getBoolean("enabled", true);
        this.coefficient = getConfig().getDouble("coefficient", 10.0);
        this.excludedCauses = getConfig().getStringList("excluded-causes");
        getLogger().info("Configuration loaded. Enabled: " + isCalculationEnabled + ", Coefficient: " + coefficient);
    }

    public double getCoefficient() {
        return coefficient;
    }

    public boolean isCalculationEnabled() {
        return isCalculationEnabled;
    }

    public List<String> getExcludedCauses() {
        return excludedCauses;
    }

    public static ProtectionEnhancer getInstance() {
        return instance;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("protectionenhancer.admin")) {
                sender.sendMessage(Component.text("You do not have permission to run this command.", NamedTextColor.RED));
                return true;
            }
            loadConfiguration();
            sender.sendMessage(Component.text("ProtectionEnhancer configuration has been successfully reloaded!", NamedTextColor.GREEN));
            return true;
        }

        sender.sendMessage(Component.text("Usage: /protectionenhancer reload", NamedTextColor.YELLOW));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1 && sender.hasPermission("protectionenhancer.admin")) {
            return List.of("reload");
        }
        return Collections.emptyList();
    }
}
