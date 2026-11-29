package fr.iglee42.emtools.client;

/**
 * TODO(port): Mekanism 10.8 removed {@code mekanism.tools.client.ShieldTextures}. Shield textures are now supplied by the {@code mekanismtools:shield}
 * special model renderer (see {@code RenderMekanismShieldItem.UnbakedShield}) through {@code assets/<ns>/items/*.json}. The fields are kept as {@link Object}
 * only so that the legacy mixins (ShieldTexturesMixin / ToolsRenderMekanismShieldItemMixin, outside client/) can be removed in a separate step.
 */
public class EMShieldTextures {

    public static Object BETTER_GOLD;
    public static Object PLASLITHERITE;
    public static Object REFINED_REDSTONE;
    public static Object NOCTIS_ROZULI;
}
