package dev.architectury.hooks.fluid;

import dev.architectury.fluid.FluidStackTemplate;
import dev.architectury.hooks.fluid.fabric.FluidStackTemplateHooksImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.Optional;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;

public class FluidStackTemplateHooks {
   private FluidStackTemplateHooks() {
   }

   @ExpectPlatform
   @Transformed
   public static Component getName(FluidStackTemplate stack) {
      return FluidStackTemplateHooksImpl.getName(stack);
   }

   @ExpectPlatform
   @Transformed
   public static String getTranslationKey(FluidStackTemplate stack) {
      return FluidStackTemplateHooksImpl.getTranslationKey(stack);
   }

   @ExpectPlatform
   @Transformed
   public static FluidStackTemplate read(RegistryFriendlyByteBuf buf) {
      return FluidStackTemplateHooksImpl.read(buf);
   }

   @ExpectPlatform
   @Transformed
   public static void write(FluidStackTemplate stack, RegistryFriendlyByteBuf buf) {
      FluidStackTemplateHooksImpl.write(stack, buf);
   }

   @ExpectPlatform
   @Transformed
   public static Optional<FluidStackTemplate> read(Provider provider, Tag tag) {
      return FluidStackTemplateHooksImpl.read(provider, tag);
   }

   @ExpectPlatform
   @Transformed
   public static Tag write(Provider provider, FluidStackTemplate stack, Tag tag) {
      return FluidStackTemplateHooksImpl.write(provider, stack, tag);
   }
}
