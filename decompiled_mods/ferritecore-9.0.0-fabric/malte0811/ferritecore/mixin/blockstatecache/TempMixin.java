package malte0811.ferritecore.mixin.blockstatecache;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.util.BitStorage;
import net.minecraft.util.SimpleBitStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SimpleBitStorage.class)
public class TempMixin {
   @Shadow
   @Final
   @Mutable
   private long[] data;
   @Shadow
   @Final
   private int bits;
   @Shadow
   @Final
   private int size;
   @Unique
   private AtomicInteger numSharing = new AtomicInteger(1);

   @Inject(method = {"set", "getAndSet"}, at = @At("HEAD"))
   private void copyDataIfNecessary(CallbackInfo info) {
      if (this.numSharing.get() > 1) {
         this.data = (long[])this.data.clone();
         this.numSharing.decrementAndGet();
         this.numSharing = new AtomicInteger(1);
      }
   }

   @Overwrite
   public BitStorage copy() {
      this.numSharing.incrementAndGet();
      SimpleBitStorage result = new SimpleBitStorage(this.bits, this.size, this.data);
      ((TempMixin)result).numSharing = this.numSharing;
      return result;
   }
}
