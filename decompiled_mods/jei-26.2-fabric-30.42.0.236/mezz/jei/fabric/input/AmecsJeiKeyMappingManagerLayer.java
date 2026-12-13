package mezz.jei.fabric.input;

import com.mojang.blaze3d.platform.InputConstants.Key;
import de.siphalor.amecs.key_modifiers.impl.AmecsKeyMappingManagerLayer;
import java.util.stream.Stream;
import net.minecraft.client.KeyMapping;

public class AmecsJeiKeyMappingManagerLayer extends AmecsKeyMappingManagerLayer {
   public boolean accepts(KeyMapping keyMapping) {
      return keyMapping instanceof AmecsKeyMappingWithContext || keyMapping instanceof FabricKeyMapping;
   }

   public Stream<KeyMapping> getAllMappings() {
      return super.getAllMappings().filter(AmecsJeiKeyMappingManagerLayer::isActive);
   }

   public Stream<KeyMapping> getMappingsForInput(Key input) {
      return super.getMappingsForInput(input).filter(AmecsJeiKeyMappingManagerLayer::isActive);
   }

   private static boolean isActive(KeyMapping keyMapping) {
      return switch (keyMapping) {
         case AmecsKeyMappingWithContext jeiKeyMapping -> jeiKeyMapping.isContextActive();
         case FabricKeyMapping jeiKeyMapping -> jeiKeyMapping.isContextActive();
         default -> false;
      };
   }
}
