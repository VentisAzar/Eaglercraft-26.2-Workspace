package squeek.appleskin.helpers;

import net.minecraft.world.entity.player.Player;

public class ExhaustionHelper {
   public static float getExhaustion(Player player) {
      return ((ExhaustionHelper.ExhaustionManipulator)player.getFoodData()).getExhaustion();
   }

   public static void setExhaustion(Player player, float exhaustion) {
      ((ExhaustionHelper.ExhaustionManipulator)player.getFoodData()).setExhaustion(exhaustion);
   }

   public interface ExhaustionManipulator {
      float getExhaustion();

      void setExhaustion(float var1);
   }
}
