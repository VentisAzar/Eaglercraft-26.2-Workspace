package me.fzzyhmstrs.particle_core

import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.annotations.ConfigDeprecated
import me.fzzyhmstrs.fzzy_config.annotations.ConvertFrom
import me.fzzyhmstrs.fzzy_config.annotations.IgnoreVisibility
import me.fzzyhmstrs.fzzy_config.annotations.RequiresAction
import me.fzzyhmstrs.fzzy_config.annotations.Version
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag.Flag
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedChoiceList
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedIdentifierMap
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedSet
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt
import me.fzzyhmstrs.particle_core.PcConfig.CullingBehavior
import me.fzzyhmstrs.particle_core.PcConfig.DeprecatedType
import me.fzzyhmstrs.particle_core.PcConfig.PotionDisableType
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.Minecraft
import net.minecraft.client.particle.Particle
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ParticleStatus
import net.minecraft.util.Mth

@ConvertFrom(fileName = "particle_core_config_v1.json")
@IgnoreVisibility
@Version(version = 1)
@Environment(EnvType.CLIENT)
@SourceDebugExtension(["SMAP\nPcConfigImpl.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PcConfigImpl.kt\nme/fzzyhmstrs/particle_core/PcConfigImpl\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,122:1\n1849#2,3:123\n*S KotlinDebug\n*F\n+ 1 PcConfigImpl.kt\nme/fzzyhmstrs/particle_core/PcConfigImpl\n*L\n71#1:123,3\n*E\n"])
public class PcConfigImpl : Config {
   @Deprecated(message = "No longer used")
   @ConfigDeprecated
   private final var turnOffPotionParticles: ValidatedEnum<DeprecatedType>

   public final var disableParticles: ValidatedBoolean
      internal set

   private final var byTypeReductions: ValidatedIdentifierMap<Double>

   @RequiresAction(action = Action.RESTART)
   public final var maxParticlesPerSheet: ValidatedInt

   private final var particleRenderDistanceMultiplier: ValidatedDouble

   public final var asynchronousTicking: ValidatedBoolean
      internal set

   private final var cullingBlacklist: ValidatedSet<Identifier>
   private final var cullingBehavior: ValidatedEnum<CullingBehavior>
   private final var reduceAllChance: ValidatedFloat
   private final var reduceDecreasedChance: ValidatedFloat
   private final var turnOffPotionParticlesV2: ValidatedChoiceList<PotionDisableType>

   public open fun update(deserializedVersion: Int) {
      if (deserializedVersion == 0) {
         val l: java.util.List = ArraysKt.toList((this.turnOffPotionParticles.get() as PcConfig.DeprecatedType).mapTo)
         this.turnOffPotionParticlesV2.validateAndSetFlagged(l, arrayOf(Flag.QUIET))
         PcConfig.INSTANCE.previousChoices = l
      }
   }

   public fun setupParticleViewDistance() {
      PcConfig.INSTANCE.renderDistance = Mth.square(
         (double)(Minecraft.getInstance().options.getEffectiveRenderDistance() * 16)
            * (this.particleRenderDistanceMultiplier.get() as java.lang.Number).doubleValue()
      )
   }

   public fun shouldSpawnParticle(type: ParticleType<*>): Boolean {
      val var10000: ValidatedIdentifierMap = this.byTypeReductions
      val var10001: Identifier = BuiltInRegistries.PARTICLE_TYPE.getKey(type)
      label23@
      if (var10001 == null) {
         return true
      } else {
         val var4: java.lang.Double = var10000.get(var10001) as java.lang.Double
         return var4 == null || PcUtils.INSTANCE.random.nextDouble() < var4
      }
   }

   public fun passParticleCull(): Boolean {
      return (this.cullingBehavior.get() as PcConfig.CullingBehavior).pass()
   }

   public fun keepParticle(frustum: Frustum, particle: Particle): Boolean {
      return (this.cullingBehavior.get() as PcConfig.CullingBehavior).shouldKeep(frustum, particle)
   }

   public fun shouldBlacklistParticle(type: ParticleType<*>): Boolean {
      val var10000: ValidatedSet = this.cullingBlacklist
      val var10001: Identifier = BuiltInRegistries.PARTICLE_TYPE.getKey(type)
      return var10001 != null && var10000.contains(var10001)
   }

   public fun getReducedParticleSpawnType(mode: ParticleStatus): ParticleStatus {
      var outMode: ParticleStatus = mode
      if (mode === ParticleStatus.ALL && PcUtils.INSTANCE.random.nextFloat() < (this.reduceAllChance.get() as java.lang.Number).floatValue()) {
         outMode = ParticleStatus.DECREASED
      }

      if (outMode === ParticleStatus.DECREASED && PcUtils.INSTANCE.random.nextFloat() < (this.reduceDecreasedChance.get() as java.lang.Number).floatValue()) {
         outMode = ParticleStatus.MINIMAL
      }

      return outMode
   }
}
