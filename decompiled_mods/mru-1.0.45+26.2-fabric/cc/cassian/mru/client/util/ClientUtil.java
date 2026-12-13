package cc.cassian.mru.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.clock.WorldClocks;

public class ClientUtil {
   public static Category registerKeyMappingCategory(Identifier location) {
      return Category.register(location);
   }

   public static float getOverworldTime() {
      ClientLevel level = Minecraft.getInstance().level;
      return (float)level.clockManager().getTotalTicks(level.registryAccess().getOrThrow(WorldClocks.OVERWORLD));
   }
}
