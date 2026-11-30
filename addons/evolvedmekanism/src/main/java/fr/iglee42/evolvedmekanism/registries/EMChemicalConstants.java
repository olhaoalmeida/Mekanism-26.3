package fr.iglee42.evolvedmekanism.registries;

import mekanism.api.chemical.Chemical;
import mekanism.common.base.IChemicalConstant;
import net.minecraft.resources.ResourceKey;

public enum EMChemicalConstants implements IChemicalConstant {
    NITROGEN(EMChemicals.NITROGEN, 0xFF87C4D3, 0, 77.36F, 807, 1_000),
    CRYONOCTIS(EMChemicals.CRYONOCTIS, 0xFFFFAAD5, 0, 77.36F, 807, 1_000);

    private final ResourceKey<Chemical> key;
    private final int color;
    private final int lightLevel;
    private final float temperature;
    private final float density;
    private final int viscosity;

    /**
     * @param key         The key of the chemical
     * @param color       Visual color in ARGB format
     * @param lightLevel  Light level
     * @param temperature Temperature in Kelvin that the chemical exists as a liquid
     * @param density     Density as a liquid in kg/m^3
     * @param viscosity   Viscosity as a liquid
     */
    EMChemicalConstants(ResourceKey<Chemical> key, int color, int lightLevel, float temperature, float density, int viscosity) {
        this.key = key;
        this.color = color;
        this.lightLevel = lightLevel;
        this.temperature = temperature;
        this.density = density;
        this.viscosity = viscosity;
    }

    @Override
    public ResourceKey<Chemical> key() {
        return key;
    }

    @Override
    public int color() {
        return color;
    }

    @Override
    public float temperature() {
        return temperature;
    }

    @Override
    public float density() {
        return density;
    }

    @Override
    public int viscosity() {
        return viscosity;
    }

    @Override
    public int lightLevel() {
        return lightLevel;
    }
}
