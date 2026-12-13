package net.mezzdev.config.api.value.serializer;

public interface IConfigKeyValueSerializer<T, K, V> extends IConfigValueSerializer<T> {
   IConfigValueSerializer<K> getKeySerializer();

   IConfigValueSerializer<V> getValueSerializer();

   K getKey(T var1);

   V getValue(T var1);

   T createEntry(K var1, V var2);
}
