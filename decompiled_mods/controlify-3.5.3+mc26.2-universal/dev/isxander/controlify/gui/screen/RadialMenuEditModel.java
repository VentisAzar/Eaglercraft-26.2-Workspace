package dev.isxander.controlify.gui.screen;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

final class RadialMenuEditModel {
   private final List<Identifier> actions;
   @Nullable
   private Identifier carried;

   RadialMenuEditModel(List<Identifier> actions) {
      this.actions = new ArrayList<>(new LinkedHashSet<>(actions));
   }

   List<Identifier> actions() {
      return List.copyOf(this.actions);
   }

   boolean isCarrying() {
      return this.carried != null;
   }

   @Nullable
   Identifier carried() {
      return this.carried;
   }

   boolean carriedIsEquipped() {
      return this.carried != null && this.actions.contains(this.carried);
   }

   void pickUp(Identifier id) {
      if (this.carried != null) {
         throw new IllegalStateException("Already carrying a radial action");
      }

      this.carried = id;
   }

   void drop() {
      this.carried = null;
   }

   int unequipCarried() {
      if (!this.carriedIsEquipped()) {
         return this.actions.size();
      }

      int index = this.actions.indexOf(this.carried);
      this.actions.remove(index);
      return index;
   }

   boolean equipCarried(int index) {
      if (this.carried != null && !this.actions.contains(this.carried)) {
         this.actions.add(Math.clamp(index, 0, this.actions.size()), this.carried);
         return true;
      } else {
         return false;
      }
   }

   boolean moveCarried(int direction) {
      if (this.carriedIsEquipped() && direction != 0) {
         int oldIndex = this.actions.indexOf(this.carried);
         return this.moveCarriedTo(oldIndex + Integer.signum(direction));
      } else {
         return false;
      }
   }

   boolean moveCarriedTo(int index) {
      if (!this.carriedIsEquipped()) {
         return false;
      }

      int oldIndex = this.actions.indexOf(this.carried);
      int newIndex = Math.clamp(index, 0, this.actions.size() - 1);
      if (oldIndex == newIndex) {
         return false;
      }

      this.actions.remove(oldIndex);
      this.actions.add(newIndex, this.carried);
      return true;
   }
}
