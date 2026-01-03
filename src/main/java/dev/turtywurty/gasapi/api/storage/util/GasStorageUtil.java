package dev.turtywurty.gasapi.api.storage.util;

import dev.turtywurty.gasapi.api.GasVariant;
import dev.turtywurty.gasapi.api.storage.GasStorage;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.impl.transfer.DebugMessages;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.InteractionHand;
import net.minecraft.ReportedException;
import net.minecraft.CrashReport;

import java.util.Objects;

public class GasStorageUtil {
    public static boolean interactWithGasStorage(Storage<GasVariant> storage, Player player, InteractionHand hand) {
        Storage<GasVariant> handStorage = ContainerItemContext.forPlayerInteraction(player, hand).find(GasStorage.ITEM);
        if (handStorage == null)
            return false;

        Item handItem = player.getItemInHand(hand).getItem();

        try {
            return move(storage, handStorage) || move(handStorage, storage);
        } catch (Exception e) {
            CrashReport report = CrashReport.forThrowable(e, "Interacting with gas storage");
            report.addCategory("Interaction details")
                    .setDetail("Player", () -> DebugMessages.forPlayer(player))
                    .setDetail("Hand", hand)
                    .setDetail("Hand item", handItem::toString)
                    .setDetail("Gas storage", () -> Objects.toString(storage, null));
            throw new ReportedException(report);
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
