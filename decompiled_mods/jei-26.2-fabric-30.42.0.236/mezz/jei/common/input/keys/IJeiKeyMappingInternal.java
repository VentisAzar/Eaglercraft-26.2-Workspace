package mezz.jei.common.input.keys;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public interface IJeiKeyMappingInternal extends IJeiKeyMappingWithExtraModifiers {
   @Override
   boolean isActiveAndMatches(Key var1);

   @Override
   default boolean isActiveAndMatchesAllowingExtraModifiers(Key key) {
      return this.isActiveAndMatches(key);
   }

   @Override
   boolean isUnbound();

   @Override
   Component getTranslatedKeyMessage();

   KeyMapping getKeyMapping();

   boolean isDown();

   IJeiKeyMappingInternal register(Consumer<KeyMapping> var1);

   static boolean isKeyDown(Key key) {
      if (InputConstants.UNKNOWN.equals(key)) {
         return false;
      }

      Minecraft minecraft = Minecraft.getInstance();
      long windowHandle = minecraft.getWindow().handle();

      return switch (key.getType()) {
         case KEYSYM -> InputConstants.isKeyDown(minecraft.getWindow(), key.getValue());
         case MOUSE -> GLFW.glfwGetMouseButton(windowHandle, key.getValue()) == 1;
         case SCANCODE -> false;
         default -> throw new MatchException(null, null);
      };
   }
}
