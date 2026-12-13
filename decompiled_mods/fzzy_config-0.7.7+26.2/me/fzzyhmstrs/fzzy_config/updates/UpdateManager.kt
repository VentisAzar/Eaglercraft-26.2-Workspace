package me.fzzyhmstrs.fzzy_config.updates

import net.minecraft.network.chat.Component
import org.jetbrains.annotations.ApiStatus.Internal

@Internal
public interface UpdateManager {
   @JvmStatic
   UpdateManager.Base Base = UpdateManager.Base.$$INSTANCE;

   public abstract fun update(updatable: Updatable, updateMessage: Component) {
   }

   public abstract fun hasUpdate(scope: String): Boolean {
   }

   public abstract fun getUpdate(scope: String): Updatable? {
   }

   public abstract fun addUpdateMessage(key: Updatable, text: Component) {
   }

   public abstract fun hasChangeHistory(): Boolean {
   }

   public abstract fun changeHistory(): List<String> {
   }

   public open fun hasChanges(): Boolean {
      return this.changeCount() > 0
   }

   public abstract fun changeCount(): Int {
   }

   public open fun hasRestores(scope: String): Boolean {
      return this.restoreCount(scope) > 0
   }

   public abstract fun restoreCount(scope: String): Int {
   }

   public abstract fun restore(scope: String) {
   }

   public open fun hasForwards(): Boolean {
      return this.forwardsCount() > 0
   }

   public abstract fun forwardsCount(): Int {
   }

   public abstract fun forwardsHandler() {
   }

   public abstract fun revert() {
   }

   public abstract fun revertLast() {
   }

   public abstract fun apply(final: Boolean) {
   }

   public abstract fun flush(): List<String> {
   }

   public companion object Base : BaseUpdateManager

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun hasChanges(`$this`: UpdateManager): Boolean {
         `$this`.hasChanges()
      }

      @Deprecated
      @JvmStatic
      fun hasRestores(`$this`: UpdateManager, scope: java.lang.String): Boolean {
         `$this`.hasRestores(scope)
      }

      @Deprecated
      @JvmStatic
      fun hasForwards(`$this`: UpdateManager): Boolean {
         `$this`.hasForwards()
      }
   }
}
