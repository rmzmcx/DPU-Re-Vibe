package me.superckl.dpu.common.network;

import java.util.List;

import me.superckl.dpu.DPUMod;
import me.superckl.dpu.common.data.ExcludifierData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class DPUPayloads {

    private DPUPayloads() {}

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(DPUMod.MOD_ID, path);
    }

    public record AddExclusion(ItemStack stack, boolean delete, boolean fromSearch) implements CustomPacketPayload {

        public static final Type<AddExclusion> TYPE = new Type<>(id("add_exclusion"));

        public static final StreamCodec<RegistryFriendlyByteBuf, AddExclusion> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC, AddExclusion::stack,
                ByteBufCodecs.BOOL, AddExclusion::delete,
                ByteBufCodecs.BOOL, AddExclusion::fromSearch,
                AddExclusion::new);

        @Override
        public Type<AddExclusion> type() {
            return TYPE;
        }
    }

    public record SetDeletion(int index, boolean delete) implements CustomPacketPayload {

        public static final Type<SetDeletion> TYPE = new Type<>(id("set_deletion"));

        public static final StreamCodec<RegistryFriendlyByteBuf, SetDeletion> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SetDeletion::index,
                ByteBufCodecs.BOOL, SetDeletion::delete,
                SetDeletion::new);

        @Override
        public Type<SetDeletion> type() {
            return TYPE;
        }
    }

    public record RemoveExclusions(List<Integer> indices) implements CustomPacketPayload {

        public static final Type<RemoveExclusions> TYPE = new Type<>(id("remove_exclusions"));

        public static final StreamCodec<RegistryFriendlyByteBuf, RemoveExclusions> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(ExcludifierData.MAX_ENTRIES)), RemoveExclusions::indices,
                RemoveExclusions::new);

        @Override
        public Type<RemoveExclusions> type() {
            return TYPE;
        }
    }

    public record ToggleDisabled() implements CustomPacketPayload {

        public static final ToggleDisabled INSTANCE = new ToggleDisabled();
        public static final Type<ToggleDisabled> TYPE = new Type<>(id("toggle_disabled"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ToggleDisabled> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public Type<ToggleDisabled> type() {
            return TYPE;
        }
    }

    public record ConfigSync(boolean allowDelete, boolean noCreativeSearch, boolean easyRecipe,
            boolean allowNbtCopying, boolean allowNbtClearing) implements CustomPacketPayload {

        public static final Type<ConfigSync> TYPE = new Type<>(id("config_sync"));

        public static final StreamCodec<RegistryFriendlyByteBuf, ConfigSync> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, ConfigSync::allowDelete,
                ByteBufCodecs.BOOL, ConfigSync::noCreativeSearch,
                ByteBufCodecs.BOOL, ConfigSync::easyRecipe,
                ByteBufCodecs.BOOL, ConfigSync::allowNbtCopying,
                ByteBufCodecs.BOOL, ConfigSync::allowNbtClearing,
                ConfigSync::new);

        @Override
        public Type<ConfigSync> type() {
            return TYPE;
        }
    }
}
