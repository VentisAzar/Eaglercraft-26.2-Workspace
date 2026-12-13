package me.fzzyhmstrs.fzzy_config.updates

import java.util.LinkedHashSet
import java.util.SortedMap
import net.minecraft.network.chat.Component

internal class FlagOnlyUpdateManager : UpdateManager, BasicValidationProvider {
   private final val updates: MutableSet<String> = LinkedHashSet() as java.util.Set

   public override fun update(updatable: Updatable, updateMessage: Component) {
      this.updates.add(updatable.getEntryKey())
   }

   public override fun hasUpdate(scope: String): Boolean {
      return this.updates.contains(scope)
   }

   public override fun getUpdate(scope: String): Updatable? {
      return null
   }

   public override fun addUpdateMessage(key: Updatable, text: Component) {
   }

   public fun getHistory(): Map<Updatable, SortedMap<Long, Component>> {
      return MapsKt.emptyMap()
   }

   public override fun hasChangeHistory(): Boolean {
      return false
   }

   public override fun changeHistory(): List<String> {
      return CollectionsKt.emptyList()
   }

   public override fun changeCount(): Int {
      return 0
   }

   public override fun restoreCount(scope: String): Int {
      return 0
   }

   public override fun restore(scope: String) {
   }

   public override fun forwardsCount(): Int {
      return 0
   }

   public override fun forwardsHandler() {
   }

   public override fun revert() {
   }

   public override fun revertLast() {
   }

   public override fun apply(final: Boolean) {
   }

   public override fun flush(): List<String> {
      return CollectionsKt.emptyList()
   }
}
