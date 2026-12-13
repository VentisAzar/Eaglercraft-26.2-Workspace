package me.fzzyhmstrs.fzzy_config.screen.widget.custom

import java.util.ArrayList
import java.util.Arrays
import me.fzzyhmstrs.fzzy_config.config.ConfigAction
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ActiveTextCollector
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.TextAlignment
import net.minecraft.client.gui.ActiveTextCollector.ClickableStyleFinder
import net.minecraft.locale.Language
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.Style
import net.minecraft.util.FormattedCharSequence
import net.minecraft.util.SingleKeyCache
import net.minecraft.util.Util

public class CustomMultilineTextWidget @JvmOverloads  public constructor(message: Component,
      lineHeight: Int = 9,
      topPadding: Int = 0,
      bottomPadding: Int = topPadding,
      leftPadding: Int = 0,
      rightPadding: Int = 0
   )
   : CustomTextWidget {
   private final val lineHeight: Int
   private final val topPadding: Int
   private final val bottomPadding: Int
   private final val leftPadding: Int
   private final val rightPadding: Int
   private final val cache: SingleKeyCache<
      me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.Key,
      me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.MultilineText
   >
   private final var alignRight: Boolean

   init {
      val var10006: Font = Minecraft.getInstance().font
      super(0, 0, 50, 0, message, var10006)
      this.lineHeight = lineHeight
      this.topPadding = topPadding
      this.bottomPadding = bottomPadding
      this.leftPadding = leftPadding
      this.rightPadding = rightPadding
      val var10001: SingleKeyCache = Util.singleKeyCache({ var1: CustomMultilineTextWidget.Key ->
         val var10000: CustomMultilineTextWidget.MultilineText.Companion = CustomMultilineTextWidget.MultilineText.Companion
         val var10001: Font = `this$0`.getFont()
         val var10002: Component = `this$0`.getMessage()
         var10000.create(var10001, var10002, `this$0`.width)
      })
      this.cache = var10001
   }

   public override fun visitLines(textConsumer: ActiveTextCollector) {
      val var10000: Any = this.cache.getValue(this.getKey(this.width - this.leftPadding - this.rightPadding))
      (var10000 as CustomMultilineTextWidget.MultilineText)
         .draw(
            if (this.alignRight) TextAlignment.RIGHT else TextAlignment.LEFT,
            this.width - this.leftPadding - this.rightPadding,
            this.getX() + this.leftPadding,
            this.getY() + this.topPadding,
            this.lineHeight,
            textConsumer
         )
      }

   public open fun getHeight(): Int {
      val var10000: Any = this.cache.getValue(this.getKey(this.width - this.leftPadding - this.rightPadding))
      return (var10000 as CustomMultilineTextWidget.MultilineText).count() * this.lineHeight + this.topPadding + this.bottomPadding
   }

   public open fun setHeight(height: Int) {
   }

   public fun alignRight(): CustomMultilineTextWidget {
      this.alignRight = true
      return this
   }

   public fun maxWidthNeeded(): Int {
      val var10000: Any = this.cache.getValue(this.getKey(this.width - this.leftPadding - this.rightPadding))
      return (var10000 as CustomMultilineTextWidget.MultilineText).maxWidth
   }

   private fun getKey(width: Int): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.Key {
      val var10002: Component = this.message
      return CustomMultilineTextWidget.Key(var10002, width)
   }

   public override fun onPress(event: MouseEvent): Boolean {
      val clickHandler: ClickableStyleFinder = ClickableStyleFinder(this.getFont(), (int)event.x(), (int)event.y())
      this.visitLines(clickHandler as ActiveTextCollector)
      val style: Style = clickHandler.result()
      label16@
      if (style != null && style.getClickEvent() != null) {
         val var10000: ClickEvent = style.getClickEvent()
         return var10000 != null && ConfigAction.Companion.handleClickEvent$fzzy_config(var10000)
      } else {
         return false
      }
   }

   @JvmOverloads
   fun CustomMultilineTextWidget(message: Component, lineHeight: Int, topPadding: Int, bottomPadding: Int, leftPadding: Int) {
      this(message, lineHeight, topPadding, bottomPadding, leftPadding, 0, 32, null)
   }

   @JvmOverloads
   fun CustomMultilineTextWidget(message: Component, lineHeight: Int, topPadding: Int, bottomPadding: Int) {
      this(message, lineHeight, topPadding, bottomPadding, 0, 0, 48, null)
   }

   @JvmOverloads
   fun CustomMultilineTextWidget(message: Component, lineHeight: Int, topPadding: Int) {
      this(message, lineHeight, topPadding, 0, 0, 0, 56, null)
   }

   @JvmOverloads
   fun CustomMultilineTextWidget(message: Component, lineHeight: Int) {
      this(message, lineHeight, 0, 0, 0, 0, 60, null)
   }

   @JvmOverloads
   fun CustomMultilineTextWidget(message: Component) {
      this(message, 0, 0, 0, 0, 0, 62, null)
   }

   private data class Key(message: Component, width: Int) {
      public final val message: Component
      public final val width: Int

      init {
         this.message = message
         this.width = width
      }

      public operator fun component1(): Component {
         return this.message
      }

      public operator fun component2(): Int {
         return this.width
      }

      public fun copy(message: Component = this.message, width: Int = this.width): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.Key {
         return CustomMultilineTextWidget.Key(message, width)
      }

      public override fun toString(): String {
         return "Key(message=${this.message}, width=${this.width})"
      }

      public override fun hashCode(): Int {
         return this.message.hashCode() * 31 + Integer.hashCode(this.width)
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is CustomMultilineTextWidget.Key
               && this.message == (other as CustomMultilineTextWidget.Key).message
               && this.width == (other as CustomMultilineTextWidget.Key).width
            }
      }
   }

   public interface MultilineText {
      @JvmStatic
      CustomMultilineTextWidget.MultilineText.Companion Companion = CustomMultilineTextWidget.MultilineText.Companion.$$INSTANCE;

      public abstract fun draw(alignment: TextAlignment, width: Int, x: Int, y: Int, lineHeight: Int, consumer: ActiveTextCollector) {
      }

      public abstract fun count(): Int {
      }

      public val maxWidth: Int

      public companion object {
         public final val EMPTY: me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.MultilineText =
            object : me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.MultilineText {
               public override fun draw(alignment: TextAlignment, width: Int, x: Int, y: Int, lineHeight: Int, consumer: ActiveTextCollector) {
               }

               public override fun count(): Int {
                  return 0
               }

               public open val maxWidth: Int
                  public open get() {
                     return 0
                  }

            } as CustomMultilineTextWidget.MultilineText

         public fun create(renderer: Font, vararg texts: Component): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.MultilineText {
            return this.create(renderer, Integer.MAX_VALUE, Integer.MAX_VALUE, Arrays.copyOf(texts, texts.length))
         }

         public fun create(renderer: Font, maxWidth: Int, vararg texts: Component): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.MultilineText {
            return this.create(renderer, maxWidth, Integer.MAX_VALUE, Arrays.copyOf(texts, texts.length))
         }

         public fun create(renderer: Font, text: Component, maxWidth: Int): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.MultilineText {
            return this.create(renderer, maxWidth, Integer.MAX_VALUE, text)
         }

         public fun create(renderer: Font, maxWidth: Int, maxLines: Int, vararg texts: Component): me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.MultilineText {
            return if (texts.length == 0)
               EMPTY
               else
               object : me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.MultilineText {
                  private final var lines: List<me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.MultilineText.Line> =
                     CollectionsKt.emptyList()
                     private final var language: Language?

                  private fun getLines(): List<me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomMultilineTextWidget.MultilineText.Line> {
                     val var10000: Language = Language.getInstance()
                     if (var10000 === this.language) {
                        return this.lines
                     } else {
                        this.language = var10000
                        val list: java.util.List = ArrayList()

                        for (text in texts) {
                           val var10001: java.util.List = renderer.split(text as FormattedText, maxWidth)
                           list.addAll(var10001)
                        }

                        val var7: java.util.Iterator = list.subList(0, Math.min(list.size(), maxLines)).iterator()
                        val var8: java.util.List = ArrayList()

                        while (var7.hasNext()) {
                           val var9: FormattedCharSequence = var7.next() as FormattedCharSequence
                           var8.add(CustomMultilineTextWidget.MultilineText.Line(var9, renderer.width(var9)))
                        }

                        this.lines = var8
                        return this.lines
                     }
                  }

                  public override fun draw(alignment: TextAlignment, width: Int, x: Int, y: Int, lineHeight: Int, consumer: ActiveTextCollector) {
                     var i: Int = y

                     for (line in this.getLines()) {
                        if (alignment === TextAlignment.RIGHT) {
                           consumer.accept(alignment, x + width, i, line.text())
                        } else {
                           consumer.accept(alignment, x, i, line.text())
                        }

                        i += lineHeight
                     }
                  }

                  public override fun count(): Int {
                     return this.getLines().size()
                  }

                  public open val maxWidth: Int
                     public open get() {
                        return Math.min(maxWidth, this.getLines().stream().mapToInt({ p0: Any ->
                           (`$tmp0`(p0) as java.lang.Number).intValue()
                        }).max().orElse(0))
                     }

               }
            }
      }

      public class Line(text: FormattedCharSequence, width: Int) {
         public final val text: FormattedCharSequence
         public final val width: Int

         init {
            this.text = text
            this.width = width
         }

         public fun text(): FormattedCharSequence {
            return this.text
         }

         public fun width(): Int {
            return this.width
         }
      }
   }
}
