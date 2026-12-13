package com.terraformersmc.modmenu.util.mod.quilt;

import com.google.common.collect.Lists;
import com.google.common.hash.Hashing;
import com.terraformersmc.modmenu.util.UpdateCheckerUtil;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.fabric.FabricMod;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.quiltmc.loader.api.ModContainer;
import org.quiltmc.loader.api.ModContributor;
import org.quiltmc.loader.api.ModMetadata;
import org.quiltmc.loader.api.QuiltLoader;
import org.quiltmc.loader.api.ModContainer.BasicSourceType;

public class QuiltMod extends FabricMod {
   protected final ModContainer container;
   protected final ModMetadata metadata;

   public QuiltMod(net.fabricmc.loader.api.ModContainer fabricModContainer, Set<String> modpackMods) {
      super(fabricModContainer, modpackMods);
      this.container = (ModContainer)QuiltLoader.getModContainer(fabricModContainer.getMetadata().getId()).get();
      this.metadata = this.container.metadata();
      if ("quilt_loader".equals(this.metadata.id())) {
         this.badges.add(Mod.Badge.LIBRARY);
      }
   }

   @NotNull
   @Override
   public List<String> getAuthors() {
      List<String> authors = this.metadata
         .contributors()
         .stream()
         .filter(contributor -> contributor.role().equals("Author") || contributor.role().equals("Owner"))
         .<String>map(ModContributor::name)
         .collect(Collectors.toList());
      if (authors.isEmpty()) {
         this.metadata.contributors().stream().findFirst().ifPresent(modContributor -> authors.add(modContributor.name()));
      }

      if (authors.isEmpty()) {
         if ("minecraft".equals(this.getId())) {
            return Lists.newArrayList(new String[]{"Mojang Studios"});
         }

         if ("java".equals(this.getId())) {
            return Lists.newArrayList(new String[]{System.getProperty("java.vendor")});
         }
      }

      return authors;
   }

   @NotNull
   @Override
   public Map<String, Collection<String>> getContributors() {
      Map<String, Collection<String>> contributors = new LinkedHashMap<>();

      for (ModContributor contributor : this.metadata.contributors()) {
         contributors.put(contributor.name(), contributor.roles());
      }

      return contributors;
   }

   @NotNull
   @Override
   public SortedMap<String, Set<String>> getCredits() {
      SortedMap<String, Set<String>> credits = new TreeMap<>();
      Map<String, Collection<String>> contributors = this.getContributors();

      for (Entry<String, Collection<String>> contributor : contributors.entrySet()) {
         for (String role : contributor.getValue()) {
            credits.computeIfAbsent(role, key -> new LinkedHashSet<>());
            credits.get(role).add(contributor.getKey());
         }
      }

      return credits;
   }

   @Nullable
   @Override
   public String getSha512Hash() throws IOException {
      String fabricResult = super.getSha512Hash();
      if (fabricResult == null) {
         UpdateCheckerUtil.LOGGER.debug("Checking {}", this.getId());
         if (this.container.getSourceType().equals(BasicSourceType.NORMAL_QUILT) || this.container.getSourceType().equals(BasicSourceType.NORMAL_FABRIC)) {
            for (List<Path> paths : this.container.getSourcePaths()) {
               List<Path> jars = paths.stream().filter(p -> p.toString().toLowerCase(Locale.ROOT).endsWith(".jar")).toList();
               if (jars.size() == 1 && jars.get(0).getFileSystem() == FileSystems.getDefault()) {
                  Path path = jars.get(0);
                  if (Files.exists(path)) {
                     UpdateCheckerUtil.LOGGER.debug("Found {} hash", this.getId());
                     return com.google.common.io.Files.asByteSource(path.toFile()).hash(Hashing.sha512()).toString();
                  }
               }
            }
         }
      }

      return fabricResult;
   }
}
