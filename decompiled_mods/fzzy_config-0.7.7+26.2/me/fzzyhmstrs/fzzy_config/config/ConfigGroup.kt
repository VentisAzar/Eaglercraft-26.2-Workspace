package me.fzzyhmstrs.fzzy_config.config

import java.lang.annotation.ElementType
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
import java.util.ArrayList
import java.util.LinkedList
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.entry.EntryAnchor
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntryPermissible
import me.fzzyhmstrs.fzzy_config.entry.EntryTransient
import me.fzzyhmstrs.fzzy_config.entry.EntryAnchor.Anchor
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.Creator
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContext
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.entry.EntryCreators
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds
import me.fzzyhmstrs.fzzy_config.screen.widget.TooltipChild
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomPressableWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import me.fzzyhmstrs.fzzy_config.util.TranslatableEntry
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier
import net.minecraft.util.FormattedCharSequence
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.ApiStatus.Internal

public class ConfigGroup(groupName: String, decoration: Decorated?, offsetX: Int?, offsetY: Int?, collapsedByDefault: Boolean = false) :
   TranslatableEntry,
   EntryAnchor,
   EntryCreator,
   EntryPermissible,
   EntryTransient {
   private final val groupName: String
   private final val decoration: Decorated?
   private final val offsetX: Int?
   private final val offsetY: Int?
   private final val collapsedByDefault: Boolean

   @Internal
   @NotNull
   public open var translatableEntryKey: String

   init {
      this.groupName = groupName
      this.decoration = decoration
      this.offsetX = offsetX
      this.offsetY = offsetY
      this.collapsedByDefault = collapsedByDefault
      this.translatableEntryKey = "fc.config.generic.group"
   }

   @JvmOverloads
   public constructor(groupName: String = "", decoration: Decorated? = null, offsetX: Int? = null, offsetY: Int? = null) : this(
         groupName, decoration, offsetX, offsetY, false
      )
   public constructor(groupName: String, collapsedByDefault: Boolean = false) : this(groupName, null, null, null, collapsedByDefault)
   @Internal
   public override fun anchorEntry(anchor: Anchor): Anchor {
      var var10001: Decorated = this.decoration
      if (this.decoration == null) {
         var10001 = TextureDeco.INSTANCE.DECO_LIST
      }

      return anchor.decoration(
            var10001,
            if (this.decoration != null) (if (this.offsetX != null) this.offsetX else 0) else 0,
            if (this.decoration != null) (if (this.offsetY != null) this.offsetY else 0) else 0
         )
         .type(EntryAnchor.AnchorType.INLINE)
      }

   @Internal
   public override fun anchorId(scope: String): String {
      return if (!(this.groupName == "")) this.groupName else StringsKt.substringAfterLast$default(scope, '.', null, 2, null)
   }

   @Internal
   public override fun prepare(scope: String, groups: LinkedList<String>, annotations: List<Annotation>, globalAnnotations: List<Annotation>) {
      groups.push(if (!(this.groupName == "")) this.groupName else StringsKt.substringAfterLast$default(scope, '.', null, 2, null))
   }

   @Internal
   public override fun createEntry(context: CreatorContext): List<Creator> {
      return EntryCreators.INSTANCE
         .createGroupEntry$fzzy_config(
            context,
            if (!(this.groupName == "")) this.groupName else StringsKt.substringAfterLast$default(context.scope, '.', null, 2, null),
            this.collapsedByDefault
         )
      }

   @JvmOverloads
   fun ConfigGroup(groupName: java.lang.String, decoration: Decorated?, offsetX: Int?) {
      this(groupName, decoration, offsetX, null, 8, null)
   }

   @JvmOverloads
   fun ConfigGroup(groupName: java.lang.String, decoration: Decorated?) {
      this(groupName, decoration, null, null, 12, null)
   }

   @JvmOverloads
   fun ConfigGroup(groupName: java.lang.String) {
      this(groupName, null, null, null, 14, null)
   }

   @JvmOverloads
   fun ConfigGroup() {
      this(null, null, null, null, 15, null)
   }

   @SourceDebugExtension(["SMAP\nConfigGroup.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigGroup.kt\nme/fzzyhmstrs/fzzy_config/config/ConfigGroup$Companion\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,228:1\n812#2,12:229\n1915#2,2:241\n*S KotlinDebug\n*F\n+ 1 ConfigGroup.kt\nme/fzzyhmstrs/fzzy_config/config/ConfigGroup$Companion\n*L\n139#1:229,12\n139#1:241,2\n*E\n"])
   public companion object {
      internal final val emptyGroups: LinkedList<String>

      internal fun pop(annotations: List<Annotation>, groups: LinkedList<String>) {
         val `$this$filterIsInstanceTo$iv$iv`: java.lang.Iterable = annotations
         val `element$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv` in `$this$filterIsInstanceTo$iv$iv`) {
            if (`element$iv$iv` is ConfigGroup.Pop) {
               `element$iv`.add(`element$iv$iv`)
            }
         }

         for (var13 in `element$iv` as java.util.List) {
            val var14: ConfigGroup.Pop = var13 as ConfigGroup.Pop
            groups.poll()
         }
      }
   }

   internal class GroupButtonWidget(list: DynamicListWidget, group: String, title: Component) : CustomPressableWidget(0, 0, 110, 20, FcText.INSTANCE.EMPTY) {
      private final val list: DynamicListWidget
      private final val group: String
      private final val title: Component

      init {
         this.list = list
         this.group = group
         this.title = title
      }

      public override fun onPress() {
         this.list.toggleGroup(this.group)
      }

      protected override fun updateWidgetNarration(builder: NarrationElementOutput) {
         if (this.active) {
            if (this.list.groupIsVisible(this.group)) {
               if (this.isFocused()) {
                  builder.add(NarratedElementType.USAGE, collapseUsageFocused as Component)
               } else {
                  builder.add(NarratedElementType.USAGE, collapseUsageHovered as Component)
               }
            } else if (this.isFocused()) {
               builder.add(NarratedElementType.USAGE, expandUsageFocused as Component)
            } else {
               builder.add(NarratedElementType.USAGE, expandUsageHovered as Component)
            }
         }
      }

      private fun getTex(bl: Boolean, bl2: Boolean): Identifier {
         return if (bl)
            (if (bl2) TextureIds.INSTANCE.GROUP_COLLAPSE_HIGHLIGHTED else TextureIds.INSTANCE.GROUP_COLLAPSE)
            else
            (if (bl2) TextureIds.INSTANCE.GROUP_EXPAND_HIGHLIGHTED else TextureIds.INSTANCE.GROUP_EXPAND)
         }

      public override fun renderCustom(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
         val bl: Boolean = this.list.groupIsVisible(this.group)
         val bl2: Boolean = this.isMouseOver((double)mouseX, (double)mouseY)
         val var16: Component
         if (bl2) {
            val var10000: MutableComponent = this.title.copy().withStyle({ s: Style ->
               s.withUnderlined(true)
            })
            var16 = var10000 as Component
         } else {
            var16 = this.title
         }

         val var17: FcText = FcText.INSTANCE
         val var10002: Int = width - 17
         val var10003: Font = Minecraft.getInstance().font
         val trimmed: FormattedCharSequence = var17.trim(var16, var10002, var10003)
         context.text(Minecraft.getInstance().font, trimmed, x + 17, y + (this.getHeight() - Minecraft.getInstance().font.lineHeight + 1) / 2, -1)
         val h2: Int = y + height / 2
         if (bl) {
            context.fill(x, h2, x + 1, y + height, -1)
            context.fill(x + 1, h2, x + 2, y + height, -12698050)
         } else {
            val x1: Int = x + 17 + Minecraft.getInstance().font.width(trimmed) + 7
            val x2: Int = x + width - 7
            if (x + width - 7 - 2 > x1) {
               context.fill(x1, h2 - 1, x2, h2, -1)
               context.fill(x1 + 1, h2, x2 + 1, h2 + 1, -12698050)
            }
         }

         RenderUtil.INSTANCE.drawTex(context, this.getTex(bl, bl2), x, y, 20, 20)
      }

      public override fun renderBackground(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
      }

      public override fun provideTooltipLines(mouseX: Int, mouseY: Int, parentSelected: Boolean, keyboardFocused: Boolean): List<Component> {
         if (!parentSelected) {
            return TooltipChild.Companion.EMPTY
         } else {
            return if (this.list.groupIsVisible(this.group)) CollectionsKt.listOf(expanded) else CollectionsKt.listOf(collapsed)
         }
      }

      public companion object {
         private final val collapsed: MutableComponent
         private final val expanded: MutableComponent
         private final val collapseUsageFocused: MutableComponent
         private final val expandUsageFocused: MutableComponent
         private final val collapseUsageHovered: MutableComponent
         private final val expandUsageHovered: MutableComponent
      }
   }

   @Target(allowedTargets = [AnnotationTarget.PROPERTY, AnnotationTarget.FIELD])
   @Repeatable
   @Retention(RetentionPolicy.RUNTIME)
   @java.lang.annotation.Target([ElementType.FIELD])
   annotation class Pop(

   )
}
