package me.fzzyhmstrs.fzzy_config.updates

import me.fzzyhmstrs.fzzy_config.entry.EntryKeyed
import net.minecraft.network.chat.Component
import org.jetbrains.annotations.ApiStatus.Internal

@Internal
public interface Updatable : EntryKeyed {
   public abstract fun getUpdateManager(): UpdateManager? {
   }

   public abstract fun setUpdateManager(manager: UpdateManager) {
   }

   public open fun update(updateMessage: Component) {
      val var10000: UpdateManager = this.getUpdateManager()
      if (var10000 != null) {
         var10000.update(this, updateMessage)
      }
   }

   public abstract fun isDefault(): Boolean {
   }

   public abstract fun restore() {
   }

   public abstract fun revert() {
   }

   public abstract fun pushState() {
   }

   public abstract fun peekState(): Boolean {
   }

   public abstract fun popState(): Boolean {
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun update(`$this`: Updatable, updateMessage: Component) {
         `$this`.update(updateMessage)
      }
   }
}
