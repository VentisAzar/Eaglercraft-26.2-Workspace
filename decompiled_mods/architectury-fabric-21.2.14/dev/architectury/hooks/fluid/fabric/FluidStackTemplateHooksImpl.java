package dev.architectury.hooks.fluid.fabric;

import com.mojang.logging.LogUtils;
import dev.architectury.fluid.FluidStackTemplate;
import java.util.Optional;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

public class FluidStackTemplateHooksImpl {
   private static final Logger LOGGER = LogUtils.getLogger();

   public static Component getName(FluidStackTemplate stack) {
      return FluidVariantAttributes.getName(FluidStackTemplateHooksFabric.toFabric(stack));
   }

   public static String getTranslationKey(FluidStackTemplate stack) {
      return stack.getTranslationKey();
   }

   public static FluidStackTemplate read(RegistryFriendlyByteBuf buf) {
      return (FluidStackTemplate)FluidStackTemplate.STREAM_CODEC.decode(buf);
   }

   public static void write(FluidStackTemplate stack, RegistryFriendlyByteBuf buf) {
      FluidStackTemplate.STREAM_CODEC.encode(buf, stack);
   }

   public static Optional<FluidStackTemplate> read(Provider provider, Tag tag) {
      return FluidStackTemplate.CODEC
         .parse(provider.createSerializationContext(NbtOps.INSTANCE), tag)
         .resultOrPartial(string -> LOGGER.error("Tried to load invalid fluid stack: '{}'", string));
   }

   public static Tag write(Provider provider, FluidStackTemplate stack, Tag tag) {
      return (Tag)FluidStackTemplate.CODEC.encode(stack, provider.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow(IllegalStateException::new);
   }
}
