package mezz.jei.common.config;

import java.util.function.Consumer;

public interface IClientToggleState {
   boolean isOverlayEnabled();

   void toggleOverlayEnabled();

   void setOverlayEnabled(boolean var1);

   Runnable addOverlayEnabledListener(Consumer<Boolean> var1);

   boolean isEditModeEnabled();

   void toggleEditModeEnabled();

   void setEditModeEnabled(boolean var1);

   Runnable addEditModeEnabledListener(Consumer<Boolean> var1);

   boolean isCheatItemsEnabled();

   void toggleCheatItemsEnabled();

   void setCheatItemsEnabled(boolean var1);

   Runnable addCheatItemsEnabledListener(Consumer<Boolean> var1);

   boolean isBookmarkOverlayEnabled();

   boolean isBookmarkEnabled();

   void toggleBookmarkEnabled();

   void setBookmarkEnabled(boolean var1);

   Runnable addBookmarkEnabledListener(Consumer<Boolean> var1);

   void addEditModeToggleListener(IClientToggleState.IEditModeListener var1);

   void clearListeners();

   interface IEditModeListener {
      void onEditModeChanged();
   }
}
