package DistantHorizons.libraries.electronwill.nightconfig.core.serde;

import java.util.Optional;

public interface ValueDeserializer<T, R> {
   R deserialize(T var1, Optional<TypeConstraint> var2, DeserializerContext var3);
}
