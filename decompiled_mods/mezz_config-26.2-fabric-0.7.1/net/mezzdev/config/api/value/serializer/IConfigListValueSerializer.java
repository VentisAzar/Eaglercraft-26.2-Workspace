package net.mezzdev.config.api.value.serializer;

import java.util.List;

public interface IConfigListValueSerializer<T> extends IConfigValueSerializer<List<T>> {
   @Override
   default Class<? extends List<T>> getValueClass() {
      return List.class;
   }

   default ConfigListOrdering getOrdering() {
      return ConfigListOrdering.ORDERED;
   }

   IConfigValueSerializer<T> getElementSerializer();
}
