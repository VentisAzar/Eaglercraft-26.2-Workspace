package net.fabricmc.fabric.api.datagen.v1.advancement;

import java.util.function.Consumer;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface FabricAdvancementBuilder {
   default AdvancementHolder save(Consumer<AdvancementHolder> output, Identifier id) {
      throw new UnsupportedOperationException("Implemented via mixin");
   }
}
