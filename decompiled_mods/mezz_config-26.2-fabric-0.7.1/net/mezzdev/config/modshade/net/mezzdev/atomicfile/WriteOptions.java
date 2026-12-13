package net.mezzdev.config.modshade.net.mezzdev.atomicfile;

import java.time.Duration;
import java.util.Objects;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.internal.FileIo;

public record WriteOptions(
   AtomicMovePolicy atomicMovePolicy, ParentDirectoryPolicy parentDirectoryPolicy, PermissionPolicy permissionPolicy, Duration retryTimeout
) {
   public static final WriteOptions DEFAULT = new WriteOptions(
      AtomicMovePolicy.REQUIRE_ATOMIC, ParentDirectoryPolicy.CREATE_IF_MISSING, PermissionPolicy.USE_STAGING_PERMISSIONS, Duration.ofSeconds(2L)
   );

   public WriteOptions {
      Objects.requireNonNull(atomicMovePolicy, "atomicMovePolicy");
      Objects.requireNonNull(parentDirectoryPolicy, "parentDirectoryPolicy");
      Objects.requireNonNull(permissionPolicy, "permissionPolicy");
      FileIo.retryNanos(retryTimeout);
   }

   public WriteOptions withAtomicMovePolicy(AtomicMovePolicy policy) {
      return new WriteOptions(policy, this.parentDirectoryPolicy, this.permissionPolicy, this.retryTimeout);
   }

   public WriteOptions withParentDirectoryPolicy(ParentDirectoryPolicy policy) {
      return new WriteOptions(this.atomicMovePolicy, policy, this.permissionPolicy, this.retryTimeout);
   }

   public WriteOptions withPermissionPolicy(PermissionPolicy policy) {
      return new WriteOptions(this.atomicMovePolicy, this.parentDirectoryPolicy, policy, this.retryTimeout);
   }

   public WriteOptions withRetryTimeout(Duration timeout) {
      return new WriteOptions(this.atomicMovePolicy, this.parentDirectoryPolicy, this.permissionPolicy, timeout);
   }
}
