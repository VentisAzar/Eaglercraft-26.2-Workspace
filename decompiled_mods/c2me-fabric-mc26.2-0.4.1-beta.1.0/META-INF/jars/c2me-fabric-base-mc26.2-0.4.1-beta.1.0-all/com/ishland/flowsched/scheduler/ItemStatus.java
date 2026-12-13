package com.ishland.flowsched.scheduler;

import io.reactivex.rxjava3.core.Completable;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

public interface ItemStatus<K, V, Ctx> {
   KeyStatusPair[] EMPTY_DEPENDENCIES = new KeyStatusPair[0];

   default ItemStatus<K, V, Ctx> getPrev() {
      return this.ordinal() > 0 ? this.getAllStatuses()[this.ordinal() - 1] : null;
   }

   default ItemStatus<K, V, Ctx> getNext() {
      ItemStatus<K, V, Ctx>[] allStatuses = this.getAllStatuses();
      return this.ordinal() < allStatuses.length - 1 ? allStatuses[this.ordinal() + 1] : null;
   }

   ItemStatus<K, V, Ctx>[] getAllStatuses();

   int ordinal();

   Completable upgradeToThis(Ctx var1, Cancellable var2);

   Completable postUpgradeToThis(Ctx var1);

   Completable preDowngradeFromThis(Ctx var1, Cancellable var2);

   Completable downgradeFromThis(Ctx var1, Cancellable var2);

   KeyStatusPair<K, V, Ctx>[] getDependencies(ItemHolder<K, V, Ctx, ?> var1);

   default KeyStatusPair<K, V, Ctx>[] getDependenciesToRemove(ItemHolder<K, V, Ctx, ?> holder) {
      KeyStatusPair<K, V, Ctx>[] curDep = holder.getDependencies(this);
      KeyStatusPair<K, V, Ctx>[] newDep = this.getDependencies(holder);
      ObjectOpenHashSet<KeyStatusPair<K, V, Ctx>> toRemove = new ObjectOpenHashSet(curDep);

      for (KeyStatusPair<K, V, Ctx> pair : newDep) {
         toRemove.remove(pair);
      }

      return (KeyStatusPair<K, V, Ctx>[])toRemove.toArray(KeyStatusPair[]::new);
   }

   default KeyStatusPair<K, V, Ctx>[] getDependenciesToAdd(ItemHolder<K, V, Ctx, ?> holder) {
      KeyStatusPair<K, V, Ctx>[] curDep = holder.getDependencies(this);
      KeyStatusPair<K, V, Ctx>[] newDep = this.getDependencies(holder);
      ObjectOpenHashSet<KeyStatusPair<K, V, Ctx>> toAdd = new ObjectOpenHashSet(newDep);

      for (KeyStatusPair<K, V, Ctx> pair : curDep) {
         toAdd.remove(pair);
      }

      return (KeyStatusPair<K, V, Ctx>[])toAdd.toArray(KeyStatusPair[]::new);
   }
}
