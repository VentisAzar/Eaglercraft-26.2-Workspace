package glitchcore.util;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class GuiUtils {
   public static boolean shouldDrawSurvivalElements() {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft.gameMode.canHurtPlayer() && minecraft.getCameraEntity() instanceof Player;
   }
}
