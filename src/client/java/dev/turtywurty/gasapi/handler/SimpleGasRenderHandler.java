package dev.turtywurty.gasapi.handler;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.jetbrains.annotations.Nullable;

public class SimpleGasRenderHandler implements GasRenderHandler {
    protected final int color;

    public SimpleGasRenderHandler(int color) {
        this.color = color;
    }

    @Override
    public int getColor(@Nullable BlockRenderView view, @Nullable BlockPos pos) {
        return color;
    }
}
