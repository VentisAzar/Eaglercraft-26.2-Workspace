package dev.isxander.controlify.reacharound;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.server.ServerPolicies;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class ReachAroundHandler {
   public static HitResult getReachAroundHitResult(Entity entity, HitResult hitResult) {
      if (hitResult.getType() != Type.MISS) {
         return hitResult;
      }

      if (!canReachAround(entity)) {
         return hitResult;
      }

      BlockPos supportingBlockPos = entity.getOnPos();
      return (HitResult)(entity.level().getBlockState(supportingBlockPos).isAir()
         ? hitResult
         : new BlockHitResult(Vec3.atCenterOf(supportingBlockPos), entity.getDirection(), supportingBlockPos, false));
   }

   private static boolean canReachAround(Entity cameraEntity) {
      boolean serverAllowed = switch (ServerPolicies.REACH_AROUND.getPolicy()) {
         case DISALLOWED -> false;
         case UNSET -> Controlify.instance().config().getSettings().globalSettings().reachAround.canReachAround();
         case ALLOWED -> Controlify.instance().config().getSettings().globalSettings().reachAround != ReachAroundMode.OFF;
      };
      return serverAllowed && cameraEntity.getVehicle() == null && cameraEntity.getXRot() >= 45.0F && cameraEntity.onGround();
   }
}
