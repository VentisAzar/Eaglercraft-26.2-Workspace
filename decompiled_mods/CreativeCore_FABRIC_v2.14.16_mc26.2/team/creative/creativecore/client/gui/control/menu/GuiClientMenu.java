package team.creative.creativecore.client.gui.control.menu;

import java.util.Map.Entry;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.sounds.SoundEvents;
import team.creative.creativecore.client.gui.GuiClientControl;
import team.creative.creativecore.client.gui.control.parent.GuiClientScrollY;
import team.creative.creativecore.client.gui.control.simple.GuiClientLabel;
import team.creative.creativecore.client.gui.extension.GuiExtensionCreator;
import team.creative.creativecore.common.gui.Align;
import team.creative.creativecore.common.gui.control.menu.GuiMenu;
import team.creative.creativecore.common.gui.control.menu.GuiMenuRoot;
import team.creative.creativecore.common.gui.control.menu.GuiMenuSub;
import team.creative.creativecore.common.gui.style.ControlFormatting;
import team.creative.creativecore.common.gui.style.GuiStyle;
import team.creative.creativecore.common.gui.style.display.DisplayColor;
import team.creative.creativecore.common.util.type.tree.NamedTree;

public abstract class GuiClientMenu<K, T extends GuiMenu<K>> extends GuiClientScrollY<T> implements GuiMenu.GuiMenuDist<K> {
   public final GuiExtensionCreator<GuiClientMenu, GuiMenu> submenu = new GuiExtensionCreator<GuiClientMenu, GuiMenu>(this) {
      @Override
      public void markKeptFocus() {
         super.markKeptFocus();
         GuiClientMenu.this.parentCreator().markKeptFocus();
      }
   };
   protected NamedTree<K> tree;
   private String opened;

   public GuiClientMenu(T control) {
      super(control);
   }

   @Override
   public void populateEntryTree(NamedTree<GuiMenu.GuiMenuEntry> entryTree) {
      for (Entry<String, NamedTree<K>> entry : this.tree.entries()) {
         entryTree.add(entry.getKey(), this.control.get(entry.getKey(), GuiMenu.GuiMenuEntry.class));
      }

      if (this.submenu.hasExtension()) {
         this.submenu.get().populateEntryTree(entryTree.folder(this.opened));
      }
   }

   @Override
   public void init(NamedTree tree) {
      this.tree = tree;
      this.hoveredScroll = true;
      this.align = Align.STRETCH;
      this.spacing = -1;
   }

   @Override
   protected ControlFormatting defaultFormatting() {
      return ControlFormatting.TRANSPARENT;
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      if (super.mouseClicked(x, y, info)) {
         this.parentCreator().markKeptFocus();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public abstract boolean isRoot();

   @Override
   public abstract GuiMenuRoot<K> root();

   public abstract GuiExtensionCreator<? extends GuiClientControl, ? extends GuiMenu> parentCreator();

   @Override
   public void buildTree() {
      String path = this.tree.path();
      if (!path.isBlank()) {
         path = path + ".";
      }

      for (Entry<String, NamedTree<K>> entry : this.tree.entries()) {
         this.control.add(new GuiMenu.GuiMenuEntry<>(this.control, entry.getKey(), path + entry.getKey(), entry.getValue()));
      }
   }

   @Override
   public void closed() {
      if (this.submenu.hasExtension()) {
         this.submenu.close();
      }
   }

   public static class GuiClientMenuEntry extends GuiClientLabel<GuiMenu.GuiMenuEntry> implements GuiMenu.GuiMenuEntryDist {
      private static final GuiStyle HOVERED = new GuiStyle();
      private boolean highlighted;

      public GuiClientMenuEntry(GuiMenu.GuiMenuEntry control) {
         super(control);
      }

      public GuiClientMenu getMenu() {
         return (GuiClientMenu)this.control.menu().dist();
      }

      @Override
      public void setHighlighted(boolean value) {
         this.highlighted = value;
      }

      @Override
      public void close() {
         GuiClientMenu menu = this.getMenu();
         if (menu.submenu.hasExtension()) {
            menu.submenu.close();
         }
      }

      @Override
      public void open() {
         GuiClientMenu menu = this.getMenu();
         if (menu.submenu.hasExtension()) {
            menu.submenu.close();
         }

         GuiMenuSub sub = new GuiMenuSub<>(menu.root(), this.control.folder);
         ((GuiClientMenuSub)sub.dist()).parent = menu.submenu;
         menu.submenu.open(sub, this, GuiExtensionCreator.ExtensionDirection.RIGHT);
         menu.opened = this.control.name;
      }

      @Override
      public void mouseMoved(double x, double y) {
         if (this.rect.insideLocalPos(x, y) && this.control.folder.hasChildren()) {
            GuiClientMenu<?, ? extends GuiMenu<?>> dist = (GuiClientMenu<?, ? extends GuiMenu<?>>)this.control.menu().dist();
            if (dist.submenu.hasExtension()) {
               dist.submenu.close();
            }

            dist.submenu.open(new GuiMenuSub<>(this.control.menu().root(), this.control.folder), this, GuiExtensionCreator.ExtensionDirection.RIGHT);
         }
      }

      @Override
      public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
         if (this.control.folder.value != null) {
            this.control.menu().root().select(this.control.folder.path(), this.control.folder.value);
            this.playSound(SoundEvents.UI_BUTTON_CLICK);
         }

         return true;
      }

      @Override
      public GuiStyle getStyle() {
         return this.highlighted ? HOVERED : super.getStyle();
      }

      @Override
      protected ControlFormatting defaultFormatting() {
         return ControlFormatting.CLICKABLE;
      }

      static {
         HOVERED.clickable = new DisplayColor(0.7F, 0.7F, 0.7F, 1.0F);
      }
   }
}
