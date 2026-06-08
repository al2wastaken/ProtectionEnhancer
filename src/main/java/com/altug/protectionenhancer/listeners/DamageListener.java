package com.altug.protectionenhancer.listeners;

import com.altug.protectionenhancer.ProtectionEnhancer;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

import java.util.logging.Level;

public class DamageListener implements Listener {

    private final ProtectionEnhancer plugin;
    private final Enchantment protectionEnchant;

    public DamageListener(ProtectionEnhancer plugin) {
        this.plugin = plugin;
        // Fetch the standard protection enchantment using NamespacedKey for cross-version compatibility.
        this.protectionEnchant = Enchantment.getByKey(NamespacedKey.minecraft("protection"));
        if (this.protectionEnchant == null) {
            plugin.getLogger().warning("Could not resolve 'minecraft:protection' enchantment key!");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageEvent event) {
        // Only run if the calculation is enabled
        if (!plugin.isCalculationEnabled()) {
            return;
        }

        // Only affect players
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        // Check if the damage cause is excluded from protection reduction
        String causeName = event.getCause().name();
        if (plugin.getExcludedCauses().contains(causeName)) {
            return;
        }

        if (protectionEnchant == null) {
            return;
        }

        // Calculate total protection level from the 4 armor slots
        int totalProtectionLevel = 0;
        ItemStack[] armor = player.getInventory().getArmorContents();
        for (ItemStack piece : armor) {
            if (piece != null) {
                totalProtectionLevel += piece.getEnchantmentLevel(protectionEnchant);
            }
        }

        // If the player has no Protection enchantment, no need to override vanilla damage calculation
        if (totalProtectionLevel <= 0) {
            return;
        }

        double originalDamage = event.getDamage();

        // 1. Reverse vanilla Protection reduction (EPF).
        // In vanilla Minecraft:
        // - Each level of Protection gives 1 EPF point.
        // - Total EPF points are capped at 20.
        // - Each EPF point reduces damage by 4% (capped at 80% reduction).
        // We calculate what vanilla protection reduced the damage by:
        int vanillaEPF = Math.min(20, totalProtectionLevel);
        double vanillaReductionFactor = 1.0 - (vanillaEPF * 0.04); // e.g., 0.20 for maximum vanilla protection

        // Retrieve the damage after armor reduction but BEFORE vanilla protection was applied.
        double damageBeforeVanillaProtection = originalDamage / vanillaReductionFactor;

        // 2. Apply custom asymptotic protection reduction formula:
        // New Damage = DamageBeforeVanillaProtection * (100 / (100 + (Total Protection Level * Coefficient)))
        double coefficient = plugin.getCoefficient();
        double multiplier = 100.0 / (100.0 + (totalProtectionLevel * coefficient));
        double newDamage = damageBeforeVanillaProtection * multiplier;

        // 3. Set the new damage
        event.setDamage(newDamage);

        // Optional debug logging (if debug mode is enabled in config)
        if (plugin.getConfig().getBoolean("debug", false)) {
            plugin.getLogger().log(Level.INFO, String.format(
                "Custom Protection Applied to %s: Cause=%s | Total Prot Level=%d | Vanilla Damage=%.2f | Raw (No-Prot) Damage=%.2f | Custom Damage=%.2f",
                player.getName(), causeName, totalProtectionLevel, originalDamage, damageBeforeVanillaProtection, newDamage
            ));
        }
    }
}
