package team.creative.ambientsounds.mod;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import team.creative.creativecore.reflection.ReflectionHelper;

public class SereneSeasonsCompat {
   private static final Method getBiomeTemperature;

   public static float getTemperature(Player player) {
      Level level = player.level();
      Holder<Biome> biome = level.getBiome(player.blockPosition());
      if (getBiomeTemperature != null) {
         try {
            return (Float)getBiomeTemperature.invoke(null, level, biome, player.blockPosition(), level.getSeaLevel());
         } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
            throw new RuntimeException(e);
         }
      } else {
         return ((Biome)biome.value()).getBaseTemperature();
      }
   }

   static {
      Method temp = null;

      try {
         Class clazz = Class.forName("sereneseasons.season.SeasonHooks");
         temp = ReflectionHelper.findMethod(clazz, "getBiomeTemperature", new Class[]{Level.class, Holder.class, BlockPos.class, int.class});
      } catch (Exception var2) {
      }

      getBiomeTemperature = temp;
   }
}
