package glitchcore.network;

import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

public interface CustomPacket<T extends CustomPacket<T>> {
   void encode(FriendlyByteBuf var1);

   T decode(FriendlyByteBuf var1);

   void handle(T var1, CustomPacket.Context var2);

   default CustomPacket.Phase getPhase() {
      return CustomPacket.Phase.PLAY;
   }

   interface Context {
      boolean isClientSide();

      default boolean isServerSide() {
         return !this.isClientSide();
      }

      Optional<Player> getPlayer();
   }

   enum Phase {
      PLAY,
      CONFIGURATION;
   }
}
