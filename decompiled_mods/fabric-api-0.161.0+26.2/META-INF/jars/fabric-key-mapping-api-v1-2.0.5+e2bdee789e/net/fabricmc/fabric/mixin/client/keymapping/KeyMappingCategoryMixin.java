package net.fabricmc.fabric.mixin.client.keymapping;

import java.util.List;
import net.fabricmc.fabric.impl.client.keymapping.CategoryComparator;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Category.class)
abstract class KeyMappingCategoryMixin {
   @Shadow
   @Final
   private static List<Category> SORT_ORDER;

   @Inject(method = "register(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/KeyMapping$Category;", at = @At("RETURN"))
   private static void onReturnRegister(Identifier id, CallbackInfoReturnable<Category> cir) {
      SORT_ORDER.sort(CategoryComparator.INSTANCE);
   }
}
