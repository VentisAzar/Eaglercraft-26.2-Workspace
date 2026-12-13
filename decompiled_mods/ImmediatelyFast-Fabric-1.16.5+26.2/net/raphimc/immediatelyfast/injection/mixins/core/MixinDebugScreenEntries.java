package net.raphimc.immediatelyfast.injection.mixins.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.resources.Identifier;
import net.raphimc.immediatelyfast.feature.core.ImmediatelyFastDebugScreenEntry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugScreenEntries.class)
public abstract class MixinDebugScreenEntries {
   @Shadow
   @Final
   @Mutable
   public static Map<DebugScreenProfile, Map<Identifier, DebugScreenEntryStatus>> PROFILES;

   @Shadow
   private static Identifier register(Identifier identifier, DebugScreenEntry entry) {
      return null;
   }

   @Inject(method = "<clinit>", at = @At("RETURN"))
   private static void addImmediatelyFastEntry(CallbackInfo ci) {
      Identifier entryId = register(ImmediatelyFastDebugScreenEntry.ENTRY_ID, new ImmediatelyFastDebugScreenEntry());
      Map<DebugScreenProfile, Map<Identifier, DebugScreenEntryStatus>> profiles = new HashMap<>();

      for (Entry<DebugScreenProfile, Map<Identifier, DebugScreenEntryStatus>> entry : PROFILES.entrySet()) {
         Map<Identifier, DebugScreenEntryStatus> entries = new HashMap<>(entry.getValue());
         entries.put(entryId, DebugScreenEntryStatus.IN_OVERLAY);
         profiles.put(entry.getKey(), entries);
      }

      PROFILES = profiles;
   }
}
