package team.creative.ambientsounds.block;

import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import team.creative.ambientsounds.AmbientSounds;
import team.creative.ambientsounds.engine.AmbientEngineLoadException;
import team.creative.creativecore.common.util.type.list.Tuple;
import team.creative.creativecore.common.util.type.list.TupleList;

public abstract class AmbientBlock {
   public static AmbientBlock parse(String data) throws AmbientEngineLoadException {
      if (data.contains("[")) {
         if (!data.endsWith("]")) {
            throw new AmbientEngineLoadException("Cannot parse block entry " + data);
         }

         String[] parts = data.split("\\[");
         if (parts.length > 2) {
            throw new AmbientEngineLoadException("Cannot parse block entry " + data);
         }

         AmbientBlock block = parseFirst(parts[0]);
         String[] properties = parts[1].substring(0, parts[1].length() - 1).split(",");
         TupleList<String, String> found = new TupleList();

         for (int i = 0; i < properties.length; i++) {
            String[] property = properties[i].split("=");
            if (parts.length != 2) {
               AmbientSounds.LOGGER.error("Found invalid property condition '{}'. It will be ignored. {}", properties[i], data);
            } else {
               found.add(property[0], property[1]);
            }
         }

         return new AmbientBlock.AmbientBlockProperty(block, found);
      } else {
         return parseFirst(data);
      }
   }

   private static AmbientBlock parseFirst(String data) {
      return data.startsWith("#")
         ? new AmbientBlock.AmbientBlockTag(TagKey.create(Registries.BLOCK, Identifier.parse(data.substring(1))))
         : new AmbientBlock.AmbientBlockBlock(Identifier.parse(data));
   }

   public abstract boolean is(BlockState var1);

   public static class AmbientBlockBlock extends AmbientBlock {
      public final Identifier block;

      public AmbientBlockBlock(Identifier block) {
         this.block = block;
      }

      @Override
      public boolean is(BlockState state) {
         return state.typeHolder().is(this.block);
      }
   }

   public static class AmbientBlockProperty extends AmbientBlock {
      public final AmbientBlock block;
      public final TupleList<String, String> properties;

      public AmbientBlockProperty(AmbientBlock block, TupleList<String, String> properties) {
         this.block = block;
         this.properties = properties;
      }

      @Override
      public boolean is(BlockState state) {
         if (!this.block.is(state)) {
            return false;
         }

         for (int i = 0; i < this.properties.size(); i++) {
            Property<? extends Comparable> property = state.getBlock().getStateDefinition().getProperty((String)((Tuple)this.properties.get(i)).key);
            if (property == null) {
               return false;
            }

            Optional value = property.getValue((String)((Tuple)this.properties.get(i)).value);
            if (!value.isPresent() || !state.getValue(property).equals(value.get())) {
               return false;
            }
         }

         return true;
      }
   }

   public static class AmbientBlockTag extends AmbientBlock {
      public final TagKey<Block> tag;

      public AmbientBlockTag(TagKey<Block> tag) {
         this.tag = tag;
      }

      @Override
      public boolean is(BlockState state) {
         return state.is(this.tag);
      }
   }
}
