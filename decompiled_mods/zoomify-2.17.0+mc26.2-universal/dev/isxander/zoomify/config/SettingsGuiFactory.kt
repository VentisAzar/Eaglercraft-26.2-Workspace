package dev.isxander.zoomify.config

import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.Option.Builder
import dev.isxander.yacl3.api.OptionEventListener.Event
import dev.isxander.yacl3.config.v3.ConfigEntry
import dev.isxander.yacl3.config.v3.KotlinExtsKt
import dev.isxander.yacl3.dsl.APIKt
import dev.isxander.yacl3.dsl.ExtensionsKt
import dev.isxander.yacl3.dsl.OptionDsl
import dev.isxander.yacl3.dsl.OptionRegistrar
import dev.isxander.yacl3.dsl.RootDsl
import dev.isxander.zoomify.config.demo.ControlEmulation
import dev.isxander.zoomify.config.demo.FirstPersonDemo
import dev.isxander.zoomify.config.demo.ThirdPersonDemo
import dev.isxander.zoomify.config.demo.ZoomDemoImageRenderer
import dev.isxander.zoomify.zoom.DefaultZoomHelpersKt
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KMutableProperty0
import net.minecraft.client.gui.screens.Screen

@SourceDebugExtension(["SMAP\nSettingsGuiFactory.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SettingsGuiFactory.kt\ndev/isxander/zoomify/config/SettingsGuiFactory\n+ 2 Controllers.kt\ndev/isxander/yacl3/dsl/ControllersKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 4 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,303:1\n108#2,2:304\n108#2,2:306\n108#2,2:313\n108#2,2:315\n108#2,2:317\n108#2,2:319\n2199#3,2:308\n2199#3,2:311\n1#4:310\n*S KotlinDebug\n*F\n+ 1 SettingsGuiFactory.kt\ndev/isxander/zoomify/config/SettingsGuiFactory\n*L\n98#1:304,2\n102#1:306,2\n155#1:313,2\n160#1:315,2\n165#1:317,2\n173#1:319,2\n123#1:308,2\n149#1:311,2\n*E\n"])
private class SettingsGuiFactory {
   public final val settings: ZoomifySettings = ZoomifySettings(ZoomifySettings.Companion)
   public final val initialOnlyDemo: FirstPersonDemo
   public final val scrollOnlyDemo: FirstPersonDemo
   public final val secondaryZoomDemo: ThirdPersonDemo

   init {
      var var1: FirstPersonDemo = FirstPersonDemo(DefaultZoomHelpersKt.RegularZoomHelper(this.settings), ControlEmulation.InitialOnly.INSTANCE)
      var1.keepHandFov = !KotlinExtsKt.getValue(this.settings.affectHandFov)
      this.initialOnlyDemo = var1
      var1 = FirstPersonDemo(DefaultZoomHelpersKt.RegularZoomHelper(this.settings), ControlEmulation.ScrollOnly.INSTANCE)
      var1.keepHandFov = !KotlinExtsKt.getValue(this.settings.affectHandFov)
      this.scrollOnlyDemo = var1
      val var6: ThirdPersonDemo = ThirdPersonDemo(DefaultZoomHelpersKt.SecondaryZoomHelper(this.settings), ControlEmulation.InitialOnly.INSTANCE)
      var6.renderHud = !KotlinExtsKt.getValue(this.settings.secondaryHideHUDOnZoom)
      this.secondaryZoomDemo = var6
   }

   public fun <T> Builder<T>.updateDemo(updateFunc: (T, ZoomDemoImageRenderer) -> Unit) {
      `$this$updateDemo`.addListener({ opt: Option, var3: Event ->
         val var10000: Any = opt.pendingValue()
         `$updateFunc`(var10000, `this$0`.initialOnlyDemo)
         `$updateFunc`(var10000, `this$0`.scrollOnlyDemo)
         `$updateFunc`(var10000, `this$0`.secondaryZoomDemo)
         `this$0`.initialOnlyDemo.pause()
         `this$0`.scrollOnlyDemo.pause()
         `this$0`.secondaryZoomDemo.pause()
      })
   }

   public fun <T> Builder<T>.updateDemo(prop: KMutableProperty0<T>) {
      this.updateDemo(`$this$updateDemo`, { v: Any, var2: ZoomDemoImageRenderer ->
         `$prop`.set(v)
         Unit.INSTANCE
      })
   }

   public fun <T : Any> OptionRegistrar.registerDemo(
      entryGetter: (ZoomifySettings) -> ConfigEntry<T>,
      demo: ZoomDemoImageRenderer,
      block: (OptionDsl<T>) -> Unit
   ): Option<T> {
      return KotlinExtsKt.register(`$this$registerDemo`, entryGetter(ZoomifySettings.Companion) as ConfigEntry, { $this$register: OptionDsl ->
         ExtensionsKt.descriptionBuilder(`$this$register` as Builder, { $this$descriptionBuilder: dev.isxander.yacl3.api.OptionDescription.Builder ->
            OptionDsl.addDefaultText$default(`$this_register`, `$this$descriptionBuilder`, null, 1, null)
            `$this$descriptionBuilder`.customImage(`$demo`)
            Unit.INSTANCE
         })
         `this$0`.updateDemo(`$this$register` as Builder, { v: Any, var2: ZoomDemoImageRenderer ->
            KotlinExtsKt.setValue(`$demoSettingsEntry`, v)
            Unit.INSTANCE
         })
         `$block`(`$this$register`)
         Unit.INSTANCE
      })
   }

   public fun createSettingsGui(parent: Screen?): Screen {
      return APIKt.YetAnotherConfigLib(
            "zoomify",
            { $this$YetAnotherConfigLib: RootDsl ->
               // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
               // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
               //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
               //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
               //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
               //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:770)
               //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:736)
            }
         )
         .generateScreen(parent)
      }
}
