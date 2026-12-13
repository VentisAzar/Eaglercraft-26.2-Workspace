package me.fzzyhmstrs.particle_core.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import me.fallenbreath.conditionalmixin.api.annotation.Condition.Type;
import me.fzzyhmstrs.particle_core.PcConfig;
import me.fzzyhmstrs.particle_core.SynchronizedIdentityHashMap;
import me.fzzyhmstrs.particle_core.interfaces.TickResult;
import me.fzzyhmstrs.particle_core.plugin.PcConditionTester;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ReportedException;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.particles.ParticleLimit;
import net.minecraft.util.profiling.Profiler;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition(type = Type.TESTER, tester = PcConditionTester.class))
@Debug(export = true)
@Environment(EnvType.CLIENT)
@Mixin(value = ParticleEngine.class, priority = 100000)
public abstract class ParticleEngineAsyncMixin {
   @Unique
   private static final Object lock = new Object() {};
   @Unique
   private static final Set<Class<?>> unsafeParticles = ConcurrentHashMap.newKeySet();
   @Shadow
   @Final
   private Map<ParticleRenderType, ParticleGroup<? extends Particle>> particles;

   @Shadow
   protected abstract void updateCount(ParticleLimit var1, int var2);

   @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "com/google/common/collect/Maps.newIdentityHashMap ()Ljava/util/IdentityHashMap;"))
   private IdentityHashMap<?, ?> particle_core_setupSynchronizedParticleMap(Operation<IdentityHashMap<?, ?>> original) {
      return new SynchronizedIdentityHashMap((IdentityHashMap)original.call(new Object[0]));
   }

   @WrapOperation(method = "add(Lnet/minecraft/client/particle/Particle;)V", at = @At(value = "INVOKE", target = "java/util/Queue.add (Ljava/lang/Object;)Z"))
   private boolean particle_core_synchronizeParticleAdds(Queue<? extends Particle> instance, Object e, Operation<Boolean> original) {
      synchronized (lock) {
         return (Boolean)original.call(new Object[]{instance, e});
      }
   }

   @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "java/util/Map.forEach (Ljava/util/function/BiConsumer;)V"))
   private void particle_core_asyncParticleTicking(
      Map<ParticleRenderType, Queue<Particle>> instance, BiConsumer<? super ParticleRenderType, ? extends Queue<Particle>> v, Operation<Void> original
   ) {
      if (!(Boolean)PcConfig.INSTANCE.getImpl().getAsynchronousTicking().get()) {
         original.call(new Object[]{instance, v});
      } else {
         try {
            Set<Entry<ParticleRenderType, ParticleGroup<? extends Particle>>> entries = this.particles.entrySet();
            synchronized (this.particles) {
               List<CompletableFuture<TickResult.Results>> futures = new ArrayList<>(entries.size());
               float threshold = ((Integer)PcConfig.INSTANCE.getImpl().getMaxParticlesPerSheet().get()).intValue() * 0.35F;

               for (Entry<ParticleRenderType, ParticleGroup<? extends Particle>> entry : entries) {
                  Profiler.get().push(entry.getKey().toString());
                  if (!entry.getValue().isEmpty() && threshold < entry.getValue().size()) {
                     futures.add(CompletableFuture.supplyAsync(() -> this.asyncTickParticles(entry.getValue())));
                  }
               }

               for (Entry<ParticleRenderType, ParticleGroup<?>> entry : entries) {
                  if (entry.getValue().isEmpty() || threshold >= entry.getValue().size()) {
                     this.syncTickParticles(entry.getValue());
                     Profiler.get().pop();
                  }
               }

               CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

               for (CompletableFuture<TickResult.Results> future : futures) {
                  this.finalizeParticles(future.join());
                  Profiler.get().pop();
               }
            }
         } catch (Exception e) {
            PcConfig.INSTANCE.getLogger().error("Asynchronous particle ticking may have encountered a concurrency problem; disabling", e);
            PcConfig.INSTANCE.getImpl().getAsynchronousTicking().validateAndSet(false);
         }
      }
   }

   @Unique
   private void syncTickParticles(ParticleGroup<?> particles) {
      particles.tickParticles();
   }

   @Unique
   private TickResult.Results asyncTickParticles(ParticleGroup<? extends Particle> particleCollection) {
      Consumer<Particle> tick = ((ParticleGroupAccessor)particleCollection)::callTickParticle;
      List<TickResult> results = ((ParticleGroupAccessor)particleCollection).getParticles().parallelStream().map(p -> this.tickParticleSafe(tick, p)).toList();
      return new TickResult.Results(results, particleCollection);
   }

   @Unique
   private TickResult tickParticleSafe(Consumer<Particle> tick, Particle particle) {
      try {
         if (unsafeParticles.contains(particle.getClass())) {
            return new TickResult(true, particle);
         }

         tick.accept(particle);
      } catch (ReportedException e) {
         if (e.getCause() != null) {
            String msg = e.getCause().getMessage();
            if (msg != null
               && (
                  Objects.equals(msg, "Accessing LegacyRandomSource from multiple threads")
                     || msg.contains("ThreadLocalRandom accessed from a different thread")
               )) {
               unsafeParticles.add(particle.getClass());
               return new TickResult(true, particle);
            }

            if (this.checkStackTrace(e.getCause())) {
               unsafeParticles.add(particle.getClass());
               return new TickResult(true, particle);
            }
         }

         throw e;
      }

      return new TickResult(false, particle);
   }

   @Unique
   private boolean checkStackTrace(Throwable e) {
      StackTraceElement[] elements = e.getStackTrace();
      if (elements.length == 0) {
         return false;
      }

      String clazz = elements[0].getClassName();
      return clazz.contains("ThreadingDetector") || clazz.contains("CheckedThreadLocalRandom");
   }

   @Unique
   private void finalizeParticles(TickResult.Results result) {
      int i = 0;

      for (TickResult tr : result.results()) {
         if (tr.failure()) {
            i++;
            ((ParticleGroupAccessor)result.originalCollection()).callTickParticle(tr.particle());
         }
      }

      if (i > ((ParticleGroupAccessor)result.originalCollection()).getParticles().size() * 2 / 3) {
         PcConfig.INSTANCE.getLogger().error("Asynchronous particle ticking encountered issues with over 2/3 of particles; disabling");
         PcConfig.INSTANCE.getImpl().getAsynchronousTicking().validateAndSet(false);
      }

      Iterator<? extends Particle> iterator = ((ParticleGroupAccessor)result.originalCollection()).getParticles().iterator();

      while (iterator.hasNext()) {
         Particle particle = iterator.next();
         if (!particle.isAlive()) {
            particle.getParticleLimit().ifPresent(group -> this.updateCount(group, -1));
            iterator.remove();
         }
      }
   }
}
