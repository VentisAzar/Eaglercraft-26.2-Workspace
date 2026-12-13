package bl4ckscor3.mod.sit;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;

public class SitUtil {
   private static final Map<Identifier, Map<BlockPos, Pair<SitEntity, Vec3>>> OCCUPIED = new HashMap<>();

   private SitUtil() {
   }

   public static boolean addSitEntity(Level level, BlockPos blockPos, SitEntity entity, Vec3 playerPos) {
      if (!level.isClientSide()) {
         Identifier id = getDimensionTypeId(level);
         if (!OCCUPIED.containsKey(id)) {
            OCCUPIED.put(id, new HashMap<>());
         }

         OCCUPIED.get(id).put(blockPos, Pair.of(entity, playerPos));
         return true;
      } else {
         return false;
      }
   }

   public static boolean removeSitEntity(Level level, BlockPos pos) {
      if (!level.isClientSide()) {
         Identifier id = getDimensionTypeId(level);
         if (OCCUPIED.containsKey(id)) {
            OCCUPIED.get(id).remove(pos);
            return true;
         }
      }

      return false;
   }

   public static SitEntity getSitEntity(Level level, BlockPos pos) {
      if (!level.isClientSide()) {
         Identifier id = getDimensionTypeId(level);
         if (OCCUPIED.containsKey(id) && OCCUPIED.get(id).containsKey(pos)) {
            return (SitEntity)OCCUPIED.get(id).get(pos).getLeft();
         }
      }

      return null;
   }

   public static Vec3 getPreviousPlayerPosition(Player player, SitEntity sitEntity) {
      if (!player.level().isClientSide()) {
         Identifier id = getDimensionTypeId(player.level());
         if (OCCUPIED.containsKey(id)) {
            for (Pair<SitEntity, Vec3> pair : OCCUPIED.get(id).values()) {
               if (pair.getLeft() == sitEntity) {
                  return (Vec3)pair.getRight();
               }
            }
         }
      }

      return null;
   }

   public static boolean isOccupied(Level level, BlockPos pos) {
      Identifier id = getDimensionTypeId(level);
      return OCCUPIED.containsKey(id) && OCCUPIED.get(id).containsKey(pos);
   }

   public static boolean isPlayerSitting(Player player) {
      for (Identifier i : OCCUPIED.keySet()) {
         for (Pair<SitEntity, Vec3> pair : OCCUPIED.get(i).values()) {
            if (((SitEntity)pair.getLeft()).hasPassenger(player)) {
               return true;
            }
         }
      }

      return false;
   }

   private static Identifier getDimensionTypeId(Level level) {
      return level.dimension().identifier();
   }
}
