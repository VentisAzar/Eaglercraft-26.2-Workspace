package com.terraformersmc.modmenu.gui.widget.entries;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.gui.widget.ModListWidget;
import com.terraformersmc.modmenu.gui.widget.UpdateAvailableBadge;
import com.terraformersmc.modmenu.util.DrawingUtil;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.ModBadgeRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList.Entry;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class ModListEntry extends Entry<ModListEntry> {
   public static final Identifier UNKNOWN_ICON = Identifier.withDefaultNamespace("textures/misc/unknown_pack.png");
   private static final Identifier MOD_CONFIGURATION_ICON = Identifier.fromNamespaceAndPath("modmenu", "textures/gui/mod_configuration.png");
   private static final Identifier ERROR_ICON = Identifier.withDefaultNamespace("world_list/error");
   private static final Identifier ERROR_HIGHLIGHTED_ICON = Identifier.withDefaultNamespace("world_list/error_highlighted");
   protected final Minecraft client;
   public final Mod mod;
   protected final ModListWidget list;
   protected @Nullable Identifier iconLocation;
   protected static final int FULL_ICON_SIZE = 32;
   protected static final int COMPACT_ICON_SIZE = 19;
   protected long sinceLastClick;
   protected int yOffset = 0;

   public ModListEntry(Mod mod, ModListWidget list) {
      this.mod = mod;
      this.list = list;
      this.client = Minecraft.getInstance();
   }

   public Component getNarration() {
      return Component.literal(this.mod.getTranslatedName());
   }

   public void extractContent(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, boolean hovered, float delta) {
      int x = this.getX() + this.getXOffset();
      int y = this.getContentY() + this.getYOffset();
      int rowWidth = this.getContentWidth();
      int iconSize = ModMenuConfig.COMPACT_LIST.getValue() ? 19 : 32;
      String modId = this.mod.getId();
      if ("java".equals(modId)) {
         DrawingUtil.drawRandomVersionBackground(this.mod, drawContext, x, y, iconSize, iconSize);
      }

      drawContext.blit(RenderPipelines.GUI_TEXTURED, this.getIconTexture(), x, y, 0.0F, 0.0F, iconSize, iconSize, iconSize, iconSize, ARGB.white(1.0F));
      Component name = Component.literal(this.mod.getTranslatedName());
      FormattedText trimmedName = name;
      int maxNameWidth = rowWidth - iconSize - 3;
      Font font = this.client.font;
      if (font.width(name) > maxNameWidth) {
         FormattedText ellipsis = FormattedText.of("...");
         trimmedName = FormattedText.composite(new FormattedText[]{font.substrByWidth(name, maxNameWidth - font.width(ellipsis)), ellipsis});
      }

      drawContext.text(font, Language.getInstance().getVisualOrder(trimmedName), x + iconSize + 3, y + 1, -1);
      int updateBadgeXOffset = 0;
      if (ModMenuConfig.UPDATE_CHECKER.getValue()
         && !ModMenuConfig.DISABLE_UPDATE_CHECKER.getValue().contains(modId)
         && (this.mod.hasUpdate() || this.mod.getChildHasUpdate())) {
         UpdateAvailableBadge.renderBadge(drawContext, x + iconSize + 3 + font.width(name) + 2, y);
         updateBadgeXOffset = 11;
      }

      if (!ModMenuConfig.HIDE_BADGES.getValue()) {
         new ModBadgeRenderer(x + iconSize + 3 + font.width(name) + 2 + updateBadgeXOffset, y, x + rowWidth, this.mod, this.list.getParent())
            .draw(drawContext, mouseX, mouseY);
      }

      if (!ModMenuConfig.COMPACT_LIST.getValue()) {
         String summary = this.mod.getSummary();
         DrawingUtil.drawWrappedString(drawContext, summary, x + iconSize + 3 + 4, y + 9 + 2, rowWidth - iconSize - 7, 2, -8355712);
      } else {
         DrawingUtil.drawWrappedString(drawContext, this.mod.getPrefixedVersion(), x + iconSize + 3, y + 9 + 2, rowWidth - iconSize - 7, 2, -8355712);
      }

      if (!(this instanceof ParentEntry)
         && ModMenuConfig.QUICK_CONFIGURE.getValue()
         && (this.list.getParent().getModHasConfigScreen(modId) || this.list.getParent().modScreenErrors.containsKey(modId))) {
         int textureSize = ModMenuConfig.COMPACT_LIST.getValue() ? 152 : 256;
         if (hovered) {
            drawContext.fill(x, y, x + iconSize, y + iconSize, -1601138544);
            boolean hoveringIcon = mouseX - x < iconSize;
            if (this.list.getParent().modScreenErrors.containsKey(modId)) {
               drawContext.blitSprite(RenderPipelines.GUI_TEXTURED, hoveringIcon ? ERROR_HIGHLIGHTED_ICON : ERROR_ICON, x, y, iconSize, iconSize);
            } else {
               int v = hoveringIcon ? iconSize : 0;
               drawContext.blit(
                  RenderPipelines.GUI_TEXTURED, MOD_CONFIGURATION_ICON, x, y, 0.0F, v, iconSize, iconSize, textureSize, textureSize, ARGB.white(1.0F)
               );
            }

            if (hoveringIcon) {
               drawContext.requestCursor(this.shouldTakeFocusAfterInteraction() ? CursorTypes.POINTING_HAND : CursorTypes.NOT_ALLOWED);
            }
         }
      }
   }

   public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
      this.list.select(this);
      if (ModMenuConfig.QUICK_CONFIGURE.getValue() && this.list.getParent().getModHasConfigScreen(this.mod.getId())) {
         int iconSize = ModMenuConfig.COMPACT_LIST.getValue() ? 19 : 32;
         if (click.x() - this.list.getRowLeft() <= iconSize) {
            this.openConfig();
         } else if (Util.getMillis() - this.sinceLastClick < 250L) {
            this.openConfig();
         }
      }

      this.sinceLastClick = Util.getMillis();
      return true;
   }

   public void openConfig() {
      this.list.getParent().safelyOpenConfigScreen(this.mod.getId());
   }

   public Mod getMod() {
      return this.mod;
   }

   public Identifier getIconTexture() {
      if (this.iconLocation == null) {
         this.iconLocation = Identifier.fromNamespaceAndPath("modmenu", this.mod.getId() + "_icon");
         DynamicTexture icon = this.mod.getIcon(this.list.getFabricIconHandler(), 64 * (Integer)this.client.options.guiScale().get());
         this.client.getTextureManager().register(this.iconLocation, icon);
      }

      return this.iconLocation;
   }

   public void updatePlacement(int leftX, int width, int y) {
      this.setX(leftX);
      this.setWidth(width);
      this.setY(y);
   }

   public int getXOffset() {
      return 0;
   }

   public void setYOffset(int offset) {
      this.yOffset = offset;
   }

   public int getYOffset() {
      return this.yOffset;
   }
}
