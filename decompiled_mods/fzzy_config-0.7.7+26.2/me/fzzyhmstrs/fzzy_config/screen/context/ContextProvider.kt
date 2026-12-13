package me.fzzyhmstrs.fzzy_config.screen.context

public interface ContextProvider {
   @JvmStatic
   ContextProvider.Companion Companion = ContextProvider.Companion.$$INSTANCE;

   public abstract fun provideContext(builder: ContextResultBuilder) {
   }

   public companion object {
      public fun empty(position: Position): ContextResultBuilder {
         return ContextResultBuilder(position)
      }
   }
}
