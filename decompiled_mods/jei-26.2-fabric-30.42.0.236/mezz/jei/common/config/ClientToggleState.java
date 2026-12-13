package mezz.jei.common.config;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ClientToggleState implements IClientToggleState {
   private final List<IClientToggleState.IEditModeListener> editModeListeners = new ArrayList<>();
   private final List<Consumer<Boolean>> overlayEnabledListeners = new ArrayList<>();
   private final List<Consumer<Boolean>> bookmarkEnabledListeners = new ArrayList<>();
   private final List<Consumer<Boolean>> cheatItemsEnabledListeners = new ArrayList<>();
   private final List<Consumer<Boolean>> editModeEnabledListeners = new ArrayList<>();
   private boolean overlayEnabled = true;
   private boolean cheatItemsEnabled = false;
   private boolean editModeEnabled = false;
   private boolean bookmarkOverlayEnabled = true;

   @Override
   public boolean isOverlayEnabled() {
      return this.overlayEnabled;
   }

   @Override
   public void toggleOverlayEnabled() {
      this.setOverlayEnabled(!this.overlayEnabled);
   }

   @Override
   public void setOverlayEnabled(boolean value) {
      if (this.overlayEnabled != value) {
         this.overlayEnabled = value;
         notifyListeners(this.overlayEnabledListeners, value);
      }
   }

   @Override
   public Runnable addOverlayEnabledListener(Consumer<Boolean> listener) {
      return addListener(this.overlayEnabledListeners, listener);
   }

   @Override
   public boolean isBookmarkOverlayEnabled() {
      return this.isOverlayEnabled() && this.isBookmarkEnabled();
   }

   @Override
   public boolean isBookmarkEnabled() {
      return this.bookmarkOverlayEnabled;
   }

   @Override
   public void toggleBookmarkEnabled() {
      this.setBookmarkEnabled(!this.bookmarkOverlayEnabled);
   }

   @Override
   public void setBookmarkEnabled(boolean value) {
      if (this.bookmarkOverlayEnabled != value) {
         this.bookmarkOverlayEnabled = value;
         notifyListeners(this.bookmarkEnabledListeners, value);
      }
   }

   @Override
   public Runnable addBookmarkEnabledListener(Consumer<Boolean> listener) {
      return addListener(this.bookmarkEnabledListeners, listener);
   }

   @Override
   public boolean isCheatItemsEnabled() {
      return this.cheatItemsEnabled;
   }

   @Override
   public void toggleCheatItemsEnabled() {
      this.setCheatItemsEnabled(!this.cheatItemsEnabled);
   }

   @Override
   public void setCheatItemsEnabled(boolean value) {
      if (this.cheatItemsEnabled != value) {
         this.cheatItemsEnabled = value;
         notifyListeners(this.cheatItemsEnabledListeners, value);
      }
   }

   @Override
   public Runnable addCheatItemsEnabledListener(Consumer<Boolean> listener) {
      return addListener(this.cheatItemsEnabledListeners, listener);
   }

   @Override
   public boolean isEditModeEnabled() {
      return this.editModeEnabled;
   }

   @Override
   public void toggleEditModeEnabled() {
      this.setEditModeEnabled(!this.editModeEnabled);
   }

   @Override
   public void setEditModeEnabled(boolean value) {
      if (this.editModeEnabled != value) {
         this.editModeEnabled = value;
         this.editModeListeners.forEach(IClientToggleState.IEditModeListener::onEditModeChanged);
         notifyListeners(this.editModeEnabledListeners, value);
      }
   }

   @Override
   public Runnable addEditModeEnabledListener(Consumer<Boolean> listener) {
      return addListener(this.editModeEnabledListeners, listener);
   }

   @Override
   public void addEditModeToggleListener(IClientToggleState.IEditModeListener listener) {
      this.editModeListeners.add(listener);
   }

   @Override
   public void clearListeners() {
      this.editModeListeners.clear();
      this.overlayEnabledListeners.clear();
      this.bookmarkEnabledListeners.clear();
      this.cheatItemsEnabledListeners.clear();
      this.editModeEnabledListeners.clear();
   }

   private static <T> Runnable addListener(List<Consumer<T>> listeners, Consumer<T> listener) {
      listeners.add(listener);
      return () -> listeners.remove(listener);
   }

   private static <T> void notifyListeners(List<Consumer<T>> listeners, T value) {
      List.copyOf(listeners).forEach(listener -> listener.accept(value));
   }
}
