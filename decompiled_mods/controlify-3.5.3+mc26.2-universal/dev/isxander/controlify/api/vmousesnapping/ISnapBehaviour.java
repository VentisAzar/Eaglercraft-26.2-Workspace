package dev.isxander.controlify.api.vmousesnapping;

import java.util.Set;
import java.util.function.Consumer;

public interface ISnapBehaviour {
   default void controlify$collectSnapPoints(Consumer<SnapPoint> consumer) {
      for (SnapPoint point : this.getSnapPoints()) {
         consumer.accept(point);
      }
   }

   @Deprecated
   default Set<SnapPoint> getSnapPoints() {
      return Set.of();
   }
}
