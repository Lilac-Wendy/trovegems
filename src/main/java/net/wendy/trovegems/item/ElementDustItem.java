package net.wendy.trovegems.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.wendy.trovegems.gem.GemElement;

import java.util.List;


public class ElementDustItem extends Item {
    private final GemElement element;

    public ElementDustItem(Properties properties, GemElement element) {
        super(properties);
        this.element = element;
    }

    public GemElement getElement() {
        return element;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.trovegems.element_dust", element.displayName())
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
