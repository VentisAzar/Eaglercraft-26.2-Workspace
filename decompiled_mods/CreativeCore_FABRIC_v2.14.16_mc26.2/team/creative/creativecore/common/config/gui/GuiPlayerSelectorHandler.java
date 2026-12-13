package team.creative.creativecore.common.config.gui;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.level.GameType;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.control.collection.GuiListBoxBase;
import team.creative.creativecore.common.gui.control.simple.GuiButton;
import team.creative.creativecore.common.gui.control.simple.GuiStateButton;
import team.creative.creativecore.common.gui.control.simple.GuiTextfield;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;
import team.creative.creativecore.common.util.player.PlayerSelector;
import team.creative.creativecore.common.util.registry.NamedHandlerRegistry;
import team.creative.creativecore.common.util.text.TextMapBuilder;

@Environment(EnvType.CLIENT)
public abstract class GuiPlayerSelectorHandler<T extends PlayerSelector> {
   public static final NamedHandlerRegistry<GuiPlayerSelectorHandler> REGISTRY = new NamedHandlerRegistry<>(null);

   public static GuiPlayerSelectorHandler get(PlayerSelector selector) {
      return REGISTRY.get(PlayerSelector.REGISTRY.getId(selector));
   }

   public String getName() {
      return REGISTRY.getId(this);
   }

   public abstract void createControls(GuiParent var1, PlayerSelector var2);

   public abstract T parseSelector(GuiParent var1);

   public void onChanged(PlayerSelectorDialog gui, GuiControlChangedEvent event) {
   }

   static {
      REGISTRY.register("and", new GuiPlayerSelectorHandler.GuiPlayerSelectorHandlerMultiple<PlayerSelector.PlayerSelectorAnd>() {
         public PlayerSelector.PlayerSelectorAnd parseSelector(PlayerSelector[] selectors) {
            return new PlayerSelector.PlayerSelectorAnd(selectors);
         }
      });
      REGISTRY.register("or", new GuiPlayerSelectorHandler.GuiPlayerSelectorHandlerMultiple<PlayerSelector.PlayerSelectorOr>() {
         public PlayerSelector.PlayerSelectorOr parseSelector(PlayerSelector[] selectors) {
            return new PlayerSelector.PlayerSelectorOr(selectors);
         }
      });
      REGISTRY.register(
         "not",
         new GuiPlayerSelectorHandler<PlayerSelector.PlayerSelectorNot>() {
            @Override
            public void createControls(GuiParent gui, PlayerSelector selector) {
               gui.add(
                  new GuiPlayerSelectorButton(
                     gui, "not", selector instanceof PlayerSelector.PlayerSelectorNot select ? select.selector : new PlayerSelector.PlayerSelectorLevel(0)
                  )
               );
            }

            public PlayerSelector.PlayerSelectorNot parseSelector(GuiParent gui) {
               GuiPlayerSelectorButton button = gui.get("not");
               PlayerSelector selector = button.get();
               return selector != null ? new PlayerSelector.PlayerSelectorNot(selector) : null;
            }
         }
      );
      REGISTRY.register(
         "level",
         new GuiPlayerSelectorHandler<PlayerSelector.PlayerSelectorLevel>() {
            @Override
            public void createControls(GuiParent gui, PlayerSelector selector) {
               gui.add(
                  new GuiTextfield(gui, "content", selector instanceof PlayerSelector.PlayerSelectorLevel select ? select.permissionLevel + "" : "0")
                     .setNumbersOnly()
               );
            }

            public PlayerSelector.PlayerSelectorLevel parseSelector(GuiParent gui) {
               GuiTextfield text = gui.get("content");
               return new PlayerSelector.PlayerSelectorLevel(text.parseInteger());
            }
         }
      );
      REGISTRY.register(
         "mode",
         new GuiPlayerSelectorHandler<PlayerSelector.PlayerSelectorGamemode>() {
            @Override
            public void createControls(GuiParent gui, PlayerSelector selector) {
               gui.add(
                  new GuiStateButton<>(
                     gui,
                     "mode",
                     selector instanceof PlayerSelector.PlayerSelectorGamemode select ? select.type : GameType.SURVIVAL,
                     new TextMapBuilder<GameType>().addComponent(GameType.values(), x -> x.getShortDisplayName())
                  )
               );
            }

            public PlayerSelector.PlayerSelectorGamemode parseSelector(GuiParent gui) {
               GuiStateButton<GameType> mode = gui.get("mode");
               return new PlayerSelector.PlayerSelectorGamemode(mode.selected());
            }
         }
      );
      REGISTRY.register("selector", new GuiPlayerSelectorHandler<PlayerSelector.PlayerSelectorCommandSelector>() {
         @Override
         public void createControls(GuiParent gui, PlayerSelector selector) {
            gui.add(new GuiTextfield(gui, "content", selector instanceof PlayerSelector.PlayerSelectorCommandSelector select ? select.pattern : "@a[]"));
         }

         public PlayerSelector.PlayerSelectorCommandSelector parseSelector(GuiParent gui) {
            GuiTextfield text = gui.get("content");
            return text.getText().isEmpty() ? null : new PlayerSelector.PlayerSelectorCommandSelector(text.getText());
         }
      });
   }

   public abstract static class GuiPlayerSelectorHandlerMultiple<T extends PlayerSelector> extends GuiPlayerSelectorHandler<T> {
      public PlayerSelector[] getChildren(PlayerSelector selector) {
         if (selector instanceof PlayerSelector.PlayerSelectorAnd) {
            return ((PlayerSelector.PlayerSelectorAnd)selector).selectors;
         } else {
            return selector instanceof PlayerSelector.PlayerSelectorOr ? ((PlayerSelector.PlayerSelectorOr)selector).selectors : new PlayerSelector[]{selector};
         }
      }

      @Override
      public void createControls(GuiParent gui, PlayerSelector selector) {
         PlayerSelector[] selectors = this.getChildren(selector);
         List<GuiPlayerSelectorButton> buttons = new ArrayList<>();
         if (selectors != null) {
            for (int i = 0; i < selectors.length; i++) {
               buttons.add(new GuiPlayerSelectorButton(gui, i + "", selectors[i]));
            }
         }

         GuiListBoxBase<GuiPlayerSelectorButton> list = new GuiListBoxBase<>(gui, "list", true, buttons);
         gui.add(list.setExpandable());
         gui.add(
            new GuiButton(gui, "add", x -> list.addItem(new GuiPlayerSelectorButton(gui, "new", new PlayerSelector.PlayerSelectorLevel(0))))
               .setTranslate("gui.add")
         );
      }

      @Override
      public T parseSelector(GuiParent gui) {
         GuiListBoxBase<GuiPlayerSelectorButton> list = gui.get("list");
         PlayerSelector[] selectors = new PlayerSelector[list.size()];

         for (int i = 0; i < selectors.length; i++) {
            selectors[i] = list.getItem(i).get();
         }

         return selectors.length > 0 ? this.parseSelector(selectors) : null;
      }

      public abstract T parseSelector(PlayerSelector[] var1);
   }
}
