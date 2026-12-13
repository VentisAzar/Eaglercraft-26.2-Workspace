package com.terraformersmc.modmenu.gui.widget;

import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.gui.widget.entries.ChildEntry;
import com.terraformersmc.modmenu.gui.widget.entries.IndependentEntry;
import com.terraformersmc.modmenu.gui.widget.entries.ModListEntry;
import com.terraformersmc.modmenu.gui.widget.entries.ParentEntry;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.ModSearch;
import com.terraformersmc.modmenu.util.mod.fabric.FabricIconHandler;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class ModListWidget extends ObjectSelectionList<ModListEntry> implements AutoCloseable {
   public static final boolean DEBUG = Boolean.getBoolean("modmenu.debug");
   private final ModsScreen parent;
   private @Nullable List<Mod> mods = null;
   private final Set<Mod> addedMods = new HashSet<>();
   private @Nullable String selectedModId = null;
   private final FabricIconHandler iconHandler = new FabricIconHandler();
   private @Nullable Double restoreScrollY = null;

   public ModListWidget(Minecraft client, int width, int height, int y, int itemHeight, @Nullable ModListWidget list, ModsScreen parent) {
      super(client, width, height, y, itemHeight);
      this.parent = parent;
      if (list != null) {
         this.mods = list.mods;
         this.restoreScrollY = list.scrollAmount();
      }
   }

   public void setScrollAmount(double amount) {
      super.setScrollAmount(amount);
      int denominator = Math.max(0, this.contentHeight() - (this.getBottom() - this.getY() - 4));
      if (denominator == 0) {
         this.parent.updateScrollPercent(0.0);
      } else {
         this.parent.updateScrollPercent(this.scrollAmount() / Math.max(0, this.contentHeight() - (this.getBottom() - this.getY() - 4)));
      }
   }

   public boolean isFocused() {
      return this.parent.getFocused() == this;
   }

   public void select(@Nullable ModListEntry entry) {
      this.setSelected(entry);
      if (entry != null) {
         Mod mod = entry.getMod();
         this.minecraft.getNarrator().saySystemChatQueued(Component.translatable("narrator.select", new Object[]{mod.getTranslatedName()}));
      }
   }

   public void setSelected(@Nullable ModListEntry entry) {
      super.setSelected(entry);
      if (entry == null) {
         this.selectedModId = null;
      } else {
         this.selectedModId = entry.getMod().getId();
      }

      this.parent.updateSelectedEntry((ModListEntry)this.getSelected());
   }

   protected boolean isSelectedEntry(int index) {
      ModListEntry selected = (ModListEntry)this.getSelected();
      ModListEntry entry = this.getEntry(index);
      return selected != null && entry != null && selected.getMod().getId().equals(entry.getMod().getId());
   }

   public int addEntry(ModListEntry entry) {
      if (this.addedMods.contains(entry.mod)) {
         return 0;
      }

      this.addedMods.add(entry.mod);
      int i = super.addEntry(entry);
      if (entry.getMod().getId().equals(this.selectedModId)) {
         this.setSelected(entry);
      }

      return i;
   }

   public @Nullable ModListEntry getEntry(int index) {
      return this.children().size() > index ? (ModListEntry)this.children().get(index) : null;
   }

   protected void removeEntry(ModListEntry entry) {
      this.addedMods.remove(entry.mod);
      super.removeEntry(entry);
   }

   protected void clearEntries() {
      this.setSelected((ModListEntry)null);
      this.addedMods.clear();
      super.clearEntries();
   }

   protected void remove(int index) {
      ModListEntry entry = (ModListEntry)this.children().get(index);
      this.addedMods.remove(entry.mod);
      super.removeEntry(entry);
   }

   public void finalizeInit() {
      this.filter(this.parent.getSearchInput(), true, true);
      if (this.restoreScrollY != null) {
         this.setScrollAmount(this.restoreScrollY);
         this.restoreScrollY = null;
      }
   }

   public void reloadFilters() {
      this.filter(this.parent.getSearchInput(), true, false);
   }

   public void filter(String searchTerm, boolean refresh) {
      this.filter(searchTerm, refresh, true);
   }

   private boolean hasVisibleChildMods(Mod parent) {
      List<Mod> children = ModMenu.PARENT_MAP.get(parent);
      ModMenuConfig.LibraryVisibility libraryVisibility = ModMenuConfig.SHOW_LIBRARIES.getValue();
      return !children.stream().allMatch(child -> child.isHidden() || libraryVisibility.hideMod(child, this.parent.getModHasConfigScreen(child.getId())));
   }

   public void filter(String searchTerm, boolean refresh, boolean reposition) {
      this.clearEntries();
      this.addedMods.clear();
      Collection<Mod> mods = ModMenu.MODS
         .values()
         .stream()
         .filter(mod -> ModMenuConfig.CONFIG_MODE.getValue() ? this.parent.getModHasConfigScreen(mod.getId()) : !mod.isHidden())
         .collect(Collectors.toSet());
      if (DEBUG) {
         mods = new ArrayList<>(mods);
      }

      if (this.mods == null || refresh) {
         this.mods = new ArrayList<>();
         this.mods.addAll(mods);
         this.mods.sort(ModMenuConfig.SORTING.getValue().getComparator());
      }

      for (Mod mod : ModSearch.search(this.parent, searchTerm, this.mods)) {
         String modId = mod.getId();
         if (!ModMenuConfig.SHOW_LIBRARIES.getValue().hideMod(mod, this.parent.getModHasConfigScreen(modId)) && !ModMenu.PARENT_MAP.values().contains(mod)) {
            if (ModMenu.PARENT_MAP.keySet().contains(mod) && this.hasVisibleChildMods(mod)) {
               List<Mod> children = ModMenu.PARENT_MAP.get(mod);
               children.sort(ModMenuConfig.SORTING.getValue().getComparator());
               ParentEntry parent = new ParentEntry(mod, children, this);
               this.addEntry(parent);
               if (this.parent.showModChildren.contains(modId)) {
                  List<Mod> validChildren = ModSearch.search(this.parent, searchTerm, children);

                  for (Mod child : validChildren) {
                     if (!ModMenuConfig.SHOW_LIBRARIES.getValue().hideMod(child, this.parent.getModHasConfigScreen(child.getId()))) {
                        this.addEntry(new ChildEntry(child, parent, this, validChildren.indexOf(child) == validChildren.size() - 1));
                     }
                  }
               }
            } else {
               this.addEntry(new IndependentEntry(mod, this));
            }
         }
      }

      this.repositionEntriesAfterContentChange();
      if (reposition) {
         if (this.parent.getSelectedEntry() != null && !this.children().isEmpty()
            || this.getSelected() != null && ((ModListEntry)this.getSelected()).getMod() != this.parent.getSelectedEntry().getMod()) {
            for (ModListEntry entry : this.children()) {
               if (entry.getMod().equals(this.parent.getSelectedEntry().getMod())) {
                  this.setSelected(entry);
               }
            }
         } else if (this.getSelected() == null && !this.children().isEmpty() && this.getEntry(0) != null) {
            this.setSelected(this.getEntry(0));
         }

         if (this.scrollAmount() > Math.max(0, this.contentHeight() - (this.getBottom() - this.getY() - 4))) {
            this.setScrollAmount(Math.max(0, this.contentHeight() - (this.getBottom() - this.getY() - 4)));
         }
      }
   }

   private void repositionEntriesAfterContentChange() {
      int rowLeft = this.getRowLeft();
      int rowWidth = this.getRowWidth();
      int nextY = this.getY() + 2 - (int)this.scrollAmount();

      for (ModListEntry entry : this.children()) {
         entry.updatePlacement(rowLeft, rowWidth, nextY);
         nextY += entry.getHeight();
      }
   }

   protected void extractListItems(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, float delta) {
      int entryLeft = this.getRowLeft();
      int entryWidth = this.getRowWidth();
      int entryHeight = this.defaultEntryHeight - 4;
      int entryCount = this.getItemCount();
      int x = this.getX();
      int y = this.getY();
      int yOffset = 2;

      for (int index = 0; index < entryCount; index++) {
         int entryTop = this.getRowTop(index) + 2;
         int entryBottom = this.getRowBottom(index);
         if (entryBottom >= y && entryTop <= this.getBottom()) {
            ModListEntry entry = this.getEntry(index);
            if (entry != null) {
               if (this.isSelectedEntry(index)) {
                  int entryContentLeft = entryLeft + entry.getXOffset() - 2;
                  int entryContentWidth = entryWidth - entry.getXOffset() + 4;
                  this.drawSelectionHighlight(
                     drawContext, entryContentLeft, entryTop + yOffset, entryContentWidth, entryHeight, this.isFocused() ? -1 : -8355712, -16777216
                  );
               }

               entry.setYOffset(yOffset);
               entry.extractContent(
                  drawContext, mouseX, mouseY, this.isMouseOver(mouseX, mouseY) && Objects.equals(this.getEntryAtPos(mouseX, mouseY), entry), delta
               );
            }
         }
      }
   }

   protected void drawSelectionHighlight(GuiGraphicsExtractor context, int x, int y, int width, int height, int borderColor, int fillColor) {
      context.fill(x, y - 2, x + width, y + height + 2, borderColor);
      context.fill(x + 1, y - 1, x + width - 1, y + height + 1, fillColor);
   }

   public void ensureVisible(ModListEntry entry) {
      int i = this.getRowTop(this.children().indexOf(entry));
      int j = i - this.getY() - 4 - this.defaultEntryHeight;
      if (j < 0) {
         this.setScrollAmount(this.scrollAmount() + j);
      }

      int k = this.getBottom() - i - this.defaultEntryHeight * 2;
      if (k < 0) {
         this.setScrollAmount(this.scrollAmount() - k);
      }
   }

   public boolean keyPressed(KeyEvent input) {
      if (input.isUp() || input.isDown()) {
         return super.keyPressed(input);
      } else {
         return this.getSelected() != null ? ((ModListEntry)this.getSelected()).keyPressed(input) : false;
      }
   }

   public final @Nullable ModListEntry getEntryAtPos(double x, double y) {
      int int_5 = Mth.floor(y - this.getY()) + (int)this.scrollAmount() - 4;
      int index = int_5 / this.defaultEntryHeight;
      return x < this.scrollBarX()
            && x >= this.getRowLeft()
            && x <= this.getRowLeft() + this.getRowWidth()
            && index >= 0
            && int_5 >= 0
            && index < this.getItemCount()
         ? (ModListEntry)this.children().get(index)
         : null;
   }

   protected int scrollBarX() {
      return this.width - 6;
   }

   public int getRowWidth() {
      return this.width - (Math.max(0, this.contentHeight() - (this.getBottom() - this.getY() - 4)) > 0 ? 18 : 12);
   }

   public int getRowLeft() {
      return this.getX() + 6;
   }

   public ModsScreen getParent() {
      return this.parent;
   }

   protected int contentHeight() {
      return super.contentHeight() + 4;
   }

   public int getDisplayedCountFor(Set<String> set) {
      int count = 0;

      for (ModListEntry c : this.children()) {
         if (set.contains(c.getMod().getId())) {
            count++;
         }
      }

      return count;
   }

   @Override
   public void close() {
      this.iconHandler.close();
   }

   public FabricIconHandler getFabricIconHandler() {
      return this.iconHandler;
   }
}
