package dev.turtywurty.gasapi.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.turtywurty.gasapi.GasApi;
import dev.turtywurty.gasapi.impl.GasVariantImpl;
import net.fabricmc.fabric.api.transfer.v1.storage.TransferVariant;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.Holder;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface GasVariant extends TransferVariant<Gas> {
    Codec<GasVariant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            GasApi.GASES.holderByNameCodec().fieldOf("gas").forGetter(GasVariant::getRegistryEntry),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(GasVariant::getComponentsPatch)
    ).apply(instance, GasVariantImpl::of));

    StreamCodec<RegistryFriendlyByteBuf, GasVariant> PACKET_CODEC = StreamCodec.composite(
            ByteBufCodecs.holderRegistry(GasApi.GASES_REGISTRY_KEY), GasVariant::getRegistryEntry,
            DataComponentPatch.STREAM_CODEC, GasVariant::getComponentsPatch,
            GasVariantImpl::of);

    static GasVariant blank() {
        return of(GasApi.EMPTY);
    }

    static GasVariant of(Gas gas) {
        return of(gas, DataComponentPatch.EMPTY);
    }

    static GasVariant of(Gas gas, DataComponentPatch componentChanges) {
        return GasVariantImpl.of(gas, componentChanges);
    }

    default Gas getGas() {
        return getObject();
    }

    default Holder<Gas> getRegistryEntry() {
        return GasApi.GASES.wrapAsHolder(getGas());
    }
}
