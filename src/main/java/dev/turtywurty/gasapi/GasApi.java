package dev.turtywurty.gasapi;

import com.mojang.serialization.Lifecycle;
import dev.turtywurty.gasapi.api.Gas;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.core.DefaultedMappedRegistry;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class GasApi implements ModInitializer {
    public static final String MOD_ID = "gasapi";

    public static final ResourceKey<Registry<Gas>> GASES_REGISTRY_KEY = ResourceKey.createRegistryKey(id("gases"));
    public static final DefaultedRegistry<Gas> GASES = FabricRegistryBuilder.from(new DefaultedMappedRegistry<>(GasApi.id("empty").toString(), GASES_REGISTRY_KEY, Lifecycle.stable(), true))
            .attribute(RegistryAttribute.MODDED)
            .attribute(RegistryAttribute.SYNCED)
            .buildAndRegister();

    public static final Gas EMPTY = register("empty");
    public static final Gas AIR = register("air");

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
    }

    public static Gas register(String id) {
        Identifier identifier = id(id);
        return register(identifier);
    }

    public static Gas register(Identifier id) {
        return Registry.register(GASES, id, new Gas(id.toString()));
    }
}