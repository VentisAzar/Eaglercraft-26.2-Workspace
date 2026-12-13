package dev.isxander.controlify.controller.input.mapping;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;

public class MappingEntryTypeAdapter implements JsonDeserializer<MappingEntry> {
   public MappingEntry deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
      MappingEntryTypeAdapter.InOutRecord inOut = (MappingEntryTypeAdapter.InOutRecord)context.deserialize(json, MappingEntryTypeAdapter.InOutRecord.class);

      Type type = switch (inOut.inputType()) {
         case BUTTON -> {
            switch (inOut.outputType()) {
               case BUTTON:
                  yield MappingEntry.FromButton.ToButton.class;
               case AXIS:
                  yield MappingEntry.FromButton.ToAxis.class;
               case HAT:
                  yield MappingEntry.FromButton.ToHat.class;
               case NOTHING:
                  throw new IllegalStateException();
               default:
                  throw new MatchException(null, null);
            }
         }
         case AXIS -> {
            switch (inOut.outputType()) {
               case BUTTON:
                  yield MappingEntry.FromAxis.ToButton.class;
               case AXIS:
                  yield MappingEntry.FromAxis.ToAxis.class;
               case HAT:
                  yield MappingEntry.FromAxis.ToHat.class;
               case NOTHING:
                  throw new IllegalStateException();
               default:
                  throw new MatchException(null, null);
            }
         }
         case HAT -> {
            switch (inOut.outputType()) {
               case BUTTON:
                  yield MappingEntry.FromHat.ToButton.class;
               case AXIS:
                  yield MappingEntry.FromHat.ToAxis.class;
               case HAT:
                  yield MappingEntry.FromHat.ToHat.class;
               case NOTHING:
                  throw new IllegalStateException();
               default:
                  throw new MatchException(null, null);
            }
         }
         case NOTHING -> {
            switch (inOut.outputType()) {
               case BUTTON:
                  yield MappingEntry.FromNothing.ToButton.class;
               case AXIS:
                  yield MappingEntry.FromNothing.ToAxis.class;
               case HAT:
                  yield MappingEntry.FromNothing.ToHat.class;
               case NOTHING:
                  throw new IllegalStateException();
               default:
                  throw new MatchException(null, null);
            }
         }
      };
      return (MappingEntry)context.deserialize(json, type);
   }

   private record InOutRecord(MapType inputType, MapType outputType) {
   }
}
