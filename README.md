# ProtectionEnhancer

ProtectionEnhancer is a modern, high-performance Minecraft Spigot/Paper plugin that bypasses the vanilla **Enchantment Protection Factor (EPF) cap of 20 (which limits damage reduction to 80%)**. It introduces a dynamic, asymptotic (logarithmic) damage reduction formula to ensure that high Protection enchantment levels remain useful and rewarding without making players completely invulnerable.

---

## 📖 Background & Problem

In vanilla Minecraft, the total EPF contributed by Protection enchantments is capped at `20`. Because of this, wearing a full set of Protection IV armor (total level 16, EPF 16) is very close to the cap, and custom armor sets with Protection X (10) or Protection XXXI (31) perform exactly the same as Protection IV sets.

**ProtectionEnhancer** solves this by:
1. Identifying and reversing the vanilla Protection reduction at runtime.
2. Recalculating damage using an asymptotic formula where damage decreases continuously as the protection level rises, but never reaches 0 (no total invulnerability).

---

## 🧮 Mathematical Formula

When a player takes damage, the plugin determines the raw damage (after armor but before vanilla protection) and applies the following formula:

$$\text{New Damage} = \text{Raw Damage} \times \left( \frac{100}{100 + (\text{Total Protection Level} \times \text{Coefficient})} \right)$$

*   **Total Protection Level:** The sum of standard Protection (`minecraft:protection`) levels on all 4 equipped armor pieces.
*   **Coefficient:** A configurable multiplier that adjusts the scaling of protection. A higher coefficient results in more damage reduction.

---

## ⚙️ Configuration (`config.yml`)

The default configuration file allows you to customize the behavior of the plugin:

```yaml
# Enable or disable the plugin's custom protection calculation.
enabled: true

# Enable or disable debug logging to the server console.
debug: false

# The coefficient used in the custom Protection damage reduction formula:
# New Damage = Old Damage * (100 / (100 + (Total Protection Level * Coefficient)))
# Default is 0.5. Higher values increase protection; lower values decrease it.
coefficient: 0.5

# List of damage causes that should NOT be reduced by protection.
excluded-causes:
  - VOID
  - SUICIDE
  - STARVATION
  - DROWNING
  - FREEZE
  - SUFFOCATION
```

---

## 🛠️ Commands & Permissions

*   **Command:** `/protectionenhancer reload` (Alias: `/pe reload`)
    *   **Description:** Reloads the configuration file from disk.
    *   **Permission:** `protectionenhancer.admin` (Defaults to OP)

---

## 🏗️ Building the Project

This project targets Java 17+ (built with Java 25 compatibility) and utilizes Gradle (Kotlin DSL).

To build the plugin and generate the shadow JAR:

```bash
# Generate the wrapper if not present
gradle wrapper

# Build and package the plugin
./gradlew shadowJar
```

The compiled output will be generated at:
`build/libs/ProtectionEnhancer-1.0.0.jar`

Copy this JAR to your server's `plugins/` directory and restart/reload the server.

---

## 🔗 Compatibility

*   **API Version:** Minecraft 1.20+ (supports 1.20.x, 1.21.x and newer)
*   **Platform:** Spigot, Paper, Purpur, or any compatible fork.
*   **Enchantment Registry:** Built using cross-version namespace lookups for `minecraft:protection` to prevent crashes or incompatibilities on newer Minecraft versions (1.20.5+ registry changes).
