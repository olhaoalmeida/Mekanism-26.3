package fr.iglee42.emtools.client;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public class EMToolsClientRegistration {

    //TODO(port): shield "blocking" property overrides (ItemPropertyFunction) no longer exist, the item model json now drives it with a
    // minecraft:using_item condition. Shield rendering goes through the mekanismtools:shield special model renderer (assets/<ns>/items/*.json, texture field),
    // so the old IClientItemExtensions/MekRenderProperties registration is removed. Item color handlers are data driven as well.

    @SubscribeEvent
    public void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
    }

    @SubscribeEvent
    public void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
    }
}
