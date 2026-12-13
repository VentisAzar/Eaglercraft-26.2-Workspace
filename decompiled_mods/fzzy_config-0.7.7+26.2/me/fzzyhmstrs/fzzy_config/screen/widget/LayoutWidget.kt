package me.fzzyhmstrs.fzzy_config.screen.widget

import java.util.ArrayDeque
import java.util.Arrays
import java.util.Deque
import java.util.LinkedHashMap
import java.util.Map.Entry
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier
import java.util.function.UnaryOperator
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.util.function.ConstSupplier
import me.fzzyhmstrs.fzzy_config.util.function.SuppliedFunctionSupplier
import me.fzzyhmstrs.fzzy_config.util.pos.AbsPos
import me.fzzyhmstrs.fzzy_config.util.pos.DualSuppliedPos
import me.fzzyhmstrs.fzzy_config.util.pos.ImmutableOffsetSuppliedPos
import me.fzzyhmstrs.fzzy_config.util.pos.Pos
import me.fzzyhmstrs.fzzy_config.util.pos.RelPos
import me.fzzyhmstrs.fzzy_config.util.pos.SuppliedPos
import net.minecraft.client.gui.components.AbstractSelectionList
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarratableEntry
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nLayoutWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 LayoutWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/LayoutWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,1462:1\n1#2:1463\n31#3:1464\n*S KotlinDebug\n*F\n+ 1 LayoutWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/LayoutWidget\n*L\n254#1:1464\n*E\n"])
public class LayoutWidget @Deprecated(message = "Use the builder pattern. Constructor removed by 0.8.0") @JvmOverloads  public constructor(x: Pos = AbsPos(0) as Pos,
      y: Pos = AbsPos(0) as Pos,
      paddingW: Int = 8,
      paddingH: Int = paddingW,
      spacingW: Int = 4,
      spacingH: Int = spacingW
   ) :
   net.minecraft.client.gui.layouts.LayoutElement,
   Scalable {
   private final var x: Pos
   private final var y: Pos
   private final val paddingW: Int
   private final val paddingH: Int
   private final var width: Int
   private final var height: Int
   private final var manualWidth: Int
   private final var manualHeight: Int
   private final val xPos: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.MutableReferencePos
   private final val yPos: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.MutableReferencePos
   private final val wPos: ImmutableOffsetSuppliedPos
   private final val hPos: ImmutableOffsetSuppliedPos
   private final val sets: Deque<me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet>
   private final val elements: MutableMap<String, me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PositionedElement<*>>
   private final var lastEl: String

   init {
      this.x = x
      this.y = y
      this.paddingW = paddingW
      this.paddingH = paddingH
      this.manualWidth = -1
      this.manualHeight = -1
      this.xPos = LayoutWidget.MutableReferencePos(this.x, this.paddingW)
      this.yPos = LayoutWidget.MutableReferencePos(this.y, this.paddingH)
      this.wPos = ImmutableOffsetSuppliedPos(this.xPos, -(2 * this.paddingW), { 
         `this$0`.width
      })
      this.hPos = ImmutableOffsetSuppliedPos(this.yPos, -(2 * this.paddingH), { 
         `this$0`.height
      })
      val var7: ArrayDeque = ArrayDeque(1)
      var7.add(LayoutWidget.PosSet(this.xPos, this.yPos, this.wPos, this.hPos, spacingW, spacingH))
      this.sets = var7
      this.elements = LinkedHashMap<>()
      this.lastEl = ""
   }

   public fun getElement(name: String): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement? {
      var var10000: LayoutWidget.LayoutElement = this.elements.get(name)
      if (var10000 != null) {
         var10000 = var10000
      } else {
         val var2: java.util.Iterator = this.elements.values().iterator()

         while (true) {
            if (!var2.hasNext()) {
               var10000 = null
               break
            }

            val `$this$nullCast$iv`: Any = (var2.next() as LayoutWidget.PositionedElement).element
            var var9: Any = `$this$nullCast$iv`
            if (`$this$nullCast$iv` !is LayoutWidget) {
               var9 = null
            }

            val var7: LayoutWidget.LayoutElement = if (var9 as LayoutWidget != null) (var9 as LayoutWidget).getElement(name) else null
            if (var7 != null) {
               var10000 = var7
               break
            }
         }
      }

      return var10000
   }

   public fun isEmpty(): Boolean {
      return this.elements.isEmpty()
   }

   public fun getGeneralVerticalPadding(): Int {
      return this.paddingH
   }

   public fun getGeneralHorizontalPadding(): Int {
      return this.paddingW
   }

   public fun getGeneralVerticalSpacing(): Int {
      return (this.sets.peekLast() as LayoutWidget.PosSet).spacingH
   }

   public fun getGeneralHorizontalSpacing(): Int {
      return (this.sets.peekLast() as LayoutWidget.PosSet).spacingW
   }

   private fun updateElementWidths(delta: Int) {
      val var2: java.util.Iterator = this.elements.entrySet().iterator()

      while (var2.hasNext()) {
         ((var2.next() as Entry).getValue() as LayoutWidget.PositionedElement).updateWidth(delta)
      }
   }

   internal fun updateElements() {
      val var1: java.util.Iterator = this.elements.entrySet().iterator()

      while (var1.hasNext()) {
         ((var1.next() as Entry).getValue() as LayoutWidget.PositionedElement).update()
      }
   }

   private fun updateWidth(newWidth: Int) {
      this.width = newWidth
   }

   private fun updateHeight(newHeight: Int) {
      this.height = newHeight
   }

   public fun setPos(x: Pos, y: Pos): LayoutWidget {
      this.x = RelPos(x, 0, 2, null)
      this.y = RelPos(y, 0, 2, null)
      this.xPos.parent = this.x
      this.yPos.parent = this.y
      this.updateElements$fzzy_config()
      return this
   }

   public fun buildRelativeXPos(xOffsetFunction: Function<LayoutWidget, Int>): Pos {
      return DualSuppliedPos({ 
         `this$0`.x.get()
      }, SuppliedFunctionSupplier<>(ConstSupplier<>(this), xOffsetFunction) as Supplier<Integer>)
   }

   public fun buildRelativeYPos(yOffsetFunction: Function<LayoutWidget, Int>): Pos {
      return DualSuppliedPos({ 
         `this$0`.y.get()
      }, SuppliedFunctionSupplier<>(ConstSupplier<>(this), yOffsetFunction) as Supplier<Integer>)
   }

   public open fun setX(x: Int) {
      this.x = AbsPos(x)
      this.xPos.parent = this.x
      this.updateElements$fzzy_config()
   }

   public open fun setY(y: Int) {
      this.y = AbsPos(y)
      this.yPos.parent = this.y
      this.updateElements$fzzy_config()
   }

   public open fun setPosition(x: Int, y: Int) {
      this.x = AbsPos(x)
      this.y = AbsPos(y)
      this.xPos.parent = this.x
      this.yPos.parent = this.y
      this.updateElements$fzzy_config()
   }

   public open fun getX(): Int {
      return this.x.get()
   }

   public open fun getY(): Int {
      return this.y.get()
   }

   public open fun getWidth(): Int {
      return if (this.manualWidth != -1) this.manualWidth else this.width
   }

   public open fun getHeight(): Int {
      return if (this.manualHeight != -1) this.manualHeight else this.height
   }

   public override fun setWidth(width: Int) {
      val bl: Boolean = this.manualWidth != width
      val oldWidth: Int = if (this.manualWidth != width && this.width != 0) this.getWidth() else width
      this.manualWidth = width
      if (bl) {
         this.updateElementWidths(width - oldWidth)
         this.width = width
         this.compute(true)
      }
   }

   internal fun setWidthQuiet(width: Int) {
      this.manualWidth = width
   }

   public override fun setHeight(height: Int) {
      val bl: Boolean = this.manualHeight != height
      this.manualHeight = height
      if (bl) {
         this.height = height
         compute$default(this, false, 1, null)
      }
   }

   internal fun setHeightQuiet(height: Int) {
      this.manualHeight = height
   }

   public fun setDimensions(width: Int, height: Int) {
      val bl1: Boolean = this.manualWidth != width
      val oldWidth: Int = if (this.manualWidth != width && this.width != 0) this.getWidth() else width
      val bl2: Boolean = this.manualHeight != height
      this.manualWidth = width
      this.manualHeight = height
      if (bl1) {
         this.updateElementWidths(width - oldWidth)
         this.width = width
      }

      if (bl2) {
         this.height = height
      }

      if (bl1 || bl2) {
         compute$default(this, false, 1, null)
      }
   }

   @Deprecated(message = "Use the builder pattern. Scheduled for removal 0.8.0")
   public fun clampWidth(width: Int): LayoutWidget {
      val bl: Boolean = this.manualWidth != width
      val oldWidth: Int = if (this.manualWidth != width && this.width != 0) this.getWidth() else width
      this.manualWidth = width
      if (!this.elements.isEmpty() && bl) {
         this.updateElementWidths(width - oldWidth)
         this.width = width
         compute$default(this, false, 1, null)
      }

      return this
   }

   @Deprecated(message = "Use the builder pattern. Scheduled for removal 0.8.0")
   public fun clampHeight(height: Int): LayoutWidget {
      val bl: Boolean = this.manualHeight != height
      this.manualHeight = height
      if (!this.elements.isEmpty() && bl) {
         this.height = height
         compute$default(this, false, 1, null)
      }

      return this
   }

   @Internal
   public open fun visitWidgets(consumer: Consumer<AbstractWidget>) {
      val var2: java.util.Iterator = this.elements.entrySet().iterator()

      while (var2.hasNext()) {
         ((var2.next() as Entry).getValue() as LayoutWidget.PositionedElement).element.visitWidgets(consumer)
      }
   }

   public fun categorize(
      children: MutableList<GuiEventListener>,
      drawables: MutableList<Renderable>,
      selectables: MutableList<NarratableEntry>,
      other: Consumer<net.minecraft.client.gui.layouts.LayoutElement> = { var0: net.minecraft.client.gui.layouts.LayoutElement ->
         }
   ) {
      val var5: java.util.Iterator = this.elements.entrySet().iterator()

      while (var5.hasNext()) {
         val posEl: LayoutWidget.PositionedElement = (var5.next() as Entry).getValue() as LayoutWidget.PositionedElement
         if (posEl.element is LayoutWidget) {
            (posEl.element as LayoutWidget).categorize(children, drawables, selectables, other)
            other.accept(posEl.element)
         } else {
            if (posEl.element is GuiEventListener) {
               children.add(posEl.element)
            }

            if (posEl.element is Renderable) {
               drawables.add(posEl.element)
            }

            if (posEl.element is NarratableEntry) {
               selectables.add(posEl.element)
            }

            other.accept(posEl.element)
         }
      }
   }

   private fun <E : net.minecraft.client.gui.layouts.LayoutElement> createPositionedElement(
      set: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
      el: E,
      parent: String,
      positions: Array<out me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position>
   ): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PositionedElement<E> {
      val parentEl: LayoutWidget.PositionedElement = this.elements.get(parent)
      if (parentEl == null) {
         var var13: Pos = RelPos(set.xPos, 0, 2, null)
         var var14: Pos = RelPos(set.yPos, 0, 2, null)
         var var15: LayoutWidget.PositionGlobalAlignment = LayoutWidget.PositionGlobalAlignment.ALIGN_CENTER

         for (var18 in positions) {
            if (var18 is LayoutWidget.PositionAlignment) {
               val var19: Pair = (var18 as LayoutWidget.PositionAlignment).positionInitial(el, set, var13, var14)
               var13 = var19.getFirst() as Pos
               var14 = var19.getSecond() as Pos
               if (var18 is LayoutWidget.PositionGlobalAlignment) {
                  var15 = var18 as LayoutWidget.PositionGlobalAlignment
               }
            }
         }

         return (LayoutWidget.PositionedElement<E>)LayoutWidget.PositionedElement<>(el, set, var13, var14, var15)
      } else {
         var newX: Pos = RelPos(set.xPos, set.spacingW)
         var newY: Pos = RelPos(set.yPos, set.spacingH)
         var alignment: LayoutWidget.PositionGlobalAlignment = parentEl.alignment

         for (pos in positions) {
            val pair: Pair = pos.position(parentEl, el, set, newX, newY)
            newX = pair.getFirst() as Pos
            newY = pair.getSecond() as Pos
            if (pos is LayoutWidget.PositionGlobalAlignment) {
               alignment = pos as LayoutWidget.PositionGlobalAlignment
            }
         }

         return (LayoutWidget.PositionedElement<E>)LayoutWidget.PositionedElement<>(el, set, newX, newY, alignment)
      }
   }

   public fun pushSpacing(w: UnaryOperator<Int>, h: UnaryOperator<Int>): LayoutWidget {
      val prev: LayoutWidget.PosSet = this.sets.peek()
      val var10000: Deque = this.sets
      val var10006: Any = w.apply(prev.spacingW)
      val var4: Int = (var10006 as java.lang.Number).intValue()
      val var10007: Any = h.apply(prev.spacingH)
      var10000.push(LayoutWidget.PosSet.copy$default(prev, null, null, null, null, var4, (var10007 as java.lang.Number).intValue(), 15, null))
      return this
   }

   public fun popSpacing(): LayoutWidget {
      if (this.sets.size() > 1) {
         this.sets.pop()
      }

      return this
   }

   public fun lastElement(): String {
      return this.lastEl
   }

   public fun <E : net.minecraft.client.gui.layouts.LayoutElement> add(
      id: String,
      element: E,
      parent: String,
      vararg positions: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position
   ): LayoutWidget {
      val var10001: Any = this.sets.peek()
      this.elements.put(id, this.createPositionedElement(var10001 as LayoutWidget.PosSet, element, parent, positions))
      this.lastEl = id
      return this
   }

   public fun <E : net.minecraft.client.gui.layouts.LayoutElement> add(
      id: String,
      element: E,
      vararg positions: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position
   ): LayoutWidget {
      return this.add(id, element, this.lastEl, Arrays.copyOf(positions, positions.length))
   }

   public fun update() {
      this.updateElements$fzzy_config()
   }

   private fun attemptRecomputeDims(debug: Boolean = false) {
      if (this.manualHeight > 0 && this.manualWidth > 0) {
         this.updateWidth(this.manualWidth)
         this.updateHeight(this.manualHeight)
      } else {
         if (this.manualWidth <= 0) {
            var maxH: Int = Integer.MAX_VALUE
            var maxW: Int = Integer.MIN_VALUE
            var var4: java.util.Iterator = this.elements.entrySet().iterator()

            while (var4.hasNext()) {
               maxH = ((var4.next() as Entry).getValue() as LayoutWidget.PositionedElement).provideMinW(maxH, this.paddingW)
            }

            var4 = this.elements.entrySet().iterator()

            while (var4.hasNext()) {
               maxW = ((var4.next() as Entry).getValue() as LayoutWidget.PositionedElement).provideMaxW(maxW, maxH, this.paddingW)
            }

            var4 = this.elements.entrySet().iterator()

            while (var4.hasNext()) {
               maxW = Math.max(maxW, ((var4.next() as Entry).getValue() as LayoutWidget.PositionedElement).provideContentW())
            }

            this.updateWidth(maxW + this.paddingW * 2)
         } else {
            this.updateWidth(this.manualWidth)
         }

         if (this.manualHeight <= 0) {
            var var7: Int = Integer.MIN_VALUE
            val var11: java.util.Iterator = this.elements.entrySet().iterator()

            while (var11.hasNext()) {
               var7 = Math.max(((var11.next() as Entry).getValue() as LayoutWidget.PositionedElement).getBottom(), var7)
            }

            this.updateHeight(var7 + this.paddingH - this.y.get())
         } else {
            this.updateHeight(this.manualHeight)
         }
      }
   }

   public fun compute(debug: Boolean = false): LayoutWidget {
      for (redo in this.elements.values()) {
         if (redo.element is LayoutWidget) {
            (redo.element as LayoutWidget).compute(debug)
         }
      }

      this.attemptRecomputeDims(debug)
      val var10: Int = this.getWidth()
      var var11: Int = 2

      do {
         for (posEl in this.elements.values()) {
            if (posEl.alignment != LayoutWidget.Position.Impl.ALIGN_JUSTIFY && posEl.alignment != LayoutWidget.Position.Impl.ALIGN_JUSTIFY_WEAK) {
               if (posEl.alignment === LayoutWidget.Position.Impl.ALIGN_LEFT_AND_JUSTIFY
                  || posEl.alignment === LayoutWidget.Position.Impl.POSITION_RIGHT_OF_AND_JUSTIFY) {
                  var closestDownEl: LayoutWidget.PositionedElement = null
                  var downPos: Int = 1000000000

                  for (posElDown in this.elements.values()) {
                     if (!(posElDown == posEl) && posEl.otherIsRightwards(posElDown) && posElDown.getLeft() < downPos) {
                        closestDownEl = posElDown
                        downPos = posElDown.getLeft()
                     }
                  }

                  if (closestDownEl != null) {
                     if (posEl.element is AbstractWidget) {
                        (posEl.element as AbstractWidget).setWidth(closestDownEl.getLeft() - posEl.getLeft() - posEl.set.spacingW)
                     } else if (posEl.element is Scalable) {
                        (posEl.element as Scalable).setWidth(closestDownEl.getLeft() - posEl.getLeft() - posEl.set.spacingW)
                     }
                  } else if (posEl.element is AbstractWidget) {
                     (posEl.element as AbstractWidget).setWidth(posEl.set.wPos.get() - posEl.getLeft())
                  } else if (posEl.element is Scalable) {
                     (posEl.element as Scalable).setWidth(posEl.set.wPos.get() - posEl.getLeft())
                  }
               } else if (posEl.alignment === LayoutWidget.Position.Impl.ALIGN_RIGHT_AND_JUSTIFY
                  || posEl.alignment === LayoutWidget.Position.Impl.POSITION_LEFT_OF_AND_JUSTIFY) {
                  var var12: LayoutWidget.PositionedElement = null
                  var var14: Int = -1000000000

                  for (var21 in this.elements.values()) {
                     if (!(var21 == posEl) && posEl.otherIsLeftwards(var21) && var21.getRight() > var14) {
                        var12 = var21
                        var14 = var21.getLeft()
                     }
                  }

                  if (var12 != null) {
                     if (posEl.element is AbstractWidget) {
                        posEl.getX().dec(posEl.getLeft() - var12.getRight())
                        posEl.getX().inc(posEl.set.spacingW)
                        (posEl.element as AbstractWidget).setWidth(posEl.getRight() - var12.getRight() - posEl.set.spacingW)
                     } else if (posEl.element is Scalable) {
                        val var17: Int = posEl.getRight()
                        posEl.getX().dec(posEl.getLeft() - var12.getRight())
                        posEl.getX().inc(posEl.set.spacingW)
                        (posEl.element as Scalable).setWidth(var17 - posEl.getLeft())
                     }
                  } else if (posEl.element is AbstractWidget) {
                     val var18: Int = posEl.getLeft() - posEl.set.xPos.get()
                     posEl.getX().dec(var18)
                     val var22: net.minecraft.client.gui.layouts.LayoutElement = posEl.element
                     (var22 as AbstractWidget).setWidth((var22 as AbstractWidget).getWidth() + var18)
                  } else if (posEl.element is Scalable) {
                     val var19: Int = posEl.getLeft() - posEl.set.xPos.get()
                     posEl.getX().dec(var19)
                     (posEl.element as Scalable).setWidth(posEl.element.getWidth() + var19)
                  }
               } else if (posEl.alignment === LayoutWidget.Position.Impl.ALIGN_LEFT_AND_STRETCH
                  || posEl.alignment === LayoutWidget.Position.Impl.ALIGN_RIGHT_AND_STRETCH
                  || posEl.alignment === LayoutWidget.Position.Impl.ALIGN_LEFT_OF_AND_STRETCH) {
                  var var13: LayoutWidget.PositionedElement = null
                  var var15: Int = 1000000000

                  for (var23 in this.elements.values()) {
                     if (!(var23 == posEl) && posEl.otherIsBelow(var23) && var23.getTop() < var15) {
                        var13 = var23
                        var15 = var23.getTop()
                     }
                  }

                  if (var13 != null) {
                     if (posEl.element is AbstractWidget) {
                        (posEl.element as AbstractWidget).setHeight(var13.getTop() - posEl.getTop() - posEl.set.spacingH)
                     } else if (posEl.element is Scalable) {
                        (posEl.element as Scalable).setHeight(var13.getTop() - posEl.getTop() - posEl.set.spacingH)
                     }
                  } else if (posEl.element is AbstractWidget) {
                     (posEl.element as AbstractWidget).setHeight(posEl.set.hPos.get() - posEl.getTop())
                  } else if (posEl.element is Scalable) {
                     (posEl.element as Scalable).setHeight(posEl.set.hPos.get() - posEl.getTop())
                  }
               }
            } else if (posEl.element is AbstractWidget) {
               (posEl.element as AbstractWidget).setWidth(this.width - 2 * this.paddingW)
            } else if (posEl.element is Scalable) {
               (posEl.element as Scalable).setWidth(this.width - 2 * this.paddingW)
            }
         }

         var11--
         this.attemptRecomputeDims(debug)
      } while (this.getWidth() != var10 && var11 > 0)

      this.updateElements$fzzy_config()
      return this
   }

   /** @deprecated */
   @Deprecated(message = "Use the builder pattern. Constructor removed by 0.8.0")
   @JvmOverloads
   fun LayoutWidget(x: Pos, y: Pos, paddingW: Int, paddingH: Int, spacingW: Int) {
      this(x, y, paddingW, paddingH, spacingW, 0, 32, null)
   }

   /** @deprecated */
   @Deprecated(message = "Use the builder pattern. Constructor removed by 0.8.0")
   @JvmOverloads
   fun LayoutWidget(x: Pos, y: Pos, paddingW: Int, paddingH: Int) {
      this(x, y, paddingW, paddingH, 0, 0, 48, null)
   }

   /** @deprecated */
   @Deprecated(message = "Use the builder pattern. Constructor removed by 0.8.0")
   @JvmOverloads
   fun LayoutWidget(x: Pos, y: Pos, paddingW: Int) {
      this(x, y, paddingW, 0, 0, 0, 56, null)
   }

   /** @deprecated */
   @Deprecated(message = "Use the builder pattern. Constructor removed by 0.8.0")
   @JvmOverloads
   fun LayoutWidget(x: Pos, y: Pos) {
      this(x, y, 0, 0, 0, 0, 60, null)
   }

   /** @deprecated */
   @Deprecated(message = "Use the builder pattern. Constructor removed by 0.8.0")
   @JvmOverloads
   fun LayoutWidget(x: Pos) {
      this(x, null, 0, 0, 0, 0, 62, null)
   }

   /** @deprecated */
   @Deprecated(message = "Use the builder pattern. Constructor removed by 0.8.0")
   @JvmOverloads
   fun LayoutWidget() {
      this(null, null, 0, 0, 0, 0, 63, null)
   }

   public class Builder internal constructor() {
      private final var x: Pos = AbsPos(0) as Pos
      private final var y: Pos = AbsPos(0) as Pos
      private final var paddingW: Int = 8
      private final var paddingH: Int = 8
      private final var spacingW: Int = 4
      private final var spacingH: Int = 4
      private final var maxWidth: Int = -1
      private final var maxHeight: Int = -1

      public fun x(x: Pos): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Builder {
         this.x = x
         return this
      }

      public fun y(y: Pos): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Builder {
         this.y = y
         return this
      }

      public fun copyMarginsFrom(other: LayoutWidget): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Builder {
         this.paddingW = other.paddingW
         this.paddingH = other.paddingH
         this.spacingW = other.getGeneralHorizontalSpacing()
         this.spacingH = other.getGeneralVerticalSpacing()
         return this
      }

      public fun paddingW(paddingW: Int): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Builder {
         this.paddingW = paddingW
         return this
      }

      public fun paddingH(paddingH: Int): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Builder {
         this.paddingH = paddingH
         return this
      }

      public fun paddingBoth(padding: Int): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Builder {
         this.paddingW = padding
         this.paddingH = padding
         return this
      }

      public fun spacingW(spacingW: Int): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Builder {
         this.spacingW = spacingW
         return this
      }

      public fun spacingH(spacingH: Int): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Builder {
         this.spacingH = spacingH
         return this
      }

      public fun spacingBoth(spacing: Int): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Builder {
         this.spacingW = spacing
         this.spacingH = spacing
         return this
      }

      public fun clampWidth(maxWidth: Int): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Builder {
         this.maxWidth = maxWidth
         return this
      }

      public fun clampHeight(maxHeight: Int): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Builder {
         this.maxHeight = maxHeight
         return this
      }

      public fun build(): LayoutWidget {
         val var1: LayoutWidget = LayoutWidget(this.x, this.y, this.paddingW, this.paddingH, this.spacingW, this.spacingH)
         if (this.maxWidth != -1) {
            var1.clampWidth(this.maxWidth)
         }

         if (this.maxHeight != -1) {
            var1.clampHeight(this.maxHeight)
         }

         return var1
      }
   }

   public companion object {
      public fun builder(): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Builder {
         return LayoutWidget.Builder()
      }
   }

   public interface LayoutElement {
      public abstract fun getX(): Pos {
      }

      public abstract fun getY(): Pos {
      }

      public abstract fun getLeft(): Int {
      }

      public abstract fun getRight(): Int {
      }

      public abstract fun getTop(): Int {
      }

      public abstract fun getBottom(): Int {
      }

      public abstract fun elWidth(): Int {
      }

      public abstract fun elHeight(): Int {
      }
   }

   private class MutableReferencePos(parent: Pos, offset: Int) : Pos {
      public final var parent: Pos
         internal set

      public final val offset: Int

      init {
         this.parent = parent
         this.offset = offset
      }

      public override fun get(): Int {
         return this.parent.get() + this.offset
      }

      public override fun set(new: Int) {
      }

      public override fun inc(amount: Int) {
      }

      public override fun dec(amount: Int) {
      }

      public override fun toString(): String {
         return "MutableRef(${this.get()})[${this.parent} + ${this.offset}]"
      }
   }

   @Internal
   public data class PosSet(xPos: Pos, yPos: Pos, wPos: Pos, hPos: Pos, spacingW: Int, spacingH: Int) {
      public final val xPos: Pos
      public final val yPos: Pos
      public final val wPos: Pos
      public final val hPos: Pos
      public final val spacingW: Int
      public final val spacingH: Int

      init {
         this.xPos = xPos
         this.yPos = yPos
         this.wPos = wPos
         this.hPos = hPos
         this.spacingW = spacingW
         this.spacingH = spacingH
      }

      public operator fun component1(): Pos {
         return this.xPos
      }

      public operator fun component2(): Pos {
         return this.yPos
      }

      public operator fun component3(): Pos {
         return this.wPos
      }

      public operator fun component4(): Pos {
         return this.hPos
      }

      public operator fun component5(): Int {
         return this.spacingW
      }

      public operator fun component6(): Int {
         return this.spacingH
      }

      public fun copy(
         xPos: Pos = this.xPos,
         yPos: Pos = this.yPos,
         wPos: Pos = this.wPos,
         hPos: Pos = this.hPos,
         spacingW: Int = this.spacingW,
         spacingH: Int = this.spacingH
      ): me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet {
         return LayoutWidget.PosSet(xPos, yPos, wPos, hPos, spacingW, spacingH)
      }

      public override fun toString(): String {
         return "PosSet(xPos=${this.xPos}, yPos=${this.yPos}, wPos=${this.wPos}, hPos=${this.hPos}, spacingW=${this.spacingW}, spacingH=${this.spacingH})"
      }

      public override fun hashCode(): Int {
         return (
                  (((this.xPos.hashCode() * 31 + this.yPos.hashCode()) * 31 + this.wPos.hashCode()) * 31 + this.hPos.hashCode()) * 31
                     + Integer.hashCode(this.spacingW)
               )
               * 31
            + Integer.hashCode(this.spacingH)
         }

      public override operator fun equals(other: Any?): Boolean {
         label52@
         if (this === other) {
            return true
         } else {
            return other is LayoutWidget.PosSet
               && this.xPos == (other as LayoutWidget.PosSet).xPos
               && this.yPos == (other as LayoutWidget.PosSet).yPos
               && this.wPos == (other as LayoutWidget.PosSet).wPos
               && this.hPos == (other as LayoutWidget.PosSet).hPos
               && this.spacingW == (other as LayoutWidget.PosSet).spacingW
               && this.spacingH == (other as LayoutWidget.PosSet).spacingH
            }
      }
   }

   public sealed interface Position {
      @JvmStatic
      LayoutWidget.Position.Impl Impl = LayoutWidget.Position.Impl.$$INSTANCE;

      public abstract fun position(
         parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
         el: net.minecraft.client.gui.layouts.LayoutElement,
         globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
         prevX: Pos,
         prevY: Pos
      ): Pair<Pos, Pos> {
      }

      public companion object Impl {
         public final val BELOW: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionRelativePos.BELOW as LayoutWidget.Position
            public final val LEFT: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionRelativePos.LEFT as LayoutWidget.Position
            public final val RIGHT: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionRelativePos.RIGHT as LayoutWidget.Position
            public final val HORIZONTAL_TO_TOP_EDGE: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionRelativeAlignment.HORIZONTAL_TO_TOP_EDGE as LayoutWidget.Position
            public final val HORIZONTAL_TO_BOTTOM_EDGE: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionRelativeAlignment.HORIZONTAL_TO_BOTTOM_EDGE as LayoutWidget.Position
            public final val VERTICAL_TO_LEFT_EDGE: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionRelativeAlignment.VERTICAL_TO_LEFT_EDGE as LayoutWidget.Position
            public final val VERTICAL_TO_RIGHT_EDGE: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionRelativeAlignment.VERTICAL_TO_RIGHT_EDGE as LayoutWidget.Position
            public final val CENTERED_VERTICALLY: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionRelativeAlignment.CENTERED_VERTICALLY as LayoutWidget.Position
            public final val CENTERED_HORIZONTALLY: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionRelativeAlignment.CENTERED_HORIZONTALLY as LayoutWidget.Position
            public final val ALIGN_LEFT: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.ALIGN_LEFT as LayoutWidget.Position
            public final val ALIGN_LEFT_OF: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.ALIGN_LEFT_OF as LayoutWidget.Position
            public final val ALIGN_RIGHT: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.ALIGN_RIGHT as LayoutWidget.Position
            public final val ALIGN_CENTER: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.ALIGN_CENTER as LayoutWidget.Position
            public final val ALIGN_JUSTIFY: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.ALIGN_JUSTIFY as LayoutWidget.Position
            public final val ALIGN_JUSTIFY_WEAK: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.ALIGN_JUSTIFY_WEAK as LayoutWidget.Position
            public final val ALIGN_LEFT_AND_JUSTIFY: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.ALIGN_LEFT_AND_JUSTIFY as LayoutWidget.Position
            public final val POSITION_RIGHT_OF_AND_JUSTIFY: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.POSITION_RIGHT_OF_AND_JUSTIFY as LayoutWidget.Position
            public final val ALIGN_RIGHT_AND_JUSTIFY: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.ALIGN_RIGHT_AND_JUSTIFY as LayoutWidget.Position
            public final val POSITION_LEFT_OF_AND_JUSTIFY: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.POSITION_LEFT_OF_AND_JUSTIFY as LayoutWidget.Position
            public final val ALIGN_LEFT_AND_STRETCH: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.ALIGN_LEFT_AND_STRETCH as LayoutWidget.Position
            public final val ALIGN_LEFT_OF_AND_STRETCH: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.ALIGN_LEFT_OF_AND_STRETCH as LayoutWidget.Position
            public final val ALIGN_RIGHT_AND_STRETCH: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.Position =
            LayoutWidget.PositionGlobalAlignment.ALIGN_RIGHT_AND_STRETCH as LayoutWidget.Position
         }
   }

   public sealed interface PositionAlignment : LayoutWidget.Position {
      public abstract fun positionInitial(
         el: net.minecraft.client.gui.layouts.LayoutElement,
         globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
         prevX: Pos,
         prevY: Pos
      ): Pair<Pos, Pos> {
      }
   }

   internal enum class PositionGlobalAlignment : LayoutWidget.PositionAlignment {
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      ALIGN_LEFT,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      ALIGN_LEFT_OF,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      ALIGN_RIGHT,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      ALIGN_CENTER,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      ALIGN_JUSTIFY,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      ALIGN_JUSTIFY_WEAK,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      ALIGN_LEFT_AND_JUSTIFY,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      POSITION_RIGHT_OF_AND_JUSTIFY,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      ALIGN_RIGHT_AND_JUSTIFY,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      POSITION_LEFT_OF_AND_JUSTIFY,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      ALIGN_LEFT_AND_STRETCH,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      ALIGN_LEFT_OF_AND_STRETCH,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      ALIGN_RIGHT_AND_STRETCH;

      @JvmStatic
      fun getEntries(): EnumEntries<LayoutWidget.PositionGlobalAlignment> {
         $ENTRIES
      }

      // $VF: local visibility outside of methodSupplier
internal class ALIGN_CENTER : LayoutWidget.PositionGlobalAlignment {
         fun ALIGN_CENTER(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.xPos, 0, { 
               (`$globalSet`.wPos.get() - `$globalSet`.xPos.get()) / 2 - `$el`.getWidth() / 2
            }), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.xPos, 0, { 
               (`$globalSet`.wPos.get() - `$globalSet`.xPos.get()) / 2 - `$el`.getWidth() / 2
            }), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class ALIGN_JUSTIFY : LayoutWidget.PositionGlobalAlignment {
         fun ALIGN_JUSTIFY(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.xPos, 0, { 
               (`$globalSet`.wPos.get() - `$globalSet`.xPos.get()) / 2 - `$el`.getWidth() / 2
            }), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.xPos, 0, { 
               (`$globalSet`.wPos.get() - `$globalSet`.xPos.get()) / 2 - `$el`.getWidth() / 2
            }), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class ALIGN_JUSTIFY_WEAK : LayoutWidget.PositionGlobalAlignment {
         fun ALIGN_JUSTIFY_WEAK(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.xPos, 0, { 
               (`$globalSet`.wPos.get() - `$globalSet`.xPos.get()) / 2 - `$el`.getWidth() / 2
            }), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.xPos, 0, { 
               (`$globalSet`.wPos.get() - `$globalSet`.xPos.get()) / 2 - `$el`.getWidth() / 2
            }), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class ALIGN_LEFT : LayoutWidget.PositionGlobalAlignment {
         fun ALIGN_LEFT(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(RelPos.Companion.optimized$default(RelPos.Companion, globalSet.xPos, 0, 2, null), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(RelPos.Companion.optimized$default(RelPos.Companion, globalSet.xPos, 0, 2, null), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class ALIGN_LEFT_AND_JUSTIFY : LayoutWidget.PositionGlobalAlignment {
         fun ALIGN_LEFT_AND_JUSTIFY(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(RelPos.Companion.optimized$default(RelPos.Companion, globalSet.xPos, 0, 2, null), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(RelPos.Companion.optimized$default(RelPos.Companion, globalSet.xPos, 0, 2, null), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class ALIGN_LEFT_AND_STRETCH : LayoutWidget.PositionGlobalAlignment {
         fun ALIGN_LEFT_AND_STRETCH(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(RelPos.Companion.optimized$default(RelPos.Companion, globalSet.xPos, 0, 2, null), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(RelPos.Companion.optimized$default(RelPos.Companion, globalSet.xPos, 0, 2, null), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class ALIGN_LEFT_OF : LayoutWidget.PositionGlobalAlignment {
         fun ALIGN_LEFT_OF(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(parent.getX(), globalSet.spacingW, { 
               `$parent`.elWidth()
            }), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(RelPos(globalSet.xPos, 0, 2, null), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class ALIGN_LEFT_OF_AND_STRETCH : LayoutWidget.PositionGlobalAlignment {
         fun ALIGN_LEFT_OF_AND_STRETCH(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(parent.getX(), globalSet.spacingW, { 
               `$parent`.elWidth()
            }), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(RelPos(globalSet.xPos, 0, 2, null), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class ALIGN_RIGHT : LayoutWidget.PositionGlobalAlignment {
         fun ALIGN_RIGHT(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.wPos, 0, { 
               -`$el`.getWidth()
            }), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.wPos, 0, { 
               -`$el`.getWidth()
            }), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class ALIGN_RIGHT_AND_JUSTIFY : LayoutWidget.PositionGlobalAlignment {
         fun ALIGN_RIGHT_AND_JUSTIFY(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.wPos, 0, { 
               -`$el`.getWidth()
            }), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.wPos, 0, { 
               -`$el`.getWidth()
            }), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class ALIGN_RIGHT_AND_STRETCH : LayoutWidget.PositionGlobalAlignment {
         fun ALIGN_RIGHT_AND_STRETCH(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.wPos, 0, { 
               -`$el`.getWidth()
            }), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.wPos, 0, { 
               -`$el`.getWidth()
            }), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class POSITION_LEFT_OF_AND_JUSTIFY : LayoutWidget.PositionGlobalAlignment {
         fun POSITION_LEFT_OF_AND_JUSTIFY(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(ImmutableOffsetSuppliedPos.Companion.optimized(parent.getX(), -globalSet.spacingW, { 
               -`$el`.getWidth()
            }), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(globalSet.wPos, 0, { 
               -`$el`.getWidth()
            }), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class POSITION_RIGHT_OF_AND_JUSTIFY : LayoutWidget.PositionGlobalAlignment {
         fun POSITION_RIGHT_OF_AND_JUSTIFY(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(parent.getX(), globalSet.spacingW, { 
               `$parent`.elWidth()
            }), prevY)
         }

         public override fun positionInitial(
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(RelPos.Companion.optimized$default(RelPos.Companion, globalSet.xPos, 0, 2, null), prevY)
         }
      }
   }

   internal enum class PositionRelativeAlignment : LayoutWidget.Position {
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      HORIZONTAL_TO_TOP_EDGE,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      HORIZONTAL_TO_BOTTOM_EDGE,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      VERTICAL_TO_LEFT_EDGE,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      VERTICAL_TO_RIGHT_EDGE,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      CENTERED_HORIZONTALLY,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      CENTERED_VERTICALLY;

      @JvmStatic
      fun getEntries(): EnumEntries<LayoutWidget.PositionRelativeAlignment> {
         $ENTRIES
      }

      // $VF: local visibility outside of methodSupplier
internal class CENTERED_HORIZONTALLY : LayoutWidget.PositionRelativeAlignment {
         fun CENTERED_HORIZONTALLY(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(parent.getX(), 0, { 
               `$parent`.elWidth() / 2 - `$el`.getWidth() / 2
            }), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class CENTERED_VERTICALLY : LayoutWidget.PositionRelativeAlignment {
         fun CENTERED_VERTICALLY(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(prevX, RelPos.Companion.optimized(parent.getY(), parent.elHeight() / 2 - el.getHeight() / 2))
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class HORIZONTAL_TO_BOTTOM_EDGE : LayoutWidget.PositionRelativeAlignment {
         fun HORIZONTAL_TO_BOTTOM_EDGE(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(prevX, RelPos.Companion.optimized(parent.getX(), parent.elHeight() - el.getHeight()))
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class HORIZONTAL_TO_TOP_EDGE : LayoutWidget.PositionRelativeAlignment {
         fun HORIZONTAL_TO_TOP_EDGE(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(prevX, RelPos.Companion.optimized$default(RelPos.Companion, parent.getY(), 0, 2, null))
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class VERTICAL_TO_LEFT_EDGE : LayoutWidget.PositionRelativeAlignment {
         fun VERTICAL_TO_LEFT_EDGE(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(RelPos.Companion.optimized$default(RelPos.Companion, parent.getX(), 0, 2, null), prevY)
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class VERTICAL_TO_RIGHT_EDGE : LayoutWidget.PositionRelativeAlignment {
         fun VERTICAL_TO_RIGHT_EDGE(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(SuppliedPos(parent.getX(), 0, { 
               `$parent`.elWidth() - `$el`.getWidth()
            }), prevY)
         }
      }
   }

   internal enum class PositionRelativePos : LayoutWidget.Position {
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      BELOW,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      LEFT,
      /** @deprecated */
      @Deprecated(message = "Use Positions Impl values")
      RIGHT;

      public abstract fun getChildXPos(parent: LayoutWidget): Pos {
      }

      public abstract fun getChildYPos(parent: LayoutWidget): Pos {
      }

      public abstract fun invert(): Boolean {
      }

      @JvmStatic
      fun getEntries(): EnumEntries<LayoutWidget.PositionRelativePos> {
         $ENTRIES
      }

      // $VF: local visibility outside of methodSupplier
internal class BELOW : LayoutWidget.PositionRelativePos {
         fun BELOW(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(prevX, ImmutableOffsetSuppliedPos.Companion.optimized(parent.getY(), globalSet.spacingH, { 
               `$parent`.elHeight()
            }))
         }

         public override fun getChildXPos(parent: LayoutWidget): Pos {
            return parent.buildRelativeXPos({ it: LayoutWidget ->
               0
            })
         }

         public override fun getChildYPos(parent: LayoutWidget): Pos {
            return parent.buildRelativeYPos({ p: LayoutWidget ->
               p.height + p.getGeneralVerticalSpacing()
            })
         }

         public override fun invert(): Boolean {
            return false
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class LEFT : LayoutWidget.PositionRelativePos {
         fun LEFT(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(ImmutableOffsetSuppliedPos.Companion.optimized(parent.getX(), -globalSet.spacingW, { 
               -`$el`.getWidth()
            }), prevY)
         }

         public override fun getChildXPos(parent: LayoutWidget): Pos {
            throw UnsupportedOperationException("Left-side child layouts not supported yet")
         }

         public override fun getChildYPos(parent: LayoutWidget): Pos {
            throw UnsupportedOperationException("Left-side child layouts not supported yet")
         }

         public override fun invert(): Boolean {
            throw UnsupportedOperationException("Left-side child layouts not supported yet")
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class RIGHT : LayoutWidget.PositionRelativePos {
         fun RIGHT(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun position(
            parent: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.LayoutElement,
            el: net.minecraft.client.gui.layouts.LayoutElement,
            globalSet: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
            prevX: Pos,
            prevY: Pos
         ): Pair<Pos, Pos> {
            return Pair(ImmutableOffsetSuppliedPos.Companion.optimized(parent.getX(), globalSet.spacingW, { 
               `$parent`.elWidth()
            }), prevY)
         }

         public override fun getChildXPos(parent: LayoutWidget): Pos {
            return parent.buildRelativeXPos({ p: LayoutWidget ->
               p.width + p.getGeneralHorizontalSpacing()
            })
         }

         public override fun getChildYPos(parent: LayoutWidget): Pos {
            return parent.buildRelativeYPos({ it: LayoutWidget ->
               0
            })
         }

         public override fun invert(): Boolean {
            return false
         }
      }
   }

   @Internal
   internal class PositionedElement<T extends net.minecraft.client.gui.layouts.LayoutElement>(element: Any,
         set: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet,
         x: Pos,
         y: Pos,
         alignment: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PositionGlobalAlignment
      ) :
      LayoutWidget.LayoutElement {
      public final val element: Any
      public final val set: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PosSet
      private final var x: Pos
      private final var y: Pos
      public final val alignment: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PositionGlobalAlignment

      init {
         this.element = (T)element
         this.set = set
         this.x = x
         this.y = y
         this.alignment = alignment
      }

      private fun upDown(): IntRange {
         return IntRange(this.getTop(), this.getBottom())
      }

      private fun leftRight(): IntRange {
         return IntRange(this.getLeft(), this.getRight())
      }

      public override fun getX(): Pos {
         return this.x
      }

      public override fun getY(): Pos {
         return this.y
      }

      public override fun getLeft(): Int {
         return this.x.get()
      }

      public override fun getRight(): Int {
         return this.x.get() + this.element.getWidth()
      }

      public override fun getTop(): Int {
         return this.y.get()
      }

      public override fun getBottom(): Int {
         return this.y.get() + this.element.getHeight()
      }

      public override fun elWidth(): Int {
         return if (this.alignment === LayoutWidget.Position.Impl.ALIGN_JUSTIFY_WEAK) 0 else this.element.getWidth()
      }

      public override fun elHeight(): Int {
         return this.element.getHeight()
      }

      public fun resetWidth() {
         if (this.elWidth() < 0) {
            if (this.element is AbstractWidget) {
               (this.element as AbstractWidget).setWidth(0)
            } else if (this.element is Scalable) {
               (this.element as Scalable).setWidth(0)
            }
         }
      }

      public fun update() {
         if (this.element is AbstractSelectionList) {
            (this.element as AbstractSelectionList)
               .updateSizeAndPosition((this.element as AbstractWidget).getWidth(), (this.element as AbstractWidget).getHeight(), this.x.get(), this.y.get())
            } else {
            this.element.setX(this.x.get())
            this.element.setY(this.y.get())
         }
      }

      public fun updateWidth(delta: Int) {
         if (this.alignment === LayoutWidget.Position.Impl.ALIGN_JUSTIFY
            || this.alignment === LayoutWidget.Position.Impl.ALIGN_LEFT_AND_JUSTIFY
            || this.alignment === LayoutWidget.Position.Impl.POSITION_RIGHT_OF_AND_JUSTIFY
            || this.alignment === LayoutWidget.Position.Impl.ALIGN_RIGHT_AND_JUSTIFY) {
            if (this.element is AbstractWidget) {
               (this.element as AbstractWidget).setWidth((this.element as AbstractWidget).getWidth() + delta)
            } else if (this.element is Scalable) {
               (this.element as Scalable).setWidth(this.elWidth() + delta)
            }
         }
      }

      public fun otherIsLeftwards(element: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PositionedElement<*>): Boolean {
         return this.inUpDownBounds(element.upDown()) && element.getRight() <= this.getLeft()
      }

      public fun otherIsRightwards(element: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PositionedElement<*>): Boolean {
         return this.inUpDownBounds(element.upDown()) && element.getLeft() >= this.getRight()
      }

      private fun inUpDownBounds(chk: IntRange): Boolean {
         val ud: IntRange = this.upDown()
         return chk == ud || ud.contains(chk.getFirst()) || ud.contains(chk.getLast()) || chk.contains(ud.getFirst()) || chk.contains(ud.getLast())
      }

      public fun otherIsBelow(element: me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget.PositionedElement<*>): Boolean {
         return this.inLeftRightBounds(element.leftRight()) && element.getTop() >= this.getBottom()
      }

      private fun inLeftRightBounds(chk: IntRange): Boolean {
         val lr: IntRange = this.leftRight()
         return chk == lr || lr.contains(chk.getFirst()) || lr.contains(chk.getLast()) || chk.contains(lr.getFirst()) || chk.contains(lr.getLast())
      }

      public fun provideMinW(minW: Int, paddingW: Int): Int {
         var var10000: Int
         when (LayoutWidget.PositionedElement.WhenMappings.$EnumSwitchMapping$0[this.alignment.ordinal()]) {
            1 -> var10000 = Math.min(this.getLeft(), minW)
            2 -> var10000 = Math.min(this.getLeft(), minW)
            3 -> var10000 = Math.min(this.getLeft(), minW)
            4 -> var10000 = Math.min(Math.max(paddingW, this.getLeft()), minW)
            5 -> var10000 = Math.min(Math.max(paddingW, this.getLeft()), minW)
            6 -> var10000 = Math.min(Math.max(paddingW, this.getLeft()), minW)
            7 -> var10000 = Math.min(this.getLeft(), minW)
            8 -> var10000 = Math.min(this.getLeft(), minW)
            9 -> var10000 = Math.min(this.getLeft(), minW)
            10 -> var10000 = Math.min(this.getLeft(), minW)
            11 -> var10000 = Math.min(this.getLeft(), minW)
            12 -> var10000 = Math.min(this.getLeft(), minW)
            13 -> var10000 = Math.min(this.getLeft(), minW)
            else -> throw NoWhenBranchMatchedException()
         }

         return var10000
      }

      public fun provideMaxW(maxW: Int, minW: Int, paddingW: Int): Int {
         var var10000: Int
         when (LayoutWidget.PositionedElement.WhenMappings.$EnumSwitchMapping$0[this.alignment.ordinal()]) {
            1 -> var10000 = Math.max(Math.max(this.getRight() - minW, this.elWidth()), maxW)
            2 -> var10000 = maxW
            3 -> var10000 = Math.max(Math.max(this.getRight() - minW, this.elWidth()), maxW)
            4 -> var10000 = Math.max(this.elWidth(), maxW)
            5 -> var10000 = Math.max(this.elWidth() - paddingW, maxW)
            6 -> var10000 = maxW
            7 -> var10000 = Math.max(Math.max(this.getRight() - minW, this.elWidth()) - paddingW, maxW)
            8 -> var10000 = Math.max(Math.max(this.getRight() - minW, this.elWidth()) - paddingW, maxW)
            9 -> var10000 = Math.max(Math.max(this.getRight() - minW, this.elWidth()) - paddingW, maxW)
            10 -> var10000 = maxW
            11 -> var10000 = Math.max(Math.max(this.getRight() - minW, this.elWidth()), maxW)
            12 -> var10000 = maxW
            13 -> var10000 = Math.max(Math.max(this.getRight() - minW, this.elWidth()), maxW)
            else -> throw NoWhenBranchMatchedException()
         }

         return var10000
      }

      public fun provideContentW(): Int {
         return if (LayoutWidget.PositionedElement.WhenMappings.$EnumSwitchMapping$0[this.alignment.ordinal()] == 6) 0 else this.elWidth()
      }

      public override fun toString(): String {
         return "PosEl(${this.element.getClass().getSimpleName()} | x: ${this.x}, y: ${this.y}, w: ${this.elWidth()}, h: ${this.elHeight()} | ${this.alignment})"
      }
   }
}
