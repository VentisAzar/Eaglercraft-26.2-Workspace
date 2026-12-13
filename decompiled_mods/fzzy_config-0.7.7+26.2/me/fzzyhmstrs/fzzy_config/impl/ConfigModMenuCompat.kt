package me.fzzyhmstrs.fzzy_config.impl

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import java.util.LinkedHashMap
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.registry.ClientConfigRegistry
import net.minecraft.client.gui.screens.Screen
import org.jetbrains.annotations.ApiStatus.Internal

@Internal
@SourceDebugExtension(["SMAP\nConfigModMenuCompat.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigModMenuCompat.kt\nme/fzzyhmstrs/fzzy_config/impl/ConfigModMenuCompat\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,23:1\n1300#2,2:24\n1315#2,4:26\n*S KotlinDebug\n*F\n+ 1 ConfigModMenuCompat.kt\nme/fzzyhmstrs/fzzy_config/impl/ConfigModMenuCompat\n*L\n21#1:24,2\n21#1:26,4\n*E\n"])
public object ConfigModMenuCompat : ModMenuApi {
   public open fun getProvidedConfigScreenFactories(): MutableMap<String, ConfigScreenFactory<*>> {
      val `$this$associateWith$iv`: java.lang.Iterable = ClientConfigRegistry.INSTANCE.getScreenScopes$fzzy_config()
      val `destination$iv$iv`: java.util.Map = LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(`$this$associateWith$iv`, 10)), 16)
      )

      for (`element$iv$iv` in `$this$associateWith$iv`) {
         `destination$iv$iv`.put(`element$iv$iv`, { var1: Screen ->
            ClientConfigRegistry.INSTANCE.provideScreen$fzzy_config(`$scope`)
         })
      }

      return MapsKt.toMutableMap(`destination$iv$iv`)
   }
}
