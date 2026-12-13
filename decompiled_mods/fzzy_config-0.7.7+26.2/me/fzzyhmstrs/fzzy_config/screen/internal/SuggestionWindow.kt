package me.fzzyhmstrs.fzzy_config.screen.internal

import com.google.common.collect.Lists
import com.mojang.brigadier.Message
import com.mojang.brigadier.suggestion.Suggestion
import com.mojang.brigadier.suggestion.Suggestions
import java.util.ArrayList
import java.util.Locale
import java.util.function.Consumer
import kotlin.internal.ProgressionUtilKt
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.util.Mth

public class SuggestionWindow(suggestions: List<Suggestion>,
   x: Int,
   y: Int,
   w: Int,
   h: Int,
   up: Boolean,
   applier: Consumer<String>,
   closer: Consumer<SuggestionWindow>
) {
   private final val suggestions: List<Suggestion>
   private final val x: Int
   private final val y: Int
   private final val w: Int
   private final val h: Int
   private final val up: Boolean
   private final val applier: Consumer<String>
   private final val closer: Consumer<SuggestionWindow>
   private final var selection: Int
   private final var lastNarrationIndex: Int
   private final val suggestionSize: Int
   private final var index: Int

   init {
      this.suggestions = suggestions
      this.x = x
      this.y = y
      this.w = w
      this.h = h
      this.up = up
      this.applier = applier
      this.closer = closer
      this.selection = -1
      this.lastNarrationIndex = -1
      this.suggestionSize = this.h / 12
   }

   public fun render(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
      context.pose().pushMatrix()
      context.pose().translate(0.0F, 0.0F)
      context.fill(this.x, this.y - 1, this.x + this.w, this.y + this.h + 1, -805306368)
      if (this.index > 0) {
         if (!this.up) {
            var l: Int = 0
            val var7: Int = ProgressionUtilKt.getProgressionLastElement(0, this.w, 2)
            if (0 <= var7) {
               while (true) {
                  context.fill(this.x + l, this.y - 1, this.x + l + 1, this.y, -1)
                  if (l == var7) {
                     break
                  }

                  l += 2
               }
            }
         } else {
            var var12: Int = 0
            val var16: Int = ProgressionUtilKt.getProgressionLastElement(0, this.w, 2)
            if (0 <= var16) {
               while (true) {
                  context.fill(this.x + var12, this.y + this.h, this.x + var12 + 1, this.y + this.h + 1, -1)
                  if (var12 == var16) {
                     break
                  }

                  var12 += 2
               }
            }
         }
      }

      if (this.suggestions.size() > this.suggestionSize + this.index) {
         if (!this.up) {
            var var13: Int = 0
            val var17: Int = ProgressionUtilKt.getProgressionLastElement(0, this.w, 2)
            if (0 <= var17) {
               while (true) {
                  context.fill(this.x + var13, this.y + this.h, this.x + var13 + 1, this.y + this.h + 1, -1)
                  if (var13 == var17) {
                     break
                  }

                  var13 += 2
               }
            }
         } else {
            var var14: Int = 0
            val var18: Int = ProgressionUtilKt.getProgressionLastElement(0, this.w, 2)
            if (0 <= var18) {
               while (true) {
                  context.fill(this.x + var14, this.y - 1, this.x + var14 + 1, this.y, -1)
                  if (var14 == var18) {
                     break
                  }

                  var14 += 2
               }
            }
         }
      }

      var var11: Int = if (this.up) this.y + this.h - 10 else this.y + 2
      var var15: Int = this.index

      for (var19 in this.index + this.suggestionSize..var15) {
         if (mouseX > this.x && mouseX < this.x + this.w && mouseY > var11 - 2 && mouseY < var11 + 10) {
            this.select(var15)
         }

         context.text(Minecraft.getInstance().font, this.suggestions.get(var15).getText(), this.x + 1, var11, if (this.selection == var15) -256 else -5592406)
         var11 += if (this.up) -12 else 12
      }

      context.pose().popMatrix()
   }

   public fun mouseClicked(mouseX: Int, mouseY: Int, button: Int): Boolean {
      if (button != 0) {
         return false
      } else if (mouseX >= this.x && mouseX <= this.x + this.w && mouseY >= this.y && mouseY <= this.y + this.h) {
         var testY: Int = if (this.up) this.y + this.h - 12 else this.y
         var l: Int = this.index

         for (var6 in this.index + this.suggestionSize..l) {
            if (mouseX > this.x && mouseX < this.x + this.w && mouseY > testY && mouseY < testY + 12) {
               this.applier.accept(this.suggestions.get(l).getText())
               this.closer.accept(this)
               return true
            }

            testY += if (this.up) -12 else 12
         }

         return false
      } else {
         return false
      }
   }

   public fun mouseScrolled(mouseX: Int, mouseY: Int, amount: Double): Boolean {
      if (mouseX >= this.x && mouseX <= this.x + this.w && mouseY >= this.y && mouseY <= this.y + this.h) {
         this.index = Mth.clamp(
            this.index + (if (this.up) (if (amount < 0.0) -1 else 1) else (if (amount < 0.0) 1 else -1)),
            0,
            Math.max(this.suggestions.size() - this.suggestionSize, 0)
         )
         return true
      } else {
         return false
      }
   }

   public fun isMouseOver(mouseX: Int, mouseY: Int): Boolean {
      return mouseX >= this.x && mouseX <= this.x + this.w && mouseY >= this.y && mouseY <= this.y + this.h
   }

   public fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
      when (keyCode) {
         256 -> {
            this.closer.accept(this)
            return true
         }
         257, 258, 335 -> {
            val var10000: Boolean
            if (this.selection != -1) {
               this.applier.accept(this.suggestions.get(this.selection).getText())
               this.closer.accept(this)
               var10000 = true
            } else {
               var10000 = false
            }

            return var10000
         }
         264 -> {
            val var5: Int = if (this.up) -1 else 1
            if (this.selection == -1) {
               this.selection = if (this.up) CollectionsKt.getLastIndex(this.suggestions) + 1 else -1
            }

            this.select(Mth.clamp(this.selection + var5, 0, CollectionsKt.getLastIndex(this.suggestions)))
            if (this.selection < this.index) {
               this.index = this.selection
            }

            if (this.selection > this.index + this.suggestionSize - 1) {
               this.index++
            }

            return true
         }
         265 -> {
            val d: Int = if (this.up) 1 else -1
            if (this.selection == -1) {
               this.selection = if (this.up) -1 else CollectionsKt.getLastIndex(this.suggestions) + 1
            }

            this.select(Mth.clamp(this.selection + d, 0, CollectionsKt.getLastIndex(this.suggestions)))
            if (this.selection < this.index) {
               this.index = this.selection
            }

            if (this.selection > this.index + this.suggestionSize - 1) {
               this.index++
            }

            return true
         }
         else -> return false
      }
   }

   private fun select(i: Int) {
      this.selection = i
      if (this.lastNarrationIndex != this.selection) {
         Minecraft.getInstance().getNarrator().saySystemChatQueued(this.getNarration())
      }
   }

   private fun getNarration(): Component {
      this.lastNarrationIndex = this.selection
      val suggestion: Suggestion = this.suggestions.get(this.selection)
      val message: Message = suggestion.getTooltip()
      val var10000: Component
      if (message != null) {
         val var3: MutableComponent = Component.translatable(
            "narration.suggestion.tooltip", arrayOf(this.selection + 1, this.suggestions.size(), suggestion.getText(), Component.translationArg(message))
         )
         var10000 = var3 as Component
      } else {
         val var6: MutableComponent = Component.translatable("narration.suggestion", arrayOf(this.selection + 1, this.suggestions.size(), suggestion.getText()))
         var10000 = var6 as Component
      }

      return var10000
   }

   public companion object {
      public fun createSuggestionWindow(
         windowX: Int,
         windowY: Int,
         suggestions: Suggestions,
         text: String,
         cursor: Int,
         applier: Consumer<String>,
         closer: Consumer<SuggestionWindow>
      ): SuggestionWindow {
         var w: Int = 0

         for (sHeight in suggestions.getList()) {
            w = Math.max(w, Minecraft.getInstance().font.width(sHeight.getText()))
         }

         var var10000: Screen = Minecraft.getInstance().gui.screen()
         val var16: Int = if (var10000 != null) var10000.width else Integer.MAX_VALUE
         var10000 = Minecraft.getInstance().gui.screen()
         val var17: Int = if (var10000 != null) var10000.height else Integer.MAX_VALUE
         val x: Int = Math.max(Math.min(windowX, var16 - w), 0)
         var h: Int = Math.min(suggestions.getList().size() * 12, 120)
         val var18: Boolean
         val var20: Int
         if (windowY >= var17 - (windowY + 20)) {
            var18 = true

            while (windowY - h < 0) {
               h -= 12
            }

            var20 = windowY - h
         } else {
            var18 = false

            while (windowY + 20 + h > var17) {
               h -= 12
            }

            var20 = windowY + 20
         }

         return SuggestionWindow(this.sortSuggestions(suggestions, text, cursor), x, var20, w, h, var18, applier, closer)
      }

      private fun sortSuggestions(suggestions: Suggestions, text: String, cursor: Int): List<Suggestion> {
         var var10000: java.lang.String
         if (text.length() > 0) {
            var10000 = text.substring(0, cursor)
         } else {
            var10000 = text
         }

         var10000 = var10000.toLowerCase(Locale.ROOT)
         val string: java.lang.String = var10000
         val var10: ArrayList = Lists.newArrayList()
         val list: ArrayList = var10
         val var11: ArrayList = Lists.newArrayList()
         val list2: ArrayList = var11

         for (suggestion in suggestions.getList()) {
            var10000 = suggestion.getText()
            if (!StringsKt.startsWith$default(var10000, string, false, 2, null)) {
               var10000 = suggestion.getText()
               if (!StringsKt.startsWith$default(var10000, "minecraft:$string", false, 2, null)) {
                  list2.add(suggestion)
                  continue
               }
            }

            list.add(suggestion)
         }

         list.addAll(list2)
         return list
      }
   }
}
