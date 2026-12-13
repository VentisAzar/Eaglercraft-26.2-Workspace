package dev.isxander.controlify.fabric.mixins;

import java.util.List;
import net.fabricmc.fabric.impl.client.keymapping.KeyMappingRegistryImpl;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMappingRegistryImpl.class)
public interface KeyBindingRegistryImplAccessor {
   @Accessor("MODDED_KEY_BINDINGS")
   static List<KeyMapping> getCustomKeys() {
      throw new AssertionError();
   }
}
