package squeek.appleskin.shadowed.blue.endless.jankson.impl.serializer;

import squeek.appleskin.shadowed.blue.endless.jankson.api.DeserializationException;
import squeek.appleskin.shadowed.blue.endless.jankson.api.Marshaller;

@FunctionalInterface
public interface InternalDeserializerFunction<B> {
   B deserialize(Object var1, Marshaller var2) throws DeserializationException;
}
