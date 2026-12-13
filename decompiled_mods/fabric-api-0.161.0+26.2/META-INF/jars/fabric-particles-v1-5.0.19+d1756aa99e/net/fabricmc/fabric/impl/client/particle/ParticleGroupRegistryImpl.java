package net.fabricmc.fabric.impl.client.particle;

import it.unimi.dsi.fastutil.objects.Reference2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.particle.v1.ParticleGroupRegistry;
import net.fabricmc.fabric.impl.base.toposort.NodeSorting;
import net.fabricmc.fabric.impl.base.toposort.SortableNode;
import net.fabricmc.fabric.mixin.client.particle.ParticleEngineAccessor;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.VisibleForTesting;
import org.jspecify.annotations.Nullable;

public final class ParticleGroupRegistryImpl {
   public static final ParticleGroupRegistryImpl INSTANCE = new ParticleGroupRegistryImpl(ParticleEngineAccessor.getParticleRenderTypes());
   private final List<ParticleRenderType> renderTypes;
   private final Map<Identifier, ParticleGroupRegistryImpl.ParticleTextureNode> nodes = new HashMap<>();
   private final IdentityHashMap<ParticleRenderType, Function<ParticleEngine, ParticleGroup<?>>> factories = new IdentityHashMap<>();

   @VisibleForTesting
   public ParticleGroupRegistryImpl(List<ParticleRenderType> renderTypes) {
      ArrayList<ParticleRenderType> copyOfRenderTypes = new ArrayList<>(renderTypes);
      this.renderTypes = renderTypes;
      Identifier last = null;

      for (ParticleRenderType renderType : this.renderTypes) {
         Identifier id = ParticleGroupRegistry.getId(renderType);
         this.nodes.put(id, new ParticleGroupRegistryImpl.ParticleTextureNode(renderType));
         if (last != null) {
            ParticleGroupRegistryImpl.ParticleTextureNode.link(this.nodes.get(last), this.nodes.get(id));
         }

         last = id;
      }

      this.sort();
      assertIdentical(renderTypes, copyOfRenderTypes);
   }

   public void register(ParticleRenderType renderType, Function<ParticleEngine, ParticleGroup<?>> function) {
      Identifier id = ParticleGroupRegistry.getId(renderType);
      if (this.nodes.containsKey(id)) {
         throw new IllegalArgumentException("A ParticleRenderType with the id " + id + " has already been registered.");
      }

      if (this.factories.containsKey(renderType)) {
         throw new IllegalArgumentException("The specified ParticleRenderType instance has already been registered.");
      }

      ParticleGroupRegistryImpl.ParticleTextureNode node = new ParticleGroupRegistryImpl.ParticleTextureNode(id, renderType);
      this.nodes.put(id, node);
      this.renderTypes.add(renderType);
      this.factories.put(renderType, function);
      this.sort();
   }

   public void registerOrdering(Identifier first, Identifier second) {
      Objects.requireNonNull(first);
      Objects.requireNonNull(second);
      ParticleGroupRegistryImpl.ParticleTextureNode firstEntry = this.nodes.get(first);
      ParticleGroupRegistryImpl.ParticleTextureNode secondEntry = this.nodes.get(second);
      if (firstEntry == null) {
         throw new IllegalArgumentException("The specified first id " + first + " does not correspond to a registered ParticleRenderType.");
      }

      if (secondEntry == null) {
         throw new IllegalArgumentException("The specified second id " + second + " does not correspond to a registered ParticleRenderType.");
      }

      ParticleGroupRegistryImpl.ParticleTextureNode.link(firstEntry, secondEntry);
      this.sort();
   }

   public @Nullable ParticleRenderType getParticleRenderType(Identifier id) {
      Objects.requireNonNull(id);
      ParticleGroupRegistryImpl.ParticleTextureNode entry = this.nodes.get(id);
      return entry != null ? entry.renderType : null;
   }

   public @Nullable Function<ParticleEngine, ParticleGroup<?>> getFactory(ParticleRenderType renderType) {
      return this.factories.get(renderType);
   }

   private void sort() {
      List<ParticleGroupRegistryImpl.ParticleTextureNode> entries = new ArrayList<>(this.nodes.values());
      NodeSorting.sort(entries, "particle texture sheets", Comparator.comparing(a -> a.id));
      Reference2IntMap<ParticleRenderType> sheets = new Reference2IntLinkedOpenHashMap();

      for (int i = 0; i < entries.size(); i++) {
         sheets.put(entries.get(i).renderType, i);
      }

      this.renderTypes.sort(Comparator.comparingInt(sheets::getInt));
   }

   private static void assertIdentical(List<?> a, List<?> b) {
      if (a.size() != b.size()) {
         throw new AssertionError("Lists differ in size: " + a.size() + " != " + b.size());
      }

      for (int i = 0; i < a.size(); i++) {
         if (a.get(i) != b.get(i)) {
            throw new AssertionError("Lists differ at index " + i + ": " + a.get(i) + " != " + b.get(i));
         }
      }
   }

   private static class ParticleTextureNode extends SortableNode<ParticleGroupRegistryImpl.ParticleTextureNode> {
      final Identifier id;
      final ParticleRenderType renderType;

      private ParticleTextureNode(Identifier id, ParticleRenderType renderType) {
         this.id = id;
         this.renderType = renderType;
      }

      private ParticleTextureNode(ParticleRenderType renderType) {
         this.id = ParticleGroupRegistry.getId(renderType);
         this.renderType = renderType;
      }

      protected String getDescription() {
         return this.id.toString();
      }
   }
}
