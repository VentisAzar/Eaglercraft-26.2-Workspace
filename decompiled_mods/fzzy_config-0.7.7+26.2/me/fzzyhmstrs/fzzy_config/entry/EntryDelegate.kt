package me.fzzyhmstrs.fzzy_config.entry

import kotlin.reflect.KClass
import org.jetbrains.annotations.ApiStatus.Internal

@Internal
public interface EntryDelegate {
   public abstract fun delegateClass(): KClass<*> {
   }
}
