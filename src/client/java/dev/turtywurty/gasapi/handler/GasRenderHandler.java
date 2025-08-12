package dev.turtywurty.gasapi.handler;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.jetbrains.annotations.Nullable;

public interface GasRenderHandler {
    default int getColor(@Nullable BlockRenderView view, @Nullable BlockPos pos) {
        return -1;
    }
}
