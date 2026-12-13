package net.fabricmc.fabric.mixin.permission;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.UUID;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.fabricmc.fabric.impl.permission.CommandPermissionContext;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CommandSourceStack.class)
public abstract class CommandSourceStackMixin implements PermissionContextOwner, CommandPermissionContext.Extension {
   @Unique
   private final PermissionContext context = new CommandPermissionContext((CommandSourceStack)this);
   @Unique
   private PermissionContext.Type sourceType = PermissionContext.Type.SYSTEM;
   @Unique
   private UUID sourceUuid = Util.NIL_UUID;

   @Inject(
      method = "<init>(Lnet/minecraft/commands/CommandSource;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec2;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/permissions/PermissionSet;Ljava/lang/String;Lnet/minecraft/network/chat/Component;Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/world/entity/Entity;)V",
      at = @At("TAIL")
   )
   private void storeOriginalSource(
      CommandSource source,
      Vec3 position,
      Vec2 rotation,
      ServerLevel level,
      PermissionSet permissions,
      String textName,
      Component displayName,
      MinecraftServer server,
      Entity entity,
      CallbackInfo ci
   ) {
      this.sourceType = switch (entity) {
         case null -> PermissionContext.Type.SYSTEM;
         case Player var16 -> PermissionContext.Type.PLAYER;
         case Entity var17 -> PermissionContext.Type.ENTITY;
         default -> throw new MatchException(null, null);
      };

      this.sourceUuid = switch (entity) {
         case null -> Util.NIL_UUID;
         case Entity var18 -> entity.getUUID();
         default -> throw new MatchException(null, null);
      };
   }

   @ModifyReturnValue(method = "/^with/ desc=/CommandSourceStack;$/", at = @At("RETURN"))
   private CommandSourceStack copyOriginalOwner(CommandSourceStack result) {
      ((CommandSourceStackMixin)result).sourceUuid = this.sourceUuid;
      ((CommandSourceStackMixin)result).sourceType = this.sourceType;
      return result;
   }

   @Override
   public PermissionContext.Type fabric_getType() {
      return this.sourceType;
   }

   @Override
   public UUID fabric_getUuid() {
      return this.sourceUuid;
   }

   @Override
   public PermissionContext getPermissionContext() {
      return this.context;
   }
}
