package me.fzzyhmstrs.fzzy_config.screen.widget

import kotlin.enums.EnumEntries
import me.fzzyhmstrs.fzzy_config.registry.ClientConfigRegistry
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomPressableWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier

public class ConfigScreenWidget private constructor(scope: String, position: me.fzzyhmstrs.fzzy_config.screen.widget.ConfigScreenWidget.Position) : CustomPressableWidget(
      0, 0, 20, 20, FcText.INSTANCE.EMPTY
   ) {
   private final val scope: String

   init {
      this.scope = scope
      this.setPosition(
         position.positionX(Minecraft.getInstance().getWindow().getGuiScaledWidth()),
         position.positionY(Minecraft.getInstance().getWindow().getGuiScaledHeight())
      )
   }

   private fun getTex(): Identifier {
      if (!this.active) {
         return TextureIds.INSTANCE.CONFIG_INACTIVE
      } else {
         return if (!this.isHovered && !this.isFocused()) TextureIds.INSTANCE.CONFIG else TextureIds.INSTANCE.CONFIG_HIGHLIGHTED
      }
   }

   public override fun renderCustom(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
      this.active = ClientConfigRegistry.INSTANCE.hasScreen$fzzy_config(this.scope)
      RenderUtil.INSTANCE.drawTex(context, this.getTex(), x, y, this.getWidth(), this.getHeight())
      this.setTooltip(
         if (this.active)
            Tooltip.create(TextureIds.INSTANCE.CONFIG_LANG as Component)
            else
            Tooltip.create(TextureIds.INSTANCE.CONFIG_INACTIVE_LANG as Component)
      )
   }

   protected open fun createNarrationMessage(): MutableComponent {
      val var10000: MutableComponent
      if (this.active) {
         var10000 = TextureIds.INSTANCE.CONFIG_LANG.copy()
      } else {
         var10000 = TextureIds.INSTANCE.CONFIG_INACTIVE_LANG.copy()
      }

      return var10000
   }

   public override fun onPress() {
      ClientConfigRegistry.INSTANCE.openScreen$fzzy_config(this.scope)
   }

   public companion object {
      @JvmOverloads
      public fun of(scope: String, x: Int = 0, y: Int = 0): ConfigScreenWidget {
         return ConfigScreenWidget(scope, ConfigScreenWidget.Position(ConfigScreenWidget.Position.Corner.ABSOLUTE, x, y), null)
      }

      @JvmOverloads
      public fun of(
         scope: String,
         corner: me.fzzyhmstrs.fzzy_config.screen.widget.ConfigScreenWidget.Position.Corner,
         xPadding: Int = 4,
         yPadding: Int = xPadding
      ): ConfigScreenWidget {
         return ConfigScreenWidget(scope, ConfigScreenWidget.Position(corner, xPadding, yPadding), null)
      }

      @JvmOverloads
      fun of(scope: java.lang.String, x: Int): ConfigScreenWidget {
         of$default(this, scope, x, 0, 4, null)
      }

      @JvmOverloads
      fun of(scope: java.lang.String): ConfigScreenWidget {
         of$default(this, scope, 0, 0, 6, null)
      }

      @JvmOverloads
      fun of(scope: java.lang.String, corner: ConfigScreenWidget.Position.Corner, xPadding: Int): ConfigScreenWidget {
         of$default(this, scope, corner, xPadding, 0, 8, null)
      }

      @JvmOverloads
      fun of(scope: java.lang.String, corner: ConfigScreenWidget.Position.Corner): ConfigScreenWidget {
         of$default(this, scope, corner, 0, 0, 12, null)
      }
   }

   public class Position(corner: me.fzzyhmstrs.fzzy_config.screen.widget.ConfigScreenWidget.Position.Corner, xOffset: Int, yOffset: Int) {
      private final val corner: me.fzzyhmstrs.fzzy_config.screen.widget.ConfigScreenWidget.Position.Corner
      private final val xOffset: Int
      private final val yOffset: Int

      init {
         this.corner = corner
         this.xOffset = xOffset
         this.yOffset = yOffset
      }

      public fun positionX(width: Int): Int {
         return this.corner.positionX(this.xOffset, width)
      }

      public fun positionY(height: Int): Int {
         return this.corner.positionY(this.yOffset, height)
      }

      public enum class Corner {
         TOP_LEFT,
         TOP_RIGHT,
         BOTTOM_LEFT,
         BOTTOM_RIGHT,
         ABSOLUTE;

         public abstract fun positionX(x: Int, width: Int): Int {
         }

         public abstract fun positionY(y: Int, height: Int): Int {
         }

         @JvmStatic
         fun getEntries(): EnumEntries<ConfigScreenWidget.Position.Corner> {
            $ENTRIES
         }

         // $VF: local visibility outside of methodSupplier
internal class ABSOLUTE : ConfigScreenWidget.Position.Corner {
            fun ABSOLUTE(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
               super(null)
            }

            public override fun positionX(x: Int, width: Int): Int {
               return x
            }

            public override fun positionY(y: Int, height: Int): Int {
               return y
            }
         }

         // $VF: local visibility outside of methodSupplier
internal class BOTTOM_LEFT : ConfigScreenWidget.Position.Corner {
            fun BOTTOM_LEFT(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
               super(null)
            }

            public override fun positionX(x: Int, width: Int): Int {
               return x
            }

            public override fun positionY(y: Int, height: Int): Int {
               return height - 20 - y
            }
         }

         // $VF: local visibility outside of methodSupplier
internal class BOTTOM_RIGHT : ConfigScreenWidget.Position.Corner {
            fun BOTTOM_RIGHT(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
               super(null)
            }

            public override fun positionX(x: Int, width: Int): Int {
               return width - 20 - x
            }

            public override fun positionY(y: Int, height: Int): Int {
               return height - 20 - y
            }
         }

         // $VF: local visibility outside of methodSupplier
internal class TOP_LEFT : ConfigScreenWidget.Position.Corner {
            fun TOP_LEFT(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
               super(null)
            }

            public override fun positionX(x: Int, width: Int): Int {
               return x
            }

            public override fun positionY(y: Int, height: Int): Int {
               return y
            }
         }

         // $VF: local visibility outside of methodSupplier
internal class TOP_RIGHT : ConfigScreenWidget.Position.Corner {
            fun TOP_RIGHT(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
               super(null)
            }

            public override fun positionX(x: Int, width: Int): Int {
               return width - 20 - x
            }

            public override fun positionY(y: Int, height: Int): Int {
               return y
            }
         }
      }
   }
}
