package team.creative.ambientsounds.environment;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.creative.ambientsounds.dimension.AmbientDimension;

public class EntityEnvironment {
   private List<Entity> entities = new ArrayList<>();
   private Vec3 position;

   public void analyzeFast(AmbientDimension dimension, Player player, Level level, float deltaTime) {
      this.position = player.getEyePosition(deltaTime);
      this.entities.clear();

      for (Entity entity : ((ClientLevel)level).entitiesForRendering()) {
         this.entities.add(entity);
      }
   }

   public double squaredDistance(Entity entity) {
      return entity.distanceToSqr(this.position);
   }

   public double x() {
      return this.position.x;
   }

   public double y() {
      return this.position.y;
   }

   public double z() {
      return this.position.z;
   }

   public Iterable<Entity> all() {
      return this.entities;
   }
}
