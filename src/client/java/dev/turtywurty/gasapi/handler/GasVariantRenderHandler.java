package dev.turtywurty.gasapi.handler;

import dev.turtywurty.gasapi.api.GasVariant;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface GasVariantRenderHandler {
    default void appendTooltip(GasVariant variant, List<Text> tooltip, TooltipType tooltipType) {}

    default int getColor(GasVariant variant, @Nullable BlockRenderView view, @Nullable BlockPos pos) {
        GasRenderHandler handler = GasRenderHandlerRegistry.get(variant.getGas());
        return handler != null ? handler.getColor(view, pos) | 255 << 24 : -1;
    }
}
