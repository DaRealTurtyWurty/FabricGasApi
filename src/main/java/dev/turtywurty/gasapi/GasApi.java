package dev.turtywurty.gasapi;

import dev.turtywurty.gasapi.api.Gas;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.registry.DefaultedRegistry;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;

public class GasApi implements ModInitializer {
	public static final String MOD_ID = "gasapi";

	public static final RegistryKey<Registry<Gas>> GASES_REGISTRY_KEY = RegistryKey.ofRegistry(id("gases"));
	public static final DefaultedRegistry<Gas> GASES = FabricRegistryBuilder.createDefaulted(GASES_REGISTRY_KEY, GasApi.id("empty"))
			.attribute(RegistryAttribute.MODDED)
			.attribute(RegistryAttribute.SYNCED)
			.buildAndRegister();

	public static final Gas EMPTY = register("empty");
	public static final Gas AIR = register("air");

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}

	@Override
	public void onInitialize() {}

	public static Gas register(String id) {
		Identifier identifier = id(id);
		return register(identifier);
	}

	public static Gas register(Identifier id) {
		return Registry.register(GASES, id, new Gas(id.toString()));
	}
}