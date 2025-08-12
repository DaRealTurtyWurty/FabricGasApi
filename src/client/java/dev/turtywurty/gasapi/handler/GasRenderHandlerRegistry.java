package dev.turtywurty.gasapi.handler;

import dev.turtywurty.gasapi.api.Gas;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

public final class GasRenderHandlerRegistry {
    private static final Map<Gas, GasRenderHandler> HANDLERS = new IdentityHashMap<>();

    public static @Nullable GasRenderHandler get(Gas gas) {
        return HANDLERS.get(gas);
    }

    public static void register(Gas gas, GasRenderHandler handler) {
        if(HANDLERS.putIfAbsent(gas, handler) != null) {
            throw new IllegalStateException("Duplicate handler for gas: " + gas);
        }
    }
}
