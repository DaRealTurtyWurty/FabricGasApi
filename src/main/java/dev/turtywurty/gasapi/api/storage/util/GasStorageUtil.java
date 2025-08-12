package dev.turtywurty.gasapi.api.storage.util;

import dev.turtywurty.gasapi.api.GasVariant;
import dev.turtywurty.gasapi.api.storage.GasStorage;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.impl.transfer.DebugMessages;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.Hand;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;

import java.util.Objects;

public class GasStorageUtil {
    public static boolean interactWithGasStorage(Storage<GasVariant> storage, PlayerEntity player, Hand hand) {
        Storage<GasVariant> handStorage = ContainerItemContext.forPlayerInteraction(player, hand).find(GasStorage.ITEM);
        if (handStorage == null)
            return false;

        Item handItem = player.getStackInHand(hand).getItem();

        try {
            return move(storage, handStorage) || move(handStorage, storage);
        } catch (Exception e) {
            CrashReport report = CrashReport.create(e, "Interacting with gas storage");
            report.addElement("Interaction details")
                    .add("Player", () -> DebugMessages.forPlayer(player))
                    .add("Hand", hand)
                    .add("Hand item", handItem::toString)
                    .add("Gas storage", () -> Objects.toString(storage, null));
            throw new CrashException(report);
        }
    }

    private static boolean move(Storage<GasVariant> from, Storage<GasVariant> to) {
        for (StorageView<GasVariant> view : from.nonEmptyViews()) {
            GasVariant resource = view.getResource();

            long maxExtracted;
            try(Transaction transaction = Transaction.openOuter()) {
                maxExtracted = view.extract(resource, Long.MAX_VALUE, transaction);
            }

            try(Transaction transaction = Transaction.openOuter()) {
                long accepted = to.insert(resource, maxExtracted, transaction);
                if(accepted > 0 && view.extract(resource, accepted, transaction) == accepted) {
                    transaction.commit();
                    return true;
                }
            }
        }

        return false;
    }

    private GasStorageUtil() {
        throw new AssertionError();
    }
}
