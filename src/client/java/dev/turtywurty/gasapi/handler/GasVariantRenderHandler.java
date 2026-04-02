package dev.turtywurty.gasapi.handler;

import dev.turtywurty.gasapi.api.GasVariant;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface GasVariantRenderHandler {
    default void appendTooltip(GasVariant variant, List<Component> tooltip, TooltipFlag tooltipType) {}

    default int getColor(GasVariant variant, @Nullable BlockAndTintGetter view, @Nullable BlockPos pos) {
        GasRenderHandler handler = GasRenderHandlerRegistry.get(variant.getGas());
        return handler != null ? handler.getColor(view, pos) | 255 << 24 : -1;
    }
}
