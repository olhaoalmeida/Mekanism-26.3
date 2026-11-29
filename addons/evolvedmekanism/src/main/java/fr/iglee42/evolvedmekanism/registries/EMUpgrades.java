package fr.iglee42.evolvedmekanism.registries;

import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import fr.iglee42.evolvedmekanism.interfaces.EMUpgradeIds;
import mekanism.api.MekanismRegistries;
import mekanism.api.upgrade.Upgrade;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/// Upgrades are data driven in Mekanism 10.8, so these are only keys (the upgrade definitions and the support tags are provided by data packs).
public class EMUpgrades {

    private EMUpgrades() {
    }

    public static final ResourceKey<Upgrade> RADIOACTIVE_UPGRADE = EMUpgradeIds.RADIOACTIVE;
    public static final ResourceKey<Upgrade> SOLAR_UPGRADE = EMUpgradeIds.SOLAR;
    public static final ResourceKey<Upgrade> LUNAR_UPGRADE = EMUpgradeIds.LUNAR;

    /// Tags used by the `AttributeUpgradeSupport` of our blocks. Each one must contain the supported upgrades (see the data pack).
    public static class Tags {

        private Tags() {
        }

        /// muffling, anchor and solar
        public static final TagKey<Upgrade> SOLAR_GENERATOR = tag("upgrade_support/solar_generator");
        /// muffling, anchor and lunar
        public static final TagKey<Upgrade> LUNAR_GENERATOR = tag("upgrade_support/lunar_generator");

        private static TagKey<Upgrade> tag(String path) {
            return TagKey.create(MekanismRegistries.Keys.UPGRADES, EvolvedMekanism.rl(path));
        }
    }
}
