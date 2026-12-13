package me.fzzyhmstrs.particle_core

import com.google.gson.Gson
import java.io.File
import net.fabricmc.loader.api.FabricLoader

public object PcDisable {
   private final val gson: Gson = Gson().newBuilder().setPrettyPrinting().setLenient().create()

   public final var disabledOptimizations: me.fzzyhmstrs.particle_core.PcDisable.DisabledOptimizations
      internal set

   private fun getDisabledMixinsConfig(): String {
      try {
         val file: File = File(FabricLoader.getInstance().getConfigDir().toFile(), "particle_core_disabled_optimizations_v2.json")
         var var9: java.lang.String
         if (!file.exists()) {
            val file2: File = File(FabricLoader.getInstance().getConfigDir().toFile(), "particle_core_disabled_optimizations.json")
            if (file2.exists()) {
               val str2: java.lang.String = CollectionsKt.joinToString$default(
                  FilesKt.readLines$default(file2, null, 1, null), "", null, null, 0, null, null, 62, null
               )
               file2.delete()
               val config2: PcDisable.DisabledOptimizations = gson.fromJson(str2, PcDisable.DisabledOptimizations.class) as PcDisable.DisabledOptimizations
               val config: PcDisable.DisabledOptimizations = PcDisable.DisabledOptimizations()
               config.disableOptimizations = config2.disableOptimizations
               var9 = gson.toJson(config)
            } else {
               var9 = gson.toJson(PcDisable.DisabledOptimizations())
            }

            FilesKt.writeText$default(file, var9, null, 2, null)
            var9 = var9
         } else {
            var9 = CollectionsKt.joinToString$default(FilesKt.readLines$default(file, null, 1, null), "", null, null, 0, null, null, 62, null)
         }

         return var9
      } catch (var8: Exception) {
         PcConfig.INSTANCE.logger.error("Unexpected error encountered preparing disabled mixin config for Particle Core", var8)
         return "{\"disableOptimizations\": []}"
      }
   }

   @JvmStatic
   fun {
      var var0: PcDisable.DisabledOptimizations
      try {
         var0 = gson.fromJson(INSTANCE.getDisabledMixinsConfig(), PcDisable.DisabledOptimizations.class) as PcDisable.DisabledOptimizations
      } catch (var2: Exception) {
         PcConfig.INSTANCE.logger.error("Unexpected error encountered retreiving disabled mixins for Particle Core", var2)
         var0 = PcDisable.DisabledOptimizations()
      }

      disabledOptimizations = var0
   }

   public class DisabledOptimizations {
      public final var _Disable_Optimizations_Options: Map<String, String> =
         MapsKt.mapOf(
            arrayOf(
               TuplesKt.to(
                  "ROTATION", "[Impact: Medium] Disables mixins related to vertex rotation caching (ParticleManagerRotationMixin, BillboardParticleMixin)"
               ),
               TuplesKt.to(
                  "CULLING",
                  "[Impact: HIGH] Disables mixins related to particle culling (FrustumAccessor, ParticleAccessor, ParticleRendererFrustumMixin, WorldRendererFrustumMixin, ParticleFrustumBlacklistMixin)"
               ),
               TuplesKt.to(
                  "TYPE",
                  "[Impact: Low to Medium] Disables mixins related to particle disabling and reduction (ParticleManagerTypeMixin, ParticleManagerCreatorMixin, FireworksSparkParticleMixin)"
               ),
               TuplesKt.to("DECREASE", "[Impact: Low] Disables mixins related particle settings reduction (ALL, DECREASED, MINIMAL) (ClientWorldDecreaseMixin)"),
               TuplesKt.to(
                  "LIGHTMAP",
                  "[Impact: Medium] Disables mixins related to light map caching (ParticleManagerCachedLightMixin, ParticleBrightnessCacheMixin, ParticleCachePosMixin, ParticleRendererCachedPosMixin, ParticleRendererBrightnessTickMixin)"
               ),
               TuplesKt.to("POTION", "[Impact: Low] Disables mixins related to potion particle disabling (LivingEntityMixin)"),
               TuplesKt.to(
                  "MOVE",
                  "[Impact: Medium] Disables mixins related to particle movement optimization (ParticleMoveAdjustMixin, ParticleCachePosMixin, ParticleRendererCachedPosMixin)"
               ),
               TuplesKt.to(
                  "VERTEX",
                  "[Impact: HIGH] Disables mixins related to particle vertex drawing optimizations (BillboardParticleVertexMixin, BufferBuilderVertexMixin)"
               ),
               TuplesKt.to("COUNT", "[Impact: Variable] Disables mixins related to max particle count setting (ParticleRendererCountMixin)"),
               TuplesKt.to("ASYNC", "[Impact: Medium] Disables asynchronous ticking of particles (ParticleManagerAsyncMixin, ParticleRendererAccessor)"),
               TuplesKt.to(
                  "RENDER_DISTANCE",
                  "[Impact: Variable] Disables mixins that control max particle render distance (ParticleManagerRenderDistanceMixin, ParticleAccessor, ParticleRendererRenderDistanceMixin)"
               )
            )
         )
            internal set

      public final var disableOptimizations: List<String> = CollectionsKt.listOf("NONE")
         internal set

      public fun shouldDisableMixin(className: String): Boolean {
         if (this.disableOptimizations.contains("CULLING")) {
            if (StringsKt.endsWith$default(className, "FrustumAccessor", false, 2, null)
               || StringsKt.endsWith$default(className, "ParticleGroupFrustumMixin", false, 2, null)) {
               System.out.println((Object)("Disabling [$className] due to 'CULLING' key in particle core config!"))
               return true
            }

            if (this.disableOptimizations.contains("RENDER_DISTANCE") && StringsKt.endsWith$default(className, "ParticleAccessor", false, 2, null)) {
               System.out.println((Object)("Disabling [$className] due to 'CULLING' and 'RENDER_DISTANCE' key in particle core config!"))
               return true
            }
         }

         if (this.disableOptimizations.contains("TYPE")
            && (
               StringsKt.endsWith$default(className, "ParticleEngineTypeMixin", false, 2, null)
                  || StringsKt.endsWith$default(className, "ParticleEngineCreatorMixin", false, 2, null)
                  || StringsKt.endsWith$default(className, "FireworksSparkParticleMixin", false, 2, null)
            )) {
            System.out.println((Object)("Disabling [$className] due to 'TYPE' key in particle core config!"))
            return true
         } else if (this.disableOptimizations.contains("DECREASE") && StringsKt.endsWith$default(className, "ClientLevelDecreaseMixin", false, 2, null)) {
            System.out.println((Object)("Disabling [$className] due to 'DECREASE' key in particle core config!"))
            return true
         } else if (this.disableOptimizations.contains("LIGHTMAP")
            && (
               StringsKt.endsWith$default(className, "ParticleEngineCachedLightMixin", false, 2, null)
                  || StringsKt.endsWith$default(className, "ParticleBrightnessCacheMixin", false, 2, null)
            )) {
            System.out.println((Object)("Disabling [$className] due to 'LIGHTMAP' key in particle core config!"))
            return true
         } else if (this.disableOptimizations.contains("POTION") && StringsKt.endsWith$default(className, "LivingEntityMixin", false, 2, null)) {
            System.out.println((Object)("Disabling [$className] due to 'POTION' key in particle core config!"))
            return true
         } else {
            if (this.disableOptimizations.contains("MOVE")) {
               if (StringsKt.endsWith$default(className, "ParticleMoveAdjustMixin", false, 2, null)) {
                  System.out.println((Object)("Disabling [$className] due to 'MOVE' key in particle core config!"))
                  return true
               }

               if (this.disableOptimizations.contains("LIGHTMAP")
                  && (
                     StringsKt.endsWith$default(className, "ParticleCachePosMixin", false, 2, null)
                        || StringsKt.endsWith$default(className, "ParticleGroupCachedPosMixin", false, 2, null)
                  )) {
                  System.out.println((Object)("Disabling [$className] due to 'MOVE' and 'LIGHTMAP' key in particle core config!"))
                  return true
               }
            }

            if (this.disableOptimizations.contains("COUNT") && StringsKt.endsWith$default(className, "ParticleGroupCountMixin", false, 2, null)) {
               System.out.println((Object)("Disabling [$className] due to 'COUNT' key in particle core config!"))
               return true
            } else if (this.disableOptimizations.contains("ASYNC")
               && (
                  StringsKt.endsWith$default(className, "ParticleEngineAsyncMixin", false, 2, null)
                     || StringsKt.endsWith$default(className, "ParticleGroupAccessor", false, 2, null)
               )) {
               System.out.println((Object)("Disabling [$className] due to 'ASYNC' key in particle core config!"))
               return true
            } else if (!this.disableOptimizations.contains("RENDER_DISTANCE")
               || !StringsKt.endsWith$default(className, "ParticleGroupRenderDistanceMixin", false, 2, null)
                  && !StringsKt.endsWith$default(className, "ParticleEngineRenderDistanceMixin", false, 2, null)) {
               return false
            } else {
               System.out.println((Object)("Disabling [$className] due to 'RENDER_DISTANCE' key in particle core config!"))
               return true
            }
         }
      }
   }
}
