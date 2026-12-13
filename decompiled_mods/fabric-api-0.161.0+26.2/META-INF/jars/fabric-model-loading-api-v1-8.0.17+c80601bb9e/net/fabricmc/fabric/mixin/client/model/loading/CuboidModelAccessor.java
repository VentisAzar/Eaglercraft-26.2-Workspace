package net.fabricmc.fabric.mixin.client.model.loading;

import com.google.gson.Gson;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CuboidModel.class)
public interface CuboidModelAccessor {
   @Accessor("GSON")
   static Gson fabric_getGson() {
      throw new AssertionError();
   }
}
