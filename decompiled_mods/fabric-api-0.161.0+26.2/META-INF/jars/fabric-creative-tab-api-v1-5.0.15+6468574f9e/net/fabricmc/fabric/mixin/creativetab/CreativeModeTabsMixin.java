package net.fabricmc.fabric.mixin.creativetab;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.fabric.impl.creativetab.FabricCreativeModeTabImpl;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab.Row;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeTabs.class)
public class CreativeModeTabsMixin {
   @Unique
   private static final int TABS_PER_PAGE = 10;

   @Inject(method = "validate", at = @At("HEAD"), cancellable = true)
   private static void deferDuplicateCheck(CallbackInfo ci) {
      ci.cancel();
   }

   @Inject(method = "buildAllTabContents", at = @At("TAIL"))
   private static void paginateTabs(CallbackInfo ci) {
      List<ResourceKey<CreativeModeTab>> vanillaTabs = List.of(
         CreativeModeTabs.BUILDING_BLOCKS,
         CreativeModeTabs.COLORED_BLOCKS,
         CreativeModeTabs.NATURAL_BLOCKS,
         CreativeModeTabs.FUNCTIONAL_BLOCKS,
         CreativeModeTabs.REDSTONE_BLOCKS,
         CreativeModeTabs.HOTBAR,
         CreativeModeTabs.SEARCH,
         CreativeModeTabs.TOOLS_AND_UTILITIES,
         CreativeModeTabs.COMBAT,
         CreativeModeTabs.FOOD_AND_DRINKS,
         CreativeModeTabs.INGREDIENTS,
         CreativeModeTabs.SPAWN_EGGS,
         CreativeModeTabs.OP_BLOCKS,
         CreativeModeTabs.INVENTORY
      );
      int count = 0;

      record CreativeModeTabPosition(Row row, int column, int page) {
      }

      Comparator<Reference<CreativeModeTab>> entryComparator = (e1, e2) -> {
         int displayCompare = Boolean.compare(((CreativeModeTab)e1.value()).shouldDisplay(), ((CreativeModeTab)e2.value()).shouldDisplay());
         return displayCompare != 0 ? -displayCompare : compareNamespaceFirst(e1.key().identifier(), e2.key().identifier());
      };

      for (Reference<CreativeModeTab> reference : BuiltInRegistries.CREATIVE_MODE_TAB.listElements().sorted(entryComparator).toList()) {
         CreativeModeTab creativeModeTab = (CreativeModeTab)reference.value();
         FabricCreativeModeTabImpl vanillaCreativeModeTab = (FabricCreativeModeTabImpl)creativeModeTab;
         if (vanillaTabs.contains(reference.key())) {
            vanillaCreativeModeTab.fabric_setPage(0);
         } else {
            CreativeModeTabAccessor creativeModeTabAccessor = (CreativeModeTabAccessor)creativeModeTab;
            vanillaCreativeModeTab.fabric_setPage(count / 10 + 1);
            int pageIndex = count % 10;
            Row row = pageIndex < 5 ? Row.TOP : Row.BOTTOM;
            creativeModeTabAccessor.setRow(row);
            creativeModeTabAccessor.setColumn(row == Row.TOP ? pageIndex % 10 : (pageIndex - 5) % 10);
            count++;
         }
      }

      HashMap<CreativeModeTabPosition, String> map = new HashMap<>();

      for (ResourceKey<CreativeModeTab> resourceKey : BuiltInRegistries.CREATIVE_MODE_TAB.registryKeySet()) {
         CreativeModeTab creativeModeTab = (CreativeModeTab)BuiltInRegistries.CREATIVE_MODE_TAB.getValueOrThrow(resourceKey);
         FabricCreativeModeTabImpl vanillaCreativeModeTab = (FabricCreativeModeTabImpl)creativeModeTab;
         String displayName = creativeModeTab.getDisplayName().getString();
         CreativeModeTabPosition position = new CreativeModeTabPosition(
            creativeModeTab.row(), creativeModeTab.column(), vanillaCreativeModeTab.fabric_getPage()
         );
         String existingName = map.put(position, displayName);
         if (existingName != null) {
            throw new IllegalArgumentException("Duplicate position: (%s) for creative mode tabs %s vs %s".formatted(position, displayName, existingName));
         }
      }
   }

   @Unique
   private static int compareNamespaceFirst(Identifier a, Identifier b) {
      int c = a.getNamespace().compareTo(b.getNamespace());
      return c != 0 ? c : a.getPath().compareTo(b.getPath());
   }
}
