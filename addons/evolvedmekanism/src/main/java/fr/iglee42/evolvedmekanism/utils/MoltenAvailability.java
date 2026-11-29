package fr.iglee42.evolvedmekanism.utils;

import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;

public final class MoltenAvailability {

    //Mirrors the material forms of the (excluded) datagen MoltenRecipes.FORMS
    private static final List<String> FORM_TAG_PREFIXES = List.of("ingots", "nuggets", "storage_blocks", "dusts", "plates", "gears", "rods", "wires", "coins", "gems");

    private MoltenAvailability() {
    }

    private static TagKey<Item> cItem(String path) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
    }

    public static boolean isObtainable(HolderLookup.Provider registries, Fluid fluid) {
        Identifier id = BuiltInRegistries.FLUID.getKey(fluid);
        if (id == null) {
            return true;
        }
        if (!EvolvedMekanism.MODID.equals(id.getNamespace()) || !id.getPath().startsWith("molten_")) {
            return true;
        }
        String material = id.getPath().substring("molten_".length());
        HolderLookup.RegistryLookup<Item> items = registries.lookupOrThrow(Registries.ITEM);
        for (String prefix : FORM_TAG_PREFIXES) {
            if (tagHasItems(items, cItem(prefix + "/" + material))) {
                return true;
            }
        }
        return extraSourcePresent(items, material);
    }

    public static boolean bucketObtainable(Holder<Item> bucket, HolderLookup.Provider registries) {
        Identifier id = bucket.unwrapKey().map(ResourceKey::identifier).orElse(null);
        if (id == null || !id.getPath().endsWith("_bucket")) {
            return true;
        }
        String fluidPath = id.getPath().substring(0, id.getPath().length() - "_bucket".length());
        if (!fluidPath.startsWith("molten_")) {
            return true;
        }
        ResourceKey<Fluid> fluidKey = ResourceKey.create(Registries.FLUID, Identifier.fromNamespaceAndPath(id.getNamespace(), fluidPath));
        return registries.lookupOrThrow(Registries.FLUID).get(fluidKey)
                .map(holder -> isObtainable(registries, holder.value()))
                .orElse(true);
    }

    private static boolean extraSourcePresent(HolderLookup.RegistryLookup<Item> items, String material) {
        return switch (material) {
            case "clay", "slime", "nether_star" -> true;
            case "ender" -> tagHasItems(items, cItem("ender_pearls"));
            case "pink_slime" -> itemExists(items, Identifier.fromNamespaceAndPath("industrialforegoing", "pink_slime"));
            default -> false;
        };
    }

    private static boolean tagHasItems(HolderLookup.RegistryLookup<Item> items, TagKey<Item> tag) {
        return items.get(tag).filter(set -> set.size() > 0).isPresent();
    }

    private static boolean itemExists(HolderLookup.RegistryLookup<Item> items, Identifier id) {
        return items.get(ResourceKey.create(Registries.ITEM, id)).isPresent();
    }
}
