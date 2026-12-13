package net.fabricmc.fabric.api.transfer.v1.storage;

import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.impl.transfer.TransferApiImpl;
import org.jetbrains.annotations.UnmodifiableView;

public interface SlottedStorage<T> extends Storage<T> {
   int getSlotCount();

   SingleSlotStorage<T> getSlot(int var1);

   default @UnmodifiableView List<SingleSlotStorage<T>> getSlots() {
      return TransferApiImpl.makeListView(this);
   }
}
