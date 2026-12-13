package me.fzzyhmstrs.particle_core

import java.util.function.Predicate
import kotlin.enums.EnumEntries
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.api.RegisterType
import me.fzzyhmstrs.fzzy_config.util.EnumTranslatable
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.particle.Particle
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.world.phys.Vec3
import org.slf4j.Logger
import org.slf4j.LoggerFactory

@Environment(EnvType.CLIENT)
public object PcConfig : ClientModInitializer {
   public final val logger: Logger
   internal final var renderDistance: Double
   internal final var previousChoices: List<me.fzzyhmstrs.particle_core.PcConfig.PotionDisableType> = CollectionsKt.emptyList()
   internal final var choiceFlags: Int

   public final var impl: PcConfigImpl = ConfigApi.registerAndLoadConfig({ 
      PcConfigImpl()
   }, RegisterType.CLIENT) as PcConfigImpl
      internal set

   public fun shouldRenderParticle(x: Double, y: Double, z: Double, pos: Vec3): Boolean {
      return pos.distanceToSqr(x, y, z) <= renderDistance
   }

   public fun shouldDisablePotionParticle(type: me.fzzyhmstrs.particle_core.PcConfig.PotionDisableType): Boolean {
      return (choiceFlags and type.flags) == type.flags
   }

   public open fun onInitializeClient() {
   }

   @JvmStatic
   fun {
      val var10000: Logger = LoggerFactory.getLogger("particle_core")
      logger = var10000
   }

   public class Comment {
      public final var PotionParticles_Allowed_Values: Map<String, String> =
         MapsKt.mapOf(
            arrayOf(
               TuplesKt.to("NONE", "(no particles removed)"),
               TuplesKt.to("SELF", "(only your own particles removed)"),
               TuplesKt.to("PLAYER", "(all player particles removed)"),
               TuplesKt.to("ALL", "(all mobs potion particles removed)")
            )
         )
            internal set

      public final var ParticlesAllChance: String =
         "[Value between 0.0 and 1.0] Turns down particles when in ALL mode. Ex. 0.1 will make 10% of particles DECREASED. Basically a dial between ALL and DECREASED."
            internal set

      public final var ParticlesDecreasedChance: String =
         "[Value between 0.0 and 1.0] Turns down particles when in DECREASED mode. Ex. 0.1 will make 10% of particles MINIMAL. Basically a dial between DECREASED and MINIMAL."
            internal set

      public final var ParticlesByType: String =
         "Map of Particle Type to spawn chance. Ex. {\"minecraft:smoke\": 0.3, \"minecraft:capfire_cozy_smoke\": 0.3} (without the backslashes) will cause Smoke and Campfire particles to spawn at 30% of their normal rate. separate entries with a comma."
            internal set

      public final var DisableParticles: String = "[true or false] Completely turns off all particles on the client."
         internal set

      public final var Disable_Optimizations_Options: Map<String, String> =
         MapsKt.mapOf(
            arrayOf(
               TuplesKt.to(
                  "ROTATION", "[Impact: Medium] Disables mixins related to vertex rotation caching (ParticleManagerRotationMixin, BillboardParticleMixin)"
               ),
               TuplesKt.to(
                  "CULLING",
                  "[Impact: High] Disables mixins related to particle culling (FrustumAccessor, ParticleAccessor, ParticleManagerFrustumMixin, WorldRendererFrustumMixin)"
               ),
               TuplesKt.to("TYPE", "[Impact: Low to Medium] Disables mixins related to particle disabling and reduction (WorldRendererTypeMixin)"),
               TuplesKt.to(
                  "DECREASE", "[Impact: Low] Disables mixins related particle settings reduction (ALL, DECREASED, MINIMAL) (WorldRendererDecreaseMixin)"
               ),
               TuplesKt.to("LIGHTMAP", "[Impact: Medium] Disables mixins related to light map caching (ParticleManagerCachedLightMixin, ParticleMixin)"),
               TuplesKt.to("POTION", "[Impact: Low] Disables mixins related to potion particle disabling (LivingEntityMixin)")
            )
         )
            internal set
   }

   public enum class CullingBehavior : EnumTranslatable {
      NO_CULLING,
      AGGRESSIVE,
      BOUNDING_BOX;

      public abstract fun pass(): Boolean {
      }

      public abstract fun shouldKeep(frustum: Frustum, particle: Particle): Boolean {
      }

      public open fun prefix(): String {
         return "particle_core.particle_core_config"
      }

      @JvmStatic
      fun getEntries(): EnumEntries<PcConfig.CullingBehavior> {
         $ENTRIES
      }

      // $VF: local visibility outside of methodSupplier
internal class AGGRESSIVE : PcConfig.CullingBehavior {
         fun AGGRESSIVE(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun pass(): Boolean {
            return true
         }

         public override fun shouldKeep(frustum: Frustum, particle: Particle): Boolean {
            return true
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class BOUNDING_BOX : PcConfig.CullingBehavior {
         fun BOUNDING_BOX(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun pass(): Boolean {
            return false
         }

         public override fun shouldKeep(frustum: Frustum, particle: Particle): Boolean {
            return frustum.isVisible(particle.getBoundingBox())
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class NO_CULLING : PcConfig.CullingBehavior {
         fun NO_CULLING(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun pass(): Boolean {
            return false
         }

         public override fun shouldKeep(frustum: Frustum, particle: Particle): Boolean {
            return false
         }
      }
   }

   public enum class DeprecatedType(vararg mapTo: me.fzzyhmstrs.particle_core.PcConfig.PotionDisableType) : EnumTranslatable {
      NONE(PcConfig.PotionDisableType.NONE),
      OTHER_PLAYER(PcConfig.PotionDisableType.OTHER_PLAYER),
      SELF(PcConfig.PotionDisableType.SELF),
      PLAYER(PcConfig.PotionDisableType.OTHER_PLAYER, PcConfig.PotionDisableType.SELF),
      MOBS(PcConfig.PotionDisableType.MOBS),
      ALL(PcConfig.PotionDisableType.ALL);

      public final val mapTo: Array<out me.fzzyhmstrs.particle_core.PcConfig.PotionDisableType>

      init {
         this.mapTo = mapTo
      }

      public open fun prefix(): String {
         return "particle_core.particle_core_config"
      }

      @JvmStatic
      fun getEntries(): EnumEntries<PcConfig.DeprecatedType> {
         $ENTRIES
      }
   }

   public enum class PotionDisableType(flags: Int, choicePredicate: Predicate<me.fzzyhmstrs.particle_core.PcConfig.PotionDisableType>) : EnumTranslatable {
      NONE(1, { it: PcConfig.PotionDisableType ->
         it === NONE
      }),
      OTHER_PLAYER(2, { it: PcConfig.PotionDisableType ->
         it != NONE && it != ALL
      }),
      SELF(4, { it: PcConfig.PotionDisableType ->
         it != NONE && it != ALL
      }),
      MOBS(8, { it: PcConfig.PotionDisableType ->
         it != NONE && it != ALL
      }),
      ALL(16, { it: PcConfig.PotionDisableType ->
         it === ALL
      });

      public final val flags: Int
      public final val choicePredicate: Predicate<me.fzzyhmstrs.particle_core.PcConfig.PotionDisableType>

      init {
         this.flags = flags
         this.choicePredicate = choicePredicate
      }

      public open fun prefix(): String {
         return "particle_core.particle_core_config"
      }

      @JvmStatic
      fun getEntries(): EnumEntries<PcConfig.PotionDisableType> {
         $ENTRIES
      }
   }
}
