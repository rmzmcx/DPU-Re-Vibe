package me.superckl.dpu.common.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.superckl.dpu.DPURegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record ExclusionEntry(ItemStack stack, boolean delete) {

    public static final Codec<ExclusionEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.CODEC.fieldOf("item").forGetter(ExclusionEntry::stack),
            Codec.BOOL.optionalFieldOf("dpuDelete", false).forGetter(ExclusionEntry::delete))
            .apply(instance, ExclusionEntry::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ExclusionEntry> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, ExclusionEntry::stack,
            ByteBufCodecs.BOOL, ExclusionEntry::delete,
            ExclusionEntry::new);

    public ExclusionEntry {
        stack = sanitize(stack);
    }

    public static ExclusionEntry of(final ItemStack stack, final boolean delete) {
        return new ExclusionEntry(stack, delete);
    }

    private static ItemStack sanitize(final ItemStack stack) {
        if (stack.isEmpty())
            return ItemStack.EMPTY;
        final ItemStack copy = stack.copyWithCount(1);
        copy.remove(DPURegistries.EXCLUDIFIER_DATA.get());
        return copy;
    }
}
