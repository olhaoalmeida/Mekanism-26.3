package fr.iglee42.evolvedmekanism.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import org.jspecify.annotations.Nullable;

/**
 * Output of a solidification recipe: either a concrete item, or "the first item of a tag" (resolved lazily, like the 1.21.1 datagen'd recipes did).
 */
public record SolidOutput(@Nullable ItemStackTemplate stack, @Nullable TagKey<Item> tag, int count) {

    private static final Codec<SolidOutput> TAG_CODEC = RecordCodecBuilder.create(i -> i.group(
          net.minecraft.resources.Identifier.CODEC.xmap(id -> TagKey.create(Registries.ITEM, id), TagKey::location).fieldOf("tag").forGetter(o -> o.tag),
          Codec.intRange(1, 99).optionalFieldOf("count", 1).forGetter(SolidOutput::count)
    ).apply(i, (t, c) -> new SolidOutput(null, t, c)));

    public static final Codec<SolidOutput> CODEC = Codec.withAlternative(
          ItemStackTemplate.CODEC.xmap(SolidOutput::of, o -> o.stack == null ? o.resolve() : o.stack), TAG_CODEC);

    public static final StreamCodec<RegistryFriendlyByteBuf, SolidOutput> STREAM_CODEC = StreamCodec.of(
          (buf, o) -> {
              buf.writeBoolean(o.tag != null);
              if (o.tag != null) {
                  buf.writeIdentifier(o.tag.location());
                  ByteBufCodecs.VAR_INT.encode(buf, o.count);
              } else {
                  ItemStackTemplate.STREAM_CODEC.encode(buf, o.stack);
              }
          },
          buf -> buf.readBoolean()
                 ? new SolidOutput(null, TagKey.create(Registries.ITEM, buf.readIdentifier()), ByteBufCodecs.VAR_INT.decode(buf))
                 : of(ItemStackTemplate.STREAM_CODEC.decode(buf)));

    public static SolidOutput of(ItemStackTemplate stack) {
        return new SolidOutput(stack, null, stack.count());
    }

    /** @return true when this is a tag output with no items in the tag (recipe cannot produce anything). */
    public boolean isEmpty() {
        return tag != null && BuiltInRegistries.ITEM.get(tag).map(set -> set.size() == 0).orElse(true);
    }

    /** Resolves to a concrete template. For an empty tag, falls back to a barrier so callers never get null. */
    public ItemStackTemplate resolve() {
        if (stack != null) {
            return stack;
        }
        Optional<ItemStackTemplate> resolved = BuiltInRegistries.ITEM.get(tag).flatMap(set -> set.stream().findFirst())
              .map(holder -> new ItemStackTemplate(holder, count));
        return resolved.orElseGet(() -> new ItemStackTemplate(net.minecraft.world.item.Items.BARRIER.builtInRegistryHolder(), 1));
    }
}
