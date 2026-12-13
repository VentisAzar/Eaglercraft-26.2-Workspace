package dev.isxander.controlify.mixins.feature.screenop.impl.outofgame;

import dev.isxander.controlify.screenop.ComponentProcessor;
import dev.isxander.controlify.screenop.ComponentProcessorProvider;
import dev.isxander.controlify.screenop.compat.vanilla.ServerSelectionListEntryComponentProcessor;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.Entry;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.LANHeader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entry.class)
public class ServerSelectionListEntryMixin implements ComponentProcessorProvider {
   @Unique
   private final ServerSelectionListEntryComponentProcessor controlify$componentProcessor = new ServerSelectionListEntryComponentProcessor();

   @Override
   public ComponentProcessor componentProcessor() {
      return (Entry)this instanceof LANHeader ? ComponentProcessor.EMPTY : this.controlify$componentProcessor;
   }
}
