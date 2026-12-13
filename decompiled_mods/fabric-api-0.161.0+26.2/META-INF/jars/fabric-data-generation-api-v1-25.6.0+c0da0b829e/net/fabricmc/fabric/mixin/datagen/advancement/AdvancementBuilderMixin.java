package net.fabricmc.fabric.mixin.datagen.advancement;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.datagen.v1.advancement.FabricAdvancementBuilder;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Builder.class)
abstract class AdvancementBuilderMixin implements FabricAdvancementBuilder {
   @Shadow
   public abstract AdvancementHolder build(Identifier var1);

   @Override
   public AdvancementHolder save(Consumer<AdvancementHolder> output, Identifier id) {
      AdvancementHolder advancement = this.build(id);
      output.accept(advancement);
      return advancement;
   }
}
