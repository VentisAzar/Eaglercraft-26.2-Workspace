package dev.isxander.zoomify

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.InputConstants.Type
import dev.isxander.yacl3.config.v3.KotlinExtsKt
import dev.isxander.zoomify.config.OverlayVisibility
import dev.isxander.zoomify.config.SettingsGuiFactoryKt
import dev.isxander.zoomify.config.SoundBehaviour
import dev.isxander.zoomify.config.SpyglassBehaviour
import dev.isxander.zoomify.config.ZoomKeyBehaviour
import dev.isxander.zoomify.config.ZoomifySettings
import dev.isxander.zoomify.platform.ZoomifyPlatform
import dev.isxander.zoomify.utils.MinecraftExtKt
import dev.isxander.zoomify.zoom.DefaultZoomHelpersKt
import dev.isxander.zoomify.zoom.ZoomHelper
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.client.KeyMapping.Category
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import org.slf4j.Logger
import org.slf4j.LoggerFactory

@SourceDebugExtension(["SMAP\nZoomify.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Zoomify.kt\ndev/isxander/zoomify/Zoomify\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,194:1\n1#2:195\n*E\n"])
public object Zoomify {
   public final val LOGGER: Logger
   private final val zoomKeyCategory: Category
   private final val zoomKey: KeyMapping
   private final val secondaryZoomKey: KeyMapping
   private final val scrollZoomIn: KeyMapping
   private final val scrollZoomOut: KeyMapping

   public final var zooming: Boolean
      private set

   private final val zoomHelper: ZoomHelper = DefaultZoomHelpersKt.RegularZoomHelper(ZoomifySettings.Companion)

   public final var secondaryZooming: Boolean
      private set

   private final val secondaryZoomHelper: ZoomHelper = DefaultZoomHelpersKt.SecondaryZoomHelper(ZoomifySettings.Companion)

   public final var previousZoomDivisor: Double = 1.0
      private set

   private final var scrollSteps: Int
   private final var shouldPlaySound: Boolean
   private final var displayGui: Boolean

   public final val maxScrollTiers: Int
      public final get() {
         return (KotlinExtsKt.getValue(ZoomifySettings.Companion.getScrollStepCount()) as java.lang.Number).intValue()
      }


   public final val minScrollTiers: Int
      public final get() {
         return zoomHelper.minScrollTiers
      }


   public fun onInitializeClient(platform: ZoomifyPlatform) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
      //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
      //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
      //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:770)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:736)
      //
      // Bytecode:
      // 00: aload 1
      // 01: ldc "platform"
      // 03: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 06: getstatic dev/isxander/zoomify/config/ZoomifySettings.Companion Ldev/isxander/zoomify/config/ZoomifySettings$Companion;
      // 09: pop
      // 0a: aload 1
      // 0b: getstatic dev/isxander/zoomify/Zoomify.zoomKey Lnet/minecraft/client/KeyMapping;
      // 0e: invokeinterface dev/isxander/zoomify/platform/ZoomifyPlatform.registerKeyMapping (Lnet/minecraft/client/KeyMapping;)V 2
      // 13: aload 1
      // 14: getstatic dev/isxander/zoomify/Zoomify.secondaryZoomKey Lnet/minecraft/client/KeyMapping;
      // 17: invokeinterface dev/isxander/zoomify/platform/ZoomifyPlatform.registerKeyMapping (Lnet/minecraft/client/KeyMapping;)V 2
      // 1c: getstatic dev/isxander/zoomify/config/ZoomifySettings.Companion Ldev/isxander/zoomify/config/ZoomifySettings$Companion;
      // 1f: invokevirtual dev/isxander/zoomify/config/ZoomifySettings$Companion.getKeybindScrolling ()Z
      // 22: ifeq 37
      // 25: aload 1
      // 26: getstatic dev/isxander/zoomify/Zoomify.scrollZoomIn Lnet/minecraft/client/KeyMapping;
      // 29: invokeinterface dev/isxander/zoomify/platform/ZoomifyPlatform.registerKeyMapping (Lnet/minecraft/client/KeyMapping;)V 2
      // 2e: aload 1
      // 2f: getstatic dev/isxander/zoomify/Zoomify.scrollZoomOut Lnet/minecraft/client/KeyMapping;
      // 32: invokeinterface dev/isxander/zoomify/platform/ZoomifyPlatform.registerKeyMapping (Lnet/minecraft/client/KeyMapping;)V 2
      // 37: aload 1
      // 38: ldc "zoomify"
      // 3a: invokedynamic invoke ()Lkotlin/jvm/functions/Function0; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ ()Ljava/lang/Object;, dev/isxander/zoomify/Zoomify.onInitializeClient$lambda$0 ()Lkotlin/Unit;, ()Lkotlin/Unit; ]
      // 3f: invokeinterface dev/isxander/zoomify/platform/ZoomifyPlatform.registerSimpleClientCommand (Ljava/lang/String;Lkotlin/jvm/functions/Function0;)V 3
      // 44: aload 1
      // 45: new dev/isxander/zoomify/Zoomify$onInitializeClient$2
      // 48: dup
      // 49: aload 0
      // 4a: invokespecial dev/isxander/zoomify/Zoomify$onInitializeClient$2.<init> (Ljava/lang/Object;)V
      // 4d: checkcast kotlin/jvm/functions/Function1
      // 50: invokeinterface dev/isxander/zoomify/platform/ZoomifyPlatform.onClientTickEnd (Lkotlin/jvm/functions/Function1;)V 2
      // 55: return
   }

   private fun tick(minecraft: Minecraft) {
      val prevZooming: Boolean = zooming
      when (Zoomify.WhenMappings.$EnumSwitchMapping$0[(KotlinExtsKt.getValue(ZoomifySettings.Companion.getZoomKeyBehaviour()) as ZoomKeyBehaviour).ordinal()]) {
         1 -> zooming = zoomKey.isDown()
         2 -> {
            while (zoomKey.consumeClick()) {
               zooming = !zooming
            }
         }
         else -> throw NoWhenBranchMatchedException()
      }

      while (secondaryZoomKey.consumeClick()) {
         secondaryZooming = !secondaryZooming
      }

      if (ZoomifySettings.Companion.getKeybindScrolling()) {
         while (scrollZoomIn.consumeClick()) {
            val var3: Int = scrollSteps++
         }

         while (scrollZoomOut.consumeClick()) {
            scrollSteps += -1
         }

         scrollSteps = RangesKt.coerceIn(scrollSteps, IntRange(this.minScrollTiers, this.maxScrollTiers) as ClosedRange)
      }

      this.handleSpyglass(minecraft, prevZooming)
      ZoomHelper.tick$default(zoomHelper, zooming, scrollSteps, 0.0, 4, null)
      ZoomHelper.tick$default(secondaryZoomHelper, secondaryZooming, scrollSteps, 0.0, 4, null)
      if (displayGui) {
         displayGui = false
         MinecraftExtKt.setScreen(minecraft, SettingsGuiFactoryKt.createSettingsGui(screen))
      }
   }

   @JvmStatic
   public fun getZoomDivisor(tickDelta: Float): Float {
      if (!zooming) {
         if (!KotlinExtsKt.getValue(ZoomifySettings.Companion.getRetainZoomSteps()) as java.lang.Boolean) {
            scrollSteps = 0
         }

         zoomHelper.reset()
      }

      val var1: Double = zoomHelper.getZoomDivisor(tickDelta)
      previousZoomDivisor = var1
      return (float)(var1 * secondaryZoomHelper.getZoomDivisor(tickDelta))
   }

   @JvmStatic
   public fun mouseZoom(mouseDelta: Double) {
      if (mouseDelta > 0.0) {
         val var2: Int = scrollSteps++
      } else if (mouseDelta < 0.0) {
         scrollSteps += -1
      }

      scrollSteps = RangesKt.coerceIn(scrollSteps, IntRange(INSTANCE.minScrollTiers, INSTANCE.maxScrollTiers) as ClosedRange)
   }

   private fun handleSpyglass(minecraft: Minecraft, prevZooming: Boolean) {
      val cameraEntity: Entity = minecraft.getCameraEntity()
      if (cameraEntity is AbstractClientPlayer) {
         when (Zoomify.WhenMappings.$EnumSwitchMapping$1[(KotlinExtsKt.getValue(ZoomifySettings.Companion.getSpyglassBehaviour()) as SpyglassBehaviour)
            .ordinal()]) {
            1 -> {
               if (!(cameraEntity as AbstractClientPlayer).isHolding(Items.SPYGLASS)) {
                  zooming = false
               }
            }
            2 -> {
               if (!(cameraEntity as AbstractClientPlayer).getInventory().hasAnyMatching({ it: ItemStack ->
                  it.is(Items.SPYGLASS)
               })) {
                  zooming = false
               }
            }
            3 -> {
               if ((cameraEntity as AbstractClientPlayer).isScoping()) {
                  zooming = zooming && minecraft.options.getCameraType().isFirstPerson()
               }
            }
            else -> {}
         }

         val requiresSpyglass: Boolean = KotlinExtsKt.getValue(ZoomifySettings.Companion.getSpyglassBehaviour()) != SpyglassBehaviour.COMBINE
         if (requiresSpyglass && (cameraEntity as AbstractClientPlayer).isScoping()) {
            zooming = true
         }

         if (shouldPlaySound && !zooming && prevZooming) {
            (cameraEntity as AbstractClientPlayer).playSound(SoundEvents.SPYGLASS_STOP_USING, 1.0F, 1.0F)
         }

         var var10000: Boolean
         when (Zoomify.WhenMappings.$EnumSwitchMapping$2[(KotlinExtsKt.getValue(ZoomifySettings.Companion.getSpyglassSoundBehaviour()) as SoundBehaviour)
            .ordinal()]) {
            1 -> var10000 = false
            2 -> var10000 = true
            3 -> var10000 = (cameraEntity as AbstractClientPlayer).isScoping()
                  || requiresSpyglass && zooming && (cameraEntity as AbstractClientPlayer).isHolding(Items.SPYGLASS)
               4 -> var10000 = shouldRenderOverlay(
                     cameraEntity as AbstractClientPlayer,
                     minecraft.options.getCameraType().isFirstPerson() && (cameraEntity as AbstractClientPlayer).isScoping()
                  )
                  && requiresSpyglass
               else -> throw NoWhenBranchMatchedException()
         }

         shouldPlaySound = var10000
         if (shouldPlaySound && zooming && !prevZooming) {
            (cameraEntity as AbstractClientPlayer).playSound(SoundEvents.SPYGLASS_USE, 1.0F, 1.0F)
         }
      }
   }

   @JvmStatic
   public fun shouldRenderOverlay(player: AbstractClientPlayer, isUsingSpyglass: Boolean): Boolean {
      var var10000: Boolean
      when (Zoomify.WhenMappings.$EnumSwitchMapping$3[(KotlinExtsKt.getValue(ZoomifySettings.Companion.getSpyglassOverlayVisibility()) as OverlayVisibility)
         .ordinal()]) {
         1 -> var10000 = false
         2 -> var10000 = zooming
         3 -> var10000 = isUsingSpyglass
               || zooming
                  && player.isHolding(Items.SPYGLASS)
                  && KotlinExtsKt.getValue(ZoomifySettings.Companion.getSpyglassBehaviour()) != SpyglassBehaviour.COMBINE
               4 -> {
            var10000 = zooming && player.getInventory().hasAnyMatching({ stack: ItemStack ->
               stack.is(Items.SPYGLASS)
            })
         }
         else -> throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   @JvmStatic
   fun {
      val var10000: Logger = LoggerFactory.getLogger("Zoomify")
      LOGGER = var10000
      val var0: Category = Category.register(MinecraftExtKt.zoomifyRl("category"))
      zoomKeyCategory = var0
      zoomKey = KeyMapping("zoomify.key.zoom", Type.KEYSYM, 67, zoomKeyCategory)
      secondaryZoomKey = KeyMapping("zoomify.key.zoom.secondary", Type.KEYSYM, 295, zoomKeyCategory)
      scrollZoomIn = KeyMapping("zoomify.key.zoom.in", InputConstants.UNKNOWN.getValue(), zoomKeyCategory)
      scrollZoomOut = KeyMapping("zoomify.key.zoom.out", InputConstants.UNKNOWN.getValue(), zoomKeyCategory)
   }
}
