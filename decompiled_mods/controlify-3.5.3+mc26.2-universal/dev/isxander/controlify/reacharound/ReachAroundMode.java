package dev.isxander.controlify.reacharound;

import com.mojang.serialization.Codec;
import dev.isxander.controlify.Controlify;
import dev.isxander.yacl3.api.NameableEnum;
import java.util.function.BiFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

public enum ReachAroundMode implements NameableEnum, StringRepresentable {
   OFF((minecraft, controlify) -> false),
   SINGLEPLAYER_ONLY((minecraft, controlify) -> minecraft.hasSingleplayerServer()),
   SINGLEPLAYER_AND_LAN((minecraft, controlify) -> minecraft.isLocalServer()),
   EVERYWHERE((minecraft, controlify) -> true);

   public static final Codec<ReachAroundMode> CODEC = StringRepresentable.fromEnum(ReachAroundMode::values);
   private final BiFunction<Minecraft, Controlify, Boolean> canReachAround;
   private final Component displayName;

   ReachAroundMode(BiFunction<Minecraft, Controlify, Boolean> canReachAround) {
      this.canReachAround = canReachAround;
      this.displayName = Component.translatable("controlify.reach_around." + this.name().toLowerCase());
   }

   public boolean canReachAround() {
      return this.canReachAround.apply(Minecraft.getInstance(), Controlify.instance());
   }

   public Component getDisplayName() {
      return this.displayName;
   }

   public @NonNull String getSerializedName() {
      return this.name().toLowerCase();
   }
}
