package dev.turtywurty.gasapi.api;

import dev.turtywurty.gasapi.GasApi;
import net.fabricmc.fabric.api.lookup.v1.custom.ApiProviderMap;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public final class GasVariantAttributes {
    private static final ApiProviderMap<Gas, GasVariantAttributeHandler> HANDLERS = ApiProviderMap.create();
    private static final GasVariantAttributeHandler DEFAULT_HANDLER = gasVariant -> {
        Holder<Gas> registryEntry = gasVariant.getRegistryEntry();
        if (registryEntry.unwrapKey().isPresent()) {
            Identifier id = registryEntry.unwrapKey().get().identifier();
            return Component.translatable("gas." + id.getNamespace() + "." + id.getPath());
        }

        return Component.translatable("gas." + GasApi.MOD_ID + ".unknown");
    };

    public static void register(Gas gas, GasVariantAttributeHandler handler) {
        if(HANDLERS.putIfAbsent(gas, handler) != null) {
            throw new IllegalArgumentException("Duplicate handler registration for gas " + gas);
        }
    }

    @Nullable
    public static GasVariantAttributeHandler getHandler(Gas gas) {
        return HANDLERS.get(gas);
    }

    public static GasVariantAttributeHandler getHandlerOrDefault(Gas gas) {
        GasVariantAttributeHandler handler = HANDLERS.get(gas);
        return handler == null ? DEFAULT_HANDLER : handler;
    }

    public static Component getName(GasVariant gasVariant) {
        return getHandlerOrDefault(gasVariant.getGas()).getName(gasVariant);
    }
}
