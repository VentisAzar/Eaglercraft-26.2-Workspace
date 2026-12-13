package DistantHorizons.libraries.electronwill.nightconfig.core.serde;

@FunctionalInterface
public interface ValueSerializerProvider<V, R> {
   ValueSerializer<V, R> provide(Class<?> var1, SerializerContext var2);
}
