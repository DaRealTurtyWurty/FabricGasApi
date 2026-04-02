package dev.turtywurty.gasapi.handler;

import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import org.jetbrains.annotations.Nullable;

public class SimpleGasRenderHandler implements GasRenderHandler {
    protected final int color;

    public SimpleGasRenderHandler(int color) {
        this.color = color;
    }

    @Override
    public int getColor(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos) {
        return color;
    }
}
