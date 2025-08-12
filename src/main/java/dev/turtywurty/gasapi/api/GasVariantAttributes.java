package dev.turtywurty.gasapi.api;

import dev.turtywurty.gasapi.GasApi;
import net.fabricmc.fabric.api.lookup.v1.custom.ApiProviderMap;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public final class GasVariantAttributes {
    private static final ApiProviderMap<Gas, GasVariantAttributeHandler> HANDLERS = ApiProviderMap.create();
    private static final GasVariantAttributeHandler DEFAULT_HANDLER = gasVariant -> {
        RegistryEntry<Gas> registryEntry = gasVariant.getRegistryEntry();
        if (registryEntry.getKey().isPresent()) {
            Identifier id = registryEntry.getKey().get().getValue();
            return Text.translatable("gas." + id.getNamespace() + "." + id.getPath());
        }

        return Text.translatable("gas." + GasApi.MOD_ID + ".unknown");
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

    public static Text getName(GasVariant gasVariant) {
        return getHandlerOrDefault(gasVariant.getGas()).getName(gasVariant);
    }
}
