package me.fzzyhmstrs.fzzy_config.screen.context

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.screens.Screen

public data class Position(contextInput: ContextInput, mX: Int, mY: Int, x: Int, y: Int, width: Int, height: Int, screenWidth: Int, screenHeight: Int) {
   public final val contextInput: ContextInput
   public final val mX: Int
   public final val mY: Int
   public final val x: Int
   public final val y: Int
   public final val width: Int
   public final val height: Int
   public final val screenWidth: Int
   public final val screenHeight: Int

   init {
      this.contextInput = contextInput
      this.mX = mX
      this.mY = mY
      this.x = x
      this.y = y
      this.width = width
      this.height = height
      this.screenWidth = screenWidth
      this.screenHeight = screenHeight
   }

   public operator fun component1(): ContextInput {
      return this.contextInput
   }

   public operator fun component2(): Int {
      return this.mX
   }

   public operator fun component3(): Int {
      return this.mY
   }

   public operator fun component4(): Int {
      return this.x
   }

   public operator fun component5(): Int {
      return this.y
   }

   public operator fun component6(): Int {
      return this.width
   }

   public operator fun component7(): Int {
      return this.height
   }

   public operator fun component8(): Int {
      return this.screenWidth
   }

   public operator fun component9(): Int {
      return this.screenHeight
   }

   public fun copy(
      contextInput: ContextInput = this.contextInput,
      mX: Int = this.mX,
      mY: Int = this.mY,
      x: Int = this.x,
      y: Int = this.y,
      width: Int = this.width,
      height: Int = this.height,
      screenWidth: Int = this.screenWidth,
      screenHeight: Int = this.screenHeight
   ): Position {
      return Position(contextInput, mX, mY, x, y, width, height, screenWidth, screenHeight)
   }

   public override fun toString(): String {
      return "Position(contextInput=${this.contextInput}, mX=${this.mX}, mY=${this.mY}, x=${this.x}, y=${this.y}, width=${this.width}, height=${this.height}, screenWidth=${this.screenWidth}, screenHeight=${this.screenHeight})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        (
                                 (
                                          (
                                                   ((this.contextInput.hashCode() * 31 + Integer.hashCode(this.mX)) * 31 + Integer.hashCode(this.mY)) * 31
                                                      + Integer.hashCode(this.x)
                                                )
                                                * 31
                                             + Integer.hashCode(this.y)
                                       )
                                       * 31
                                    + Integer.hashCode(this.width)
                              )
                              * 31
                           + Integer.hashCode(this.height)
                     )
                     * 31
                  + Integer.hashCode(this.screenWidth)
            )
            * 31
         + Integer.hashCode(this.screenHeight)
      }

   public override operator fun equals(other: Any?): Boolean {
      label70@
      if (this === other) {
         return true
      } else {
         return other is Position
            && this.contextInput === (other as Position).contextInput
            && this.mX == (other as Position).mX
            && this.mY == (other as Position).mY
            && this.x == (other as Position).x
            && this.y == (other as Position).y
            && this.width == (other as Position).width
            && this.height == (other as Position).height
            && this.screenWidth == (other as Position).screenWidth
            && this.screenHeight == (other as Position).screenHeight
         }
   }

   public companion object {
      public fun fromWidget(widget: LayoutElement, contextInput: ContextInput = ContextInput.KEYBOARD): Position {
         val var10000: Minecraft = Minecraft.getInstance()
         val var10003: Int = (int)(var10000.mouseHandler.xpos() * var10000.getWindow().getGuiScaledWidth() / var10000.getWindow().getScreenWidth())
         val var10004: Int = (int)(var10000.mouseHandler.ypos() * var10000.getWindow().getGuiScaledHeight() / var10000.getWindow().getScreenHeight())
         val var10005: Int = widget.getX()
         val var10006: Int = widget.getY()
         val var10007: Int = widget.getWidth()
         val var10008: Int = widget.getHeight()
         val var10009: Screen = Minecraft.getInstance().gui.screen()
         val var8: Int = if (var10009 != null) var10009.width else widget.getWidth()
         val var10010: Screen = Minecraft.getInstance().gui.screen()
         return Position(
            contextInput, var10003, var10004, var10005, var10006, var10007, var10008, var8, if (var10010 != null) var10010.height else widget.getHeight()
         )
      }
   }
}
