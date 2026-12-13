package bl4ckscor3.mod.sit;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class SitEntity extends Entity {
   public SitEntity(EntityType<SitEntity> type, Level level) {
      super(type, level);
   }

   public SitEntity(Level level, BlockPos pos) {
      super(Sit.SIT_ENTITY_TYPE.get(), level);
      this.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
      this.noPhysics = true;
   }

   public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
      if (passenger instanceof Player player) {
         Vec3 resetPosition = SitUtil.getPreviousPlayerPosition(player, this);
         if (resetPosition != null) {
            BlockPos belowResetPos = BlockPos.containing(resetPosition.x, resetPosition.y - 1.0, resetPosition.z);
            this.discard();
            if (!player.level().getBlockState(belowResetPos).isFaceSturdy(this.level(), belowResetPos, Direction.UP, SupportType.FULL)) {
               return new Vec3(resetPosition.x, resetPosition.y + 1.0, resetPosition.z);
            }

            return resetPosition;
         }
      }

      this.discard();
      return super.getDismountLocationForPassenger(passenger);
   }

   public void remove(RemovalReason reason) {
      super.remove(reason);
      SitUtil.removeSitEntity(this.level(), this.blockPosition());
   }

   protected void defineSynchedData(Builder builder) {
   }

   protected void readAdditionalSaveData(ValueInput tag) {
   }

   protected void addAdditionalSaveData(ValueOutput tag) {
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
      return new ClientboundAddEntityPacket(this, serverEntity);
   }

   public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
      return false;
   }

   public boolean shouldRender(double x, double y, double z) {
      return false;
   }
}
