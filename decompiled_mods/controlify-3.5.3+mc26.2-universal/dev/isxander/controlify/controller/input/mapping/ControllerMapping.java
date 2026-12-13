package dev.isxander.controlify.controller.input.mapping;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.controller.impl.ControllerStateImpl;
import dev.isxander.controlify.controller.input.ControllerState;
import dev.isxander.controlify.controller.input.DeadzoneGroup;
import dev.isxander.controlify.controller.input.ModifiableControllerState;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.resources.Identifier;

public record ControllerMapping(List<MappingEntry> mappings, LinkedHashMap<Identifier, DeadzoneGroup> deadzones) implements StateMapper {
   public static final Codec<ControllerMapping> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            MappingEntry.codec().listOf().fieldOf("mappings").forGetter(ControllerMapping::mappings),
            Codec.unboundedMap(Identifier.CODEC, DeadzoneGroup.CODEC)
               .xmap(LinkedHashMap::new, map -> map)
               .fieldOf("deadzones")
               .forGetter(ControllerMapping::deadzones)
         )
         .apply(instance, ControllerMapping::new)
   );
   public static final ControllerMapping NO_MAPPING = new ControllerMapping.Builder().build();

   @Override
   public ControllerState mapState(ControllerState state) {
      if (this.mappings.isEmpty()) {
         return state;
      }

      ModifiableControllerState newState = new ControllerStateImpl();

      for (MappingEntry mapping : this.mappings) {
         mapping.apply(state, newState);
      }

      return newState;
   }

   public static class Builder {
      private final List<MappingEntry> mappings = new ArrayList<>();
      private final LinkedHashMap<Identifier, DeadzoneGroup> deadzones = new LinkedHashMap<>();

      public ControllerMapping.Builder putMapping(MappingEntry mapping) {
         if (mapping == null) {
            return this;
         }

         this.mappings.add(mapping);
         return this;
      }

      public ControllerMapping.Builder putDeadzoneGroups(Iterable<DeadzoneGroup> deadzoneGroup) {
         for (DeadzoneGroup group : deadzoneGroup) {
            this.deadzones.put(group.name(), group);
         }

         return this;
      }

      public ControllerMapping build() {
         return new ControllerMapping(this.mappings, this.deadzones);
      }
   }
}
