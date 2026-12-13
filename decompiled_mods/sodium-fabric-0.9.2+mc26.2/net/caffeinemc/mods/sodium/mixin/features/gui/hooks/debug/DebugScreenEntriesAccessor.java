package net.caffeinemc.mods.sodium.mixin.features.gui.hooks.debug;

import java.util.Map;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DebugScreenEntries.class)
public interface DebugScreenEntriesAccessor {
   @Accessor("ENTRIES_BY_ID")
   static Map<Identifier, DebugScreenEntry> sodium$getEntries() {
      throw new AssertionError();
   }
}
