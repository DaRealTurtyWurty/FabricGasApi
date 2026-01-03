package dev.turtywurty.gasapi.api.storage;

import dev.turtywurty.gasapi.GasApi;
import dev.turtywurty.gasapi.api.GasVariant;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class GasStorage {
    public static final BlockApiLookup<Storage<GasVariant>, @Nullable Direction> SIDED =
            BlockApiLookup.get(GasApi.id("sided_gas_storage"), Storage.asClass(), Direction.class);

    public static final ItemApiLookup<Storage<GasVariant>, ContainerItemContext> ITEM =
            ItemApiLookup.get(GasApi.id("item_gas_storage"), Storage.asClass(), ContainerItemContext.class);

    public static final Supplier<Storage<GasVariant>> EMPTY = () -> Objects.requireNonNull(EmptyGasStorage.INSTANCE);

    public static Event<CombinedItemApiProvider> combinedItemApiProvider(Item item) {
        return CombinedProvidersImpl.getOrCreateItemEvent(item);
    }

    public static final Event<CombinedItemApiProvider> GENERAL_COMBINED_PROVIDER = CombinedProvidersImpl.createEvent(false);

    private GasStorage() {}

    static {
        GasStorage.ITEM.registerFallback((stack, context) -> GENERAL_COMBINED_PROVIDER.invoker().find(context));
    }

    @FunctionalInterface
    public interface CombinedItemApiProvider {
        Storage<GasVariant> find(ContainerItemContext context);
    }

    public static class CombinedProvidersImpl {
        public static Event<CombinedItemApiProvider> createEvent(boolean invokeFallback) {
            return EventFactory.createArrayBacked(CombinedItemApiProvider.class, listeners -> context -> {
                List<Storage<GasVariant>> storages = new ArrayList<>();

                for (CombinedItemApiProvider listener : listeners) {
                    Storage<GasVariant> found = listener.find(context);

                    if (found != null) {
                        storages.add(found);
                    }
                }

                if (!storages.isEmpty() && invokeFallback) {
                    Storage<GasVariant> fallbackFound = GasStorage.GENERAL_COMBINED_PROVIDER.invoker().find(context);

                    if (fallbackFound != null) {
                        storages.add(fallbackFound);
                    }
                }

                return storages.isEmpty() ? null : new CombinedStorage<>(storages);
            });
        }

        private static class Provider implements ItemApiLookup.ItemApiProvider<Storage<GasVariant>, ContainerItemContext> {
            private final Event<CombinedItemApiProvider> event = createEvent(true);

            @Override
            @Nullable
            public Storage<GasVariant> find(ItemStack itemStack, ContainerItemContext context) {
                if (!context.getItemVariant().matches(itemStack)) {
                    String errorMessage = String.format(
                            "Query stack %s and ContainerItemContext variant %s don't match.",
                            itemStack,
                            context.getItemVariant()
                    );
                    throw new IllegalArgumentException(errorMessage);
                }

                return event.invoker().find(context);
            }
        }

        public static Event<CombinedItemApiProvider> getOrCreateItemEvent(Item item) {
            ItemApiLookup.ItemApiProvider<Storage<GasVariant>, ContainerItemContext> existingProvider = GasStorage.ITEM.getProvider(item);

            if (existingProvider == null) {
                GasStorage.ITEM.registerForItems(new Provider(), item);
                existingProvider = GasStorage.ITEM.getProvider(item);
            }

            if (existingProvider instanceof Provider registeredProvider) {
                return registeredProvider.event;
            } else {
                String errorMessage = String.format(
                        "An incompatible provider was already registered for item %s. Provider: %s.",
                        item,
                        existingProvider
                );
                throw new IllegalStateException(errorMessage);
            }
        }
    }
}
