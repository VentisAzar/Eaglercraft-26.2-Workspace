package me.fzzyhmstrs.fzzy_config.screen.widget.internal

import java.util.ArrayList
import java.util.function.Supplier
import java.util.function.UnaryOperator
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.screen.context.Position
import me.fzzyhmstrs.fzzy_config.screen.entry.ChangelogEntry
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.Popups
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomPressableWidget
import me.fzzyhmstrs.fzzy_config.updates.UpdateManager
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier

@SourceDebugExtension(["SMAP\nChangesWidget.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ChangesWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/internal/ChangesWidget\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,123:1\n1586#2:124\n1661#2,3:125\n*S KotlinDebug\n*F\n+ 1 ChangesWidget.kt\nme/fzzyhmstrs/fzzy_config/screen/widget/internal/ChangesWidget\n*L\n109#1:124\n109#1:125,3\n*E\n"])
internal class ChangesWidget(scope: String, widthSupplier: Supplier<Int>, manager: UpdateManager) : CustomPressableWidget(
      0, 0, 80, 20, FcText.INSTANCE.translate("fc.button.changes") as Component
   ) {
   private final val scope: String
   private final val widthSupplier: Supplier<Int>
   private final val manager: UpdateManager

   init {
      this.scope = scope
      this.widthSupplier = widthSupplier
      this.manager = manager
      this.active = this.manager.hasChanges() || this.manager.hasChangeHistory() || this.manager.hasRestores(this.scope)
   }

   public override fun renderCustom(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
      this.active = this.manager.hasChanges() || this.manager.hasChangeHistory() || this.manager.hasRestores(this.scope)
      super.renderCustom(context, x, y, width, height, mouseX, mouseY, delta)
      if (this.manager.hasChanges()) {
         if (!this.isFocused() && !this.isHovered) {
            RenderUtil.INSTANCE.drawTex(context, changesTex, x + 67, y - 4, 16, 16)
         } else {
            RenderUtil.INSTANCE.drawTex(context, changesHighlightedTex, x + 68, y - 4, 16, 16)
         }

         context.centeredText(Minecraft.getInstance().font, java.lang.String.valueOf(this.manager.changeCount()), x + 76, y, -1)
      }
   }

   protected open fun createNarrationMessage(): MutableComponent {
      return if (this.manager.hasChanges())
         FcText.INSTANCE.translate("fc.button.changes.message", this.manager.changeCount())
         else
         FcText.INSTANCE.translate("fc.button.changes.message.noChanges")
      }

   public override fun onPress() {
      this.openChangesPopup()
   }

   private fun openChangesPopup() {
      val var10000: Minecraft = Minecraft.getInstance()
      val applyText: MutableComponent = FcText.INSTANCE.translate("fc.button.apply")
      val revertText: MutableComponent = FcText.INSTANCE.translate("fc.button.revert")
      val restoreText: MutableComponent = FcText.INSTANCE.translate("fc.button.restore")
      val changelogText: MutableComponent = FcText.INSTANCE.translate("fc.button.changelog")
      val applyWidth: Int = var10000.font.width(applyText as FormattedText) + 8
      val revertWidth: Int = var10000.font.width(revertText as FormattedText) + 8
      val restoreWidth: Int = var10000.font.width(restoreText as FormattedText) + 8
      val changeWidth: Int = var10000.font.width(changelogText as FormattedText) + 8
      val var16: PopupWidget.Builder = PopupWidget.Builder(FcText.INSTANCE.translate("fc.button.changes.title") as Component, 0, 0, 6, null)
         .add("apply", CustomButtonWidget.Companion.builder(applyText as Component, { it: CustomButtonWidget ->
            `this$0`.manager.apply(false)
         }).size(applyWidth, 20).activeSupplier({ 
            `this$0`.manager.hasChanges()
         }).build() as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_JUSTIFY)
         val var10001: UnaryOperator = UnaryOperator.identity()
      PopupWidget.Api.push$default(
         PopupWidget.Api,
         PopupWidget.Builder.addDoneWidget$default(
               var16.pushSpacing(var10001, { var0: Int ->
                     2
                  })
                  .add("revert", CustomButtonWidget.Companion.builder(revertText as Component, { it: CustomButtonWidget ->
                     `this$0`.manager.revert()
                  }).size(revertWidth, 20).activeSupplier({ 
                     `this$0`.manager.hasChanges()
                  }).build() as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_JUSTIFY)
                  .add(
                     "restore",
                     CustomButtonWidget.Companion
                        .builder(
                           restoreText as Component,
                           { b: CustomButtonWidget ->
                              Popups.INSTANCE
                                 .openConfirmPopup$fzzy_config(
                                    Position.Companion.fromWidget$default(Position.Companion, b as LayoutElement, null, 2, null),
                                    FcText.INSTANCE.translate("fc.config.restore.confirm.desc") as Component,
                                    { 
                                       `this$0`.manager.restore(`this$0`.scope)
                                    }
                                 )
                              }
                        )
                        .size(restoreWidth, 20)
                        .activeSupplier({ 
                           `this$0`.manager.hasRestores(`this$0`.scope)
                        })
                        .build() as LayoutElement,
                     LayoutWidget.Position.Impl.BELOW,
                     LayoutWidget.Position.Impl.ALIGN_JUSTIFY
                  )
                  .add("changelog", CustomButtonWidget.Companion.builder(changelogText as Component, { it: CustomButtonWidget ->
                     `this$0`.openChangelogPopup()
                  }).size(changeWidth, 20).activeSupplier({ 
                     `this$0`.manager.hasChangeHistory()
                  }).build() as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_JUSTIFY),
               null,
               null,
               2,
               3,
               null
            )
            .popSpacing()
            .positionX(PopupWidget.Builder.Positioners.at({ 
               `this$0`.getX() - 8
            }))
            .positionY(PopupWidget.Builder.Positioners.popupContext({ h: Int ->
               `this$0`.getY() - h + 28
            }))
            .build(),
         null,
         null,
         6,
         null
      )
   }

   private fun openChangelogPopup() {
      val changeWidget: java.lang.Iterable = this.manager.changeHistory()
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(changeWidget, 10))

      for (`item$iv$iv` in changeWidget) {
         `destination$iv$iv`.add({ list: DynamicListWidget, index: Int ->
            ChangelogEntry(list, `$it`, index)
         })
      }

      val changeEntries: java.util.List = `destination$iv$iv` as java.util.List
      val var10002: Minecraft = Minecraft.getInstance()
      val var13: DynamicListWidget = DynamicListWidget(
         var10002,
         changeEntries,
         0,
         0,
         this.widthSupplier.get().intValue() - 16,
         180,
         DynamicListWidget.ListSpec(4, 4, 2, 0, 0, false, "fc.narrator.position.list", 56, null)
      )
      PopupWidget.Api.push$default(
         PopupWidget.Api,
         PopupWidget.Builder.addDoneWidget$default(
               PopupWidget.Builder(FcText.INSTANCE.translate("fc.button.changelog") as Component, 0, 0, 6, null)
                  .add("changelog", var13 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT),
               null,
               null,
               0,
               7,
               null
            )
            .positionX({ sw: Int, w: Int ->
               `$changeWidget`.setWidth(Math.min(sw - 16, w - 16))
               sw / 2 - w / 2
            })
            .build(),
         null,
         null,
         6,
         null
      )
   }

   public companion object {
      private final val changesTex: Identifier
      private final val changesHighlightedTex: Identifier
   }
}
