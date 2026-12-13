package dev.architectury.mixin.fabric.client;

import dev.architectury.event.events.client.ClientCommandRegistrationEvent;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FabricClientCommandSource.class)
public interface MixinFabricClientCommandSource extends ClientCommandRegistrationEvent.ClientCommandSourceStack {
   @Override
   default void arch$sendSuccess(Supplier<Component> message, boolean broadcastToAdmins) {
      ((FabricClientCommandSource)this).sendFeedback(message.get());
   }

   @Override
   default void arch$sendFailure(Component message) {
      ((FabricClientCommandSource)this).sendError(message);
   }

   @Override
   default LocalPlayer arch$getPlayer() {
      return ((FabricClientCommandSource)this).getPlayer();
   }

   @Override
   default Vec3 arch$getPosition() {
      return ((FabricClientCommandSource)this).getPosition();
   }

   @Override
   default Vec2 arch$getRotation() {
      return ((FabricClientCommandSource)this).getRotation();
   }

   @Override
   default ClientLevel arch$getLevel() {
      return ((FabricClientCommandSource)this).getLevel();
   }
}
