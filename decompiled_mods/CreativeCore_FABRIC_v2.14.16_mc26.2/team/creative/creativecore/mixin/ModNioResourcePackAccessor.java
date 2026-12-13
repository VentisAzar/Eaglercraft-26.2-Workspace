package team.creative.creativecore.mixin;

import java.nio.file.Path;
import net.fabricmc.fabric.impl.resource.pack.ModNioPackResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ModNioPackResources.class)
public interface ModNioResourcePackAccessor {
   @Invoker
   static String callGetFilename(PackType type, Identifier id) {
      throw new UnsupportedOperationException();
   }

   @Invoker
   Path callGetPath(String var1);
}
