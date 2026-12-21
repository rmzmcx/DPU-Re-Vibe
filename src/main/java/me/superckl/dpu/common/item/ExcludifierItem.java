package me.superckl.dpu.common.item;

import java.util.List;

import me.superckl.dpu.common.data.ExcludifierData;
import me.superckl.dpu.common.menu.ExcludifierMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ExcludifierItem extends Item {

    public ExcludifierItem(final Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (hand == InteractionHand.MAIN_HAND && !player.isShiftKeyDown()) {
            if (player instanceof ServerPlayer serverPlayer)
                serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, ignored) -> new ExcludifierMenu(id, inventory),
                        Component.translatable("gui.dpu.excludifier")));
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> tooltip,
            final TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.dpu.excludifier.usage"));
        final ExcludifierData data = ExcludifierData.get(stack);
        if (data.disabled())
            tooltip.add(Component.translatable("tooltip.dpu.excludifier.disabled").withStyle(ChatFormatting.RED));
        if (data.entries().isEmpty())
            return;

        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.dpu.excludifier.excluding"));
        for (int i = 0; i < data.entries().size(); i++) {
            if (i >= 3 && !Screen.hasShiftDown()) {
                tooltip.add(Component.translatable("tooltip.dpu.excludifier.more").withStyle(ChatFormatting.GRAY));
                break;
            }
            tooltip.add(data.entries().get(i).stack().getHoverName());
        }
    }

    @Override
    public boolean hasCraftingRemainingItem(final ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(final ItemStack stack) {
        return stack.copyWithCount(1);
    }
}
