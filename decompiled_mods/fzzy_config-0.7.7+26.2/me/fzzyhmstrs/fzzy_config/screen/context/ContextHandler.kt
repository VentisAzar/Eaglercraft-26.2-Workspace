package me.fzzyhmstrs.fzzy_config.screen.context

public interface ContextHandler {
   public abstract fun handleContext(contextType: ContextType, position: Position): Boolean {
   }
}
