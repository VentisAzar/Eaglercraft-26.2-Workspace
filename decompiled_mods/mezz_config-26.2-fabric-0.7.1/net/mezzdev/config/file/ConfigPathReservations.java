package net.mezzdev.config.file;

import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.mezzdev.config.util.ErrorUtil;

final class ConfigPathReservations {
   private final Map<Path, ConfigPathReservations.Reservation> reservationsByPath = new HashMap<>();
   private final Map<Object, Set<Path>> pathsByOwner = new IdentityHashMap<>();

   public synchronized void replace(Object owner, String description, Collection<Path> paths) {
      owner = ErrorUtil.checkNotNull(owner, "owner");
      description = ErrorUtil.checkNotNull(description, "description");
      paths = ErrorUtil.checkNotNull(paths, "paths");
      Set<Path> normalizedPaths = new LinkedHashSet<>();

      for (Path path : paths) {
         path = ErrorUtil.checkNotNull(path, "path").toAbsolutePath().normalize();
         ConfigPathReservations.Reservation existing = this.reservationsByPath.get(path);
         if (existing != null && existing.owner() != owner) {
            throw new IllegalArgumentException(
               "Cannot reserve config file path for %s because it is already reserved by %s: %s".formatted(description, existing.description(), path)
            );
         }

         normalizedPaths.add(path);
      }

      for (Path previousPath : this.pathsByOwner.getOrDefault(owner, Set.of())) {
         if (!normalizedPaths.contains(previousPath)) {
            this.reservationsByPath.remove(previousPath);
         }
      }

      for (Path path : normalizedPaths) {
         this.reservationsByPath.put(path, new ConfigPathReservations.Reservation(owner, description));
      }

      if (normalizedPaths.isEmpty()) {
         this.pathsByOwner.remove(owner);
      } else {
         this.pathsByOwner.put(owner, Set.copyOf(normalizedPaths));
      }
   }

   private record Reservation(Object owner, String description) {
   }
}
