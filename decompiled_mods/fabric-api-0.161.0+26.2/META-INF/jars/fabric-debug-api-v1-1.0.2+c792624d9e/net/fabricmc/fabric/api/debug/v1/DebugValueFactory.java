package net.fabricmc.fabric.api.debug.v1;

@FunctionalInterface
public interface DebugValueFactory<D, T> {
   T create(D var1);
}
