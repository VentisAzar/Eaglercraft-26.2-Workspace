package dev.architectury.hooks.level.entity.fabric;

import dev.architectury.event.EventResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class PlayerHooksImpl {
   public static boolean isFake(Player player) {
      EventResult result = FakePlayers.EVENT.invoker().isFakePlayer(player);
      return result.isPresent() ? result.isTrue() : player instanceof ServerPlayer && player.getClass() != ServerPlayer.class;
   }
}
