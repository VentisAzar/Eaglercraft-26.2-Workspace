package me.fzzyhmstrs.fzzy_config.impl

import java.util.LinkedHashMap
import java.util.function.BiFunction
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.registry.ClientConfigRegistry
import net.fabricmc.loader.api.ModContainer
import net.minecraft.client.gui.screens.Screen
import org.jetbrains.annotations.ApiStatus.Internal

@Internal
@SourceDebugExtension(["SMAP\nConfigCatalogueCompat.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigCatalogueCompat.kt\nme/fzzyhmstrs/fzzy_config/impl/ConfigCatalogueCompat\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,25:1\n1300#2,2:26\n1315#2,4:28\n*S KotlinDebug\n*F\n+ 1 ConfigCatalogueCompat.kt\nme/fzzyhmstrs/fzzy_config/impl/ConfigCatalogueCompat\n*L\n23#1:26,2\n23#1:28,4\n*E\n"])
public object ConfigCatalogueCompat {
   @JvmStatic
   public fun createConfigFactoryProvider(): Map<String, BiFunction<Screen, ModContainer, Screen?>> {
      val `$this$associateWith$iv`: java.lang.Iterable = ClientConfigRegistry.INSTANCE.getScreenScopes$fzzy_config()
      val `destination$iv$iv`: java.util.Map = LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(`$this$associateWith$iv`, 10)), 16)
      )

      for (`element$iv$iv` in `$this$associateWith$iv`) {
         `destination$iv$iv`.put(`element$iv$iv`, { var1: Screen, var2: ModContainer ->
            ClientConfigRegistry.INSTANCE.provideScreen$fzzy_config(`$scope`)
         })
      }

      return `destination$iv$iv`
   }
}
