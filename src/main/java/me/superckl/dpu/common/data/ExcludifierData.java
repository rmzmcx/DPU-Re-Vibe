package me.superckl.dpu.common.data;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.superckl.dpu.DPURegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record ExcludifierData(boolean disabled, List<ExclusionEntry> entries) {

    public static final int MAX_ENTRIES = 1024;
    public static final ExcludifierData EMPTY = new ExcludifierData(false, List.of());

    public static final Codec<ExcludifierData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("disabled", false).forGetter(ExcludifierData::disabled),
            ExclusionEntry.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(ExcludifierData::entries))
            .apply(instance, ExcludifierData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ExcludifierData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ExcludifierData::disabled,
            ExclusionEntry.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ENTRIES)), ExcludifierData::entries,
            ExcludifierData::new);

    public ExcludifierData {
        entries = List.copyOf(entries);
    }

    public static ExcludifierData get(final ItemStack stack) {
        if (!stack.is(DPURegistries.EXCLUDIFIER.get()))
            return EMPTY;
        return stack.getOrDefault(DPURegistries.EXCLUDIFIER_DATA.get(), EMPTY);
    }

    public static void set(final ItemStack stack, final ExcludifierData data) {
        if (data == null || data.isEmpty())
            stack.remove(DPURegistries.EXCLUDIFIER_DATA.get());
        else
            stack.set(DPURegistries.EXCLUDIFIER_DATA.get(), data);
    }

    public boolean isEmpty() {
        return !this.disabled && this.entries.isEmpty();
    }

    public int indexOf(final ItemStack stack) {
        return indexOf(this.entries, stack);
    }

    public ExcludifierData withDisabled(final boolean disabled) {
        if (disabled == this.disabled)
            return this;
        return new ExcludifierData(disabled, this.entries);
    }

    public ExcludifierData add(final ExclusionEntry entry) {
        if (entry.stack().isEmpty() || this.entries.size() >= MAX_ENTRIES || this.indexOf(entry.stack()) != -1)
            return this;
        final List<ExclusionEntry> updated = new ArrayList<>(this.entries);
        updated.add(entry);
        return new ExcludifierData(this.disabled, updated);
    }

    public ExcludifierData remove(final int index) {
        if (index < 0 || index >= this.entries.size())
            return this;
        final List<ExclusionEntry> updated = new ArrayList<>(this.entries);
        updated.remove(index);
        return new ExcludifierData(this.disabled, updated);
    }

    public ExcludifierData withDelete(final int index, final boolean delete) {
        if (index < 0 || index >= this.entries.size())
            return this;
        final ExclusionEntry current = this.entries.get(index);
        if (current.delete() == delete)
            return this;
        final List<ExclusionEntry> updated = new ArrayList<>(this.entries);
        updated.set(index, new ExclusionEntry(current.stack(), delete));
        return new ExcludifierData(this.disabled, updated);
    }

    public ExcludifierData merge(final ExcludifierData other) {
        List<ExclusionEntry> updated = null;
        for (final ExclusionEntry entry : other.entries) {
            if (updated == null && this.indexOf(entry.stack()) != -1)
                continue;
            if (updated == null)
                updated = new ArrayList<>(this.entries);
            if (indexOf(updated, entry.stack()) == -1 && updated.size() < MAX_ENTRIES)
                updated.add(entry);
        }
        return updated == null ? this : new ExcludifierData(this.disabled, updated);
    }

    public static boolean matches(final ItemStack excluded, final ItemStack candidate) {
        if (excluded.isEmpty() || candidate.isEmpty() || !excluded.is(candidate.getItem()))
            return false;
        if (excluded.is(DPURegistries.EXCLUDIFIER.get())) {
            final ItemStack left = excluded.copy();
            final ItemStack right = candidate.copy();
            left.remove(DPURegistries.EXCLUDIFIER_DATA.get());
            right.remove(DPURegistries.EXCLUDIFIER_DATA.get());
            return ItemStack.isSameItemSameComponents(left, right);
        }
        return ItemStack.isSameItemSameComponents(excluded, candidate);
    }

    private static int indexOf(final List<ExclusionEntry> entries, final ItemStack stack) {
        for (int i = 0; i < entries.size(); i++)
            if (matches(entries.get(i).stack(), stack))
                return i;
        return -1;
    }
}
