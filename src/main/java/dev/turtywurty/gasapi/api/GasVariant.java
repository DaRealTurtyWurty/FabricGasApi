package dev.turtywurty.gasapi.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.turtywurty.gasapi.GasApi;
import dev.turtywurty.gasapi.impl.GasVariantImpl;
import net.fabricmc.fabric.api.transfer.v1.storage.TransferVariant;
import net.minecraft.component.ComponentChanges;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.entry.RegistryEntry;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface GasVariant extends TransferVariant<Gas> {
    Codec<GasVariant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            GasApi.GASES.getEntryCodec().fieldOf("gas").forGetter(GasVariant::getRegistryEntry),
            ComponentChanges.CODEC.optionalFieldOf("components", ComponentChanges.EMPTY).forGetter(GasVariant::getComponents)
    ).apply(instance, GasVariantImpl::of));

    PacketCodec<RegistryByteBuf, GasVariant> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.registryEntry(GasApi.GASES_REGISTRY_KEY), GasVariant::getRegistryEntry,
            ComponentChanges.PACKET_CODEC, GasVariant::getComponents,
            GasVariantImpl::of);

    static GasVariant blank() {
        return of(GasApi.EMPTY);
    }

    static GasVariant of(Gas gas) {
        return of(gas, ComponentChanges.EMPTY);
    }

    static GasVariant of(Gas gas, ComponentChanges componentChanges) {
        return GasVariantImpl.of(gas, componentChanges);
    }

    default Gas getGas() {
        return getObject();
    }

    default RegistryEntry<Gas> getRegistryEntry() {
        return GasApi.GASES.getEntry(getGas());
    }
}
