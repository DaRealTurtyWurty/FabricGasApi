package dev.turtywurty.gasapi.api.storage.item;

import dev.turtywurty.gasapi.api.Gas;
import dev.turtywurty.gasapi.api.GasVariant;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.BlankVariantView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.InsertionOnlyStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

public class EmptyItemGasStorage implements InsertionOnlyStorage<GasVariant> {
    private final ContainerItemContext context;
    private final Item emptyItem;
    private final Function<ItemVariant, ItemVariant> emptyToFullMapping;
    private final Gas insertableGas;
    private final long insertableAmount;
    private final List<StorageView<GasVariant>> blankView;

    public EmptyItemGasStorage(ContainerItemContext context, Item fullItem, Gas insertableGas, long insertableAmount) {
        this(context, emptyVariant -> ItemVariant.of(fullItem, emptyVariant.getComponentsPatch()), insertableGas, insertableAmount);
    }

    public EmptyItemGasStorage(ContainerItemContext context, Function<ItemVariant, ItemVariant> emptyToFullMapping, Gas insertableGas, long insertableAmount) {
        StoragePreconditions.notNegative(insertableAmount);

        this.context = context;
        this.emptyItem = context.getItemVariant().getItem();
        this.emptyToFullMapping = emptyToFullMapping;
        this.insertableGas = insertableGas;
        this.insertableAmount = insertableAmount;
        this.blankView = List.of(new BlankVariantView<>(GasVariant.blank(), insertableAmount));
    }

    @Override
    public long insert(GasVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);

        if(!context.getItemVariant().isOf(emptyItem)) return 0;

        if(resource.isOf(insertableGas) && maxAmount >= insertableAmount) {
            ItemVariant fullItem = emptyToFullMapping.apply(context.getItemVariant());
            if(context.exchange(fullItem, 1, transaction) == 1) {
                return insertableAmount;
            }
        }

        return 0;
    }

    @Override
    public @NotNull Iterator<StorageView<GasVariant>> iterator() {
        return blankView.iterator();
    }

    @Override
    public String toString() {
        return "EmptyItemGasStorage{" +
                "context=" + context +
                ", emptyItem=" + emptyItem +
                ", insertableGas=" + insertableGas +
                ", insertableAmount=" + insertableAmount +
                '}';
    }
}
