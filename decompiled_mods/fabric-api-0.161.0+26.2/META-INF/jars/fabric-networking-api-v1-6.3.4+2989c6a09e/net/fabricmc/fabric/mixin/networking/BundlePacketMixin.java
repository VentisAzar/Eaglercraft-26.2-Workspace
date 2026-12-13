package net.fabricmc.fabric.mixin.networking;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.protocol.BundlePacket;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BundlePacket.class)
public class BundlePacketMixin {
   @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, name = "packets")
   private static Iterable<? extends Packet<?>> flattenBundlePackets(Iterable<? extends Packet<?>> value) {
      ArrayList<Packet<?>> packets = new ArrayList<>();
      iterateBundle(value, packets);
      return packets;
   }

   @Unique
   private static void iterateBundle(Iterable<? extends Packet<?>> value, List<Packet<?>> result) {
      for (Packet<?> packet : value) {
         if (packet instanceof BundlePacket<?> bundlePacket) {
            iterateBundle(bundlePacket.subPackets(), result);
         } else {
            result.add(packet);
         }
      }
   }
}
