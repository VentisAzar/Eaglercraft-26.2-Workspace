package dev.isxander.controlify.contextual;

public interface Rule<K> {
   K key();

   ContextualPredicate predicate();

   default boolean matches(ContextualState state) {
      return this.predicate().matches(state);
   }
}
