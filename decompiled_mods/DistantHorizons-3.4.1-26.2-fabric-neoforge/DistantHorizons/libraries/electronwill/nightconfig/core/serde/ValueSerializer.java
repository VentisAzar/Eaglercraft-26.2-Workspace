package DistantHorizons.libraries.electronwill.nightconfig.core.serde;

public interface ValueSerializer<T, R> {
   R serialize(T var1, SerializerContext var2);
}
