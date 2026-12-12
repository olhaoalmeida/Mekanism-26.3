package fr.iglee42.evolvedmekanism.utils;

import fr.iglee42.evolvedmekanism.blocks.EMBlockOre;
import mekanism.common.block.BlockOre;
import mekanism.common.item.block.MekanismBlockItem;
import mekanism.common.registration.impl.BlockRegistryObject;

public record EMOreBlockType(BlockRegistryObject<EMBlockOre, MekanismBlockItem> stone,
                             BlockRegistryObject<EMBlockOre, MekanismBlockItem> deepslate) {
}