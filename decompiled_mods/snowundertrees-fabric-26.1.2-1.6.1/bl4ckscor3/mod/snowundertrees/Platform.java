package bl4ckscor3.mod.snowundertrees;

import bl4ckscor3.mod.snowundertrees.manager.SnowManager;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface Platform {
   <R, T extends R> void register(ResourceKey<? extends Registry<R>> var1, Supplier<T> var2, String var3);

   boolean isModLoaded(String var1);

   SnowManager getSnowRealMagicManager();
}
