package dev.turtywurty.gasapi.handler;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import org.jetbrains.annotations.Nullable;

public interface GasRenderHandler {
    default int getColor(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos) {
        return -1;
    }
}
