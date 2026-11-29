package fr.iglee42.evolvedmekanism.registries;

import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import mekanism.api.MekanismRegistries;
import mekanism.api.chemical.Chemical;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;

/**
 * Chemicals are datapack entries in Mekanism 10.8+: definitions live in
 * {@code data/evolvedmekanism/mekanism/chemical/*.json}; code only references them by key.
 * TODO(port): the JSON files (uranium, better_gold, plaslitherite, nitrogen, cryonoctis) still have to be created.
 */
public class EMChemicals {

    /** Compatibility shim: chemicals are no longer registered through a DeferredRegister. */
    public static final Registrar CHEMICALS = new Registrar();

    public static final ResourceKey<Chemical> URANIUM = key("uranium");
    public static final ResourceKey<Chemical> BETTER_GOLD = key("better_gold");
    public static final ResourceKey<Chemical> PLASLITHERITE = key("plaslitherite");

    public static final ResourceKey<Chemical> NITROGEN = key("nitrogen");
    public static final ResourceKey<Chemical> CRYONOCTIS = key("cryonoctis");

    private static ResourceKey<Chemical> key(String name) {
        return ResourceKey.create(MekanismRegistries.Keys.CHEMICAL, EvolvedMekanism.rl(name));
    }

    public static class Registrar {

        public void register(IEventBus bus) {
        }
    }
}
