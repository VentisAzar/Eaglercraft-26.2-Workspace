package dev.architectury.hooks.fabric;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;

public class PackRepositoryHooksImpl {
   public static void addSource(PackRepository repository, RepositorySource source) {
      List<RepositorySource> set = new ArrayList<>(repository.sources);
      set.add(source);
      repository.sources = new HashSet<>(set);
   }
}
