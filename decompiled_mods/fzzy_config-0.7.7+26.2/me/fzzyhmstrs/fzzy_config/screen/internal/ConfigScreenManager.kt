package me.fzzyhmstrs.fzzy_config.screen.internal

import java.lang.ref.SoftReference
import java.util.ArrayList
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.LinkedList
import java.util.UUID
import java.util.Map.Entry
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.function.BiFunction
import java.util.function.Consumer
import java.util.function.Predicate
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.Ref.IntRef
import kotlin.jvm.internal.Ref.ObjectRef
import kotlin.reflect.KMutableProperty
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.api.SaveType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.config.ConfigGroup
import me.fzzyhmstrs.fzzy_config.entry.EntryAnchor
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag
import me.fzzyhmstrs.fzzy_config.entry.EntryParent
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.Creator
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImplClient
import me.fzzyhmstrs.fzzy_config.impl.ConfigSet
import me.fzzyhmstrs.fzzy_config.screen.entry.EntryCreators
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.updates.BasicValidationProvider
import me.fzzyhmstrs.fzzy_config.updates.Updatable
import me.fzzyhmstrs.fzzy_config.updates.UpdateManager
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.Ref
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.Translatable.Result
import me.fzzyhmstrs.fzzy_config.util.platform.impl.PlatformUtils
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText

@SourceDebugExtension(["SMAP\nConfigScreenManager.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigScreenManager.kt\nme/fzzyhmstrs/fzzy_config/screen/internal/ConfigScreenManager\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n+ 4 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 5 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n*L\n1#1,642:1\n296#2,2:643\n1266#2,4:651\n777#2:655\n873#2,2:656\n777#2:659\n873#2,2:660\n777#2:662\n873#2,2:663\n1068#2:665\n1642#2,10:666\n1915#2:676\n1916#2:678\n1652#2:679\n1586#2:680\n1661#2,3:681\n31#3:645\n31#3:646\n31#3:647\n31#3:658\n1#4:648\n1#4:677\n493#5:649\n442#5:650\n*S KotlinDebug\n*F\n+ 1 ConfigScreenManager.kt\nme/fzzyhmstrs/fzzy_config/screen/internal/ConfigScreenManager\n*L\n70#1:643,2\n531#1:651,4\n364#1:655\n364#1:656,2\n456#1:659\n456#1:660,2\n549#1:662\n549#1:663,2\n549#1:665\n550#1:666,10\n550#1:676\n550#1:678\n550#1:679\n551#1:680\n551#1:681,3\n164#1:645\n192#1:646\n257#1:647\n399#1:658\n550#1:677\n531#1:649\n531#1:650\n*E\n"])
internal class ConfigScreenManager(scope: String, subScopes: Collection<String>, configs: Map<String, ConfigSet>) : BasicValidationProvider {
   private final val scope: String
   private final val subScopes: Collection<String>
   private final val configs: Map<String, ConfigSet>
   private final val sidebar: me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.Sidebar
   private final val screenCaches: MutableMap<String, me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.ConfigScreenCache>
   private final var copyBuffer: Ref<Any?>
   private final var cachedPerms: Map<String, Map<String, Boolean>>
   private final val cachedPermKey: AtomicInteger
   private final var cachedScope: String
   private final val screenLock: AtomicBoolean
   private final val rootScope: String?

   init {
      this.scope = scope
      this.subScopes = subScopes
      this.configs = configs
      this.sidebar = ConfigScreenManager.Sidebar()
      this.screenCaches = HashMap<>()
      this.copyBuffer = Ref<>(null)
      this.cachedPerms = MapsKt.emptyMap()
      this.cachedPermKey = AtomicInteger(0)
      this.cachedScope = ""
      this.screenLock = AtomicBoolean(false)
      this.cachedPerms = ConfigApiImplClient.INSTANCE.getPerms$fzzy_config()
      val var6: java.util.Iterator = this.configs.entrySet().iterator()

      var var10000: Any
      while (true) {
         if (var6.hasNext()) {
            val `element$iv`: Any = var6.next()
            if (!((`element$iv` as Entry).getValue() as ConfigSet).rootConfig) {
               continue
            }

            var10000 = `element$iv`
            break
         }

         var10000 = null
         break
      }

      this.rootScope = if (var10000 as Entry != null) (var10000 as Entry).getKey() as java.lang.String else null
   }

   internal fun receiveForwardedUpdate(update: String, player: UUID, scope: String, summary: String) {
      val realScope: java.lang.String = this.getValidScope(scope)
      if (realScope == null) {
         FC.INSTANCE.LOGGER.error("Received forwarded update from unknown config")
         FC.INSTANCE.LOGGER.error("    > Player: $player")
         FC.INSTANCE.LOGGER.error("    > Scope: $scope")
         FC.INSTANCE.LOGGER.error("    > Summary: $summary")
      } else {
         val var10000: ConfigSet = this.configs.get(realScope)
         if (var10000 == null) {
            throw IllegalStateException("Unexpected error: Config $realScope not found in manager")
         } else {
            val var8: Any = this.screenCaches.computeIfAbsent(realScope, { p0: Any ->
               `$tmp0`(p0) as ConfigScreenManager.ConfigScreenCache
            })
            (var8 as ConfigScreenManager.ConfigScreenCache).receiveForwardedUpdate(var10000.active, update, player, scope, summary)
         }
      }
   }

   internal fun provideScreen(scope: String = ...): Screen? {
      try {
         if (this.screenLock.get()) {
            FC.INSTANCE.DEVLOG
               .error("Screen preparation for [$scope] attempted while Screen Manager [${this.scope}] was preparing another screen for [${this.cachedScope}]")
               return null
         }

         this.screenLock.set(true)
         this.cachedScope = scope
         if (!(this.cachedPerms == ConfigApiImplClient.INSTANCE.getPermsRef$fzzy_config())) {
            this.cachedPerms = ConfigApiImplClient.INSTANCE.getPerms$fzzy_config()
            this.cachedPermKey.incrementAndGet()
         }

         val e: ConfigScreen = this.provideScopedScreen(scope).getFirst() as ConfigScreen
         this.screenLock.set(false)
         return e
      } catch (var6: java.lang.Throwable) {
         FC.INSTANCE.LOGGER.error("Critical exception thrown while preparing a Config Screen for [$scope] from Screen Manager [${this.scope}]", var6)
      } finally {
         this.screenLock.set(false)
      }

      return null
   }

   private fun provideScopedScreen(scope: String): Pair<ConfigScreen?, String?> {
      val var10000: java.lang.String
      if (scope == this.scope && this.configs.size() == 1) {
         var10000 = CollectionsKt.toList(this.configs.keySet()).get(0) as java.lang.String
      } else {
         if (scope == this.scope || scope == this.rootScope) {
            return Pair(this.provideRootScreen(), null)
         }

         var10000 = this.getValidScope(scope)
         if (var10000 == null) {
            return Pair(null, null)
         }
      }

      if (var10000 == this.scope) {
         return Pair(this.provideRootScreen(), StringsKt.removePrefix(StringsKt.removePrefix(scope, var10000), "."))
      } else {
         val var10: ConfigSet = this.configs.get(var10000)
         if (var10 == null) {
            return Pair(null, null)
         } else {
            val playerPerms: Int = ConfigApiImplClient.INSTANCE.getPlayerPermissionLevel$fzzy_config()
            val customPermsKey: Int = this.cachedPermKey.get()
            val outOfWorld: Boolean = this.outOfGame()
            val var11: Any = this.screenCaches.computeIfAbsent(var10000, { p0: Any ->
               `$tmp0`(p0) as ConfigScreenManager.ConfigScreenCache
            })
            var cache: ConfigScreenManager.ConfigScreenCache = var11 as ConfigScreenManager.ConfigScreenCache
            if ((var11 as ConfigScreenManager.ConfigScreenCache).isInvalid(playerPerms, customPermsKey, outOfWorld)) {
               cache = this.prepareConfigScreenCache(var10, playerPerms, customPermsKey, outOfWorld, cache)
               this.screenCaches.put(var10000, cache)
            }

            cache.manager.pushUpdatableStates(this.cachedScope)
            val screenResult: Pair = cache.provideScreen(if (scope == this.scope && this.configs.size() == 1) var10000 else scope)
            return Pair(screenResult.getFirst(), StringsKt.removePrefix(StringsKt.removePrefix(scope, screenResult.getSecond() as java.lang.CharSequence), "."))
         }
      }
   }

   private fun provideRootScreen(): ConfigScreen? {
      val playerPerms: Int = ConfigApiImplClient.INSTANCE.getPlayerPermissionLevel$fzzy_config()
      val customPermsKey: Int = this.cachedPermKey.get()
      val outOfWorld: Boolean = this.outOfGame()
      val var10000: Any = this.screenCaches.computeIfAbsent(this.scope, { p0: Any ->
         `$tmp0`(p0) as ConfigScreenManager.ConfigScreenCache
      })
      var cache: ConfigScreenManager.ConfigScreenCache = var10000 as ConfigScreenManager.ConfigScreenCache
      if ((var10000 as ConfigScreenManager.ConfigScreenCache).isInvalid(playerPerms, customPermsKey, outOfWorld)) {
         cache = this.prepareRootScreenCache(playerPerms, customPermsKey, outOfWorld, cache)
         this.screenCaches.put(this.scope, cache)
      }

      cache.manager.pushUpdatableStates(this.cachedScope)
      return cache.provideScreen(this.scope).getFirst() as ConfigScreen
   }

   internal fun isScreenOpen(scope: String): Boolean {
      var var10000: Any = Minecraft.getInstance().gui.screen()
      if (var10000 != null) {
         var10000 = var10000
         if (var10000 !is ConfigScreen) {
            var10000 = null
         }

         var10000 = var10000 as ConfigScreen
         if (var10000 as ConfigScreen != null) {
            val var8: java.lang.String = var10000.scope
            if (var8 != null) {
               return var8 == scope || var8 == this.rootScope && scope == this.scope || scope == this.rootScope
            }
         }
      }

      return false
   }

   internal fun provideUpdateManager(scope: String): ConfigBaseUpdateManager? {
      val var10000: java.lang.String
      if (scope == this.scope && this.configs.size() == 1) {
         var10000 = CollectionsKt.toList(this.configs.keySet()).get(0) as java.lang.String
      } else {
         if (scope == this.scope || scope == this.rootScope) {
            val var3: ConfigScreenManager.ConfigScreenCache = this.screenCaches.get(this.scope)
            return if (var3 != null) var3.manager else null
         }

         var10000 = this.getValidScope(scope)
         if (var10000 == null) {
            return null
         }
      }

      val var4: ConfigScreenManager.ConfigScreenCache = this.screenCaches.get(var10000)
      return if (var4 != null) var4.manager else null
   }

   internal fun openScreen(scope: String = ...) {
      if (this.screenLock.get()) {
         FC.INSTANCE.DEVLOG
            .error("Screen open for [$scope] attempted while Screen Manager [${this.scope}] was preparing another screen for [${this.cachedScope}]")
         } else {
         this.screenLock.set(true)
         this.cachedScope = scope
         if (!(this.cachedPerms == ConfigApiImplClient.INSTANCE.getPermsRef$fzzy_config())) {
            this.cachedPerms = ConfigApiImplClient.INSTANCE.getPerms$fzzy_config()
            this.cachedPermKey.incrementAndGet()
         }

         var var9: Boolean
         run label61@{
            val var10000: Any = Minecraft.getInstance().gui.screen()
            if (var10000 != null) {
               var var6: ConfigScreen = (ConfigScreen)var10000
               if (var10000 !is ConfigScreen) {
                  var6 = null
               }

               var6 = var6
               if (var6 != null) {
                  val var8: java.lang.String = var6.scope
                  if (var8 != null) {
                     var9 = var8 == scope || var8 == this.rootScope && scope == this.scope || scope == this.rootScope
                     return@label61
                  }
               }
            }

            var9 = false
         }

         if (var9) {
            this.screenLock.set(false)
         } else {
            this.openScopedScreen(scope)
            this.screenLock.set(false)
         }
      }
   }

   private fun openScopedScreen(scope: String) {
      try {
         val e: Pair = this.provideScopedScreen(scope)
         val var10000: ConfigScreen = e.getFirst() as ConfigScreen
         if (var10000 == null) {
            return
         }

         Minecraft.getInstance().gui.setScreen(e.getFirst() as Screen)
         val rawEntryString: java.lang.String = e.getSecond() as java.lang.String
         if (rawEntryString != null && !(rawEntryString == "")) {
            var10000.scrollToEntry(scope)
            var10000.openEntry(rawEntryString)
         }
      } catch (var5: java.lang.Throwable) {
         FC.INSTANCE.LOGGER.error("Critical exception thrown while opening a Config Screen for [$scope] from Screen Manager [${this.scope}]", var5)
      }
   }

   private tailrec fun getValidScope(scope: String): String? {
      var var2: ConfigScreenManager = this

      while (!var2.configs.keySet().contains(scope) && !(var2.scope == scope)) {
         val validScopeTry: java.lang.String = StringsKt.substringBeforeLast$default(scope, '.', null, 2, null)
         if (validScopeTry == scope) {
            return null
         }

         var2 = var2
         scope = validScopeTry
      }

      return scope
   }

   private fun outOfGame(): Boolean {
      val var10000: Minecraft = Minecraft.getInstance()
      return var10000.level == null || var10000.getConnection() == null || !var10000.isLocalServer()
   }

   private fun rootConfigName(): Component {
      if (this.rootScope != null) {
         var var5: Translatable.Result
         run label22@{
            val var10000: ConfigSet = this.configs.get(this.rootScope)
            if (var10000 != null) {
               val var4: Config = var10000.active
               if (var4 != null) {
                  val var6: ConfigApiImplClient = ConfigApiImplClient.INSTANCE
                  val var10002: java.lang.String = this.rootScope
                  val var10004: java.util.List = (var4.getClass()::class).getAnnotations()
                  val var10005: java.util.List = CollectionsKt.emptyList()
                  val var10006: java.lang.String = var4.getClass().getSimpleName()
                  var5 = var6.getText$fzzy_config(var4, var10002, "", var10004, var10005, var10006)
                  return@label22
               }
            }

            var5 = null
         }

         if (var5 != null) {
            return var5.name
         }
      }

      return FcText.INSTANCE.lit(PlatformUtils.INSTANCE.configName(this.scope, "Config Root")) as Component
   }

   private fun prepareConfigScreenCache(
      configSet: ConfigSet,
      playerPerms: Int,
      customPermsKey: Int,
      outOfGame: Boolean,
      previous: me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.ConfigScreenCache? = null
   ): me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.ConfigScreenCache {
      var functionMap: java.util.Map
      var nameMap: java.util.Map
      var anchorPredicate: Predicate
      var var10000: java.util.List
      run label57@{
         functionMap = LinkedHashMap()
         nameMap = HashMap()
         anchorPredicate = lambda_0@{ result: ConfigScreenManager.AnchorResult ->
            if (result.thing !is EntryAnchor) {
               return@lambda_0 false
            } else {
               `$nameMap`.put(result.scope, result.texts.name)
               return@lambda_0 false
            }
         }
         if (previous != null) {
            var10000 = previous.forwardedUpdates
            if (var10000 != null) {
               return@label57
            }
         }

         var10000 = ArrayList()
      }

      val manager: ConfigSingleUpdateManager = ConfigSingleUpdateManager(configSet, var10000, playerPerms)
      if (this.configs.size() > 1) {
         val scopes: ConfigScreenManager.ConfigScreenCache = this.screenCaches.get(this.scope)
         if (scopes != null) {
            val var22: Any = scopes.manager
            if (var22 != null) {
               var var23: ConfigRootUpdateManager = (ConfigRootUpdateManager)var22
               if (var22 !is ConfigRootUpdateManager) {
                  var23 = null
               }

               var23 = var23
               if (var23 != null) {
                  var23.addChild(manager)
               }
            }
         }
      }

      this.walkConfig(configSet, functionMap, anchorPredicate, playerPerms, manager)
      if (this.configs.size() > 1) {
         nameMap.put(this.scope, this.rootConfigName())
      }

      val var19: java.util.List = CollectionsKt.plus(
         CollectionsKt.toList(functionMap.keySet()), if (this.configs.size() > 1) CollectionsKt.listOf(this.scope) else CollectionsKt.emptyList()
      )
      val scopeButtonFunctions: java.util.Map = this.buildScopeButtons(nameMap)
      val builders: java.util.Map = LinkedHashMap()

      for (var21 in functionMap.entrySet()) {
         val s: java.lang.String = var21.getKey() as java.lang.String
         val entryBuilders: java.util.List = var21.getValue() as java.util.List
         var var25: Component = nameMap.get(s) as Component
         if (var25 == null) {
            var25 = FcText.INSTANCE.EMPTY
         }

         builders.put(s, this.buildBuilder(var25, s, var19, scopeButtonFunctions, entryBuilders, manager))
      }

      return ConfigScreenManager.ConfigScreenCache(var10000, manager, builders, playerPerms, customPermsKey, outOfGame)
   }

   private fun prepareRootScreenCache(
      playerPerms: Int,
      customPermsKey: Int,
      outOfGame: Boolean,
      previous: me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.ConfigScreenCache? = null
   ): me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.ConfigScreenCache {
      var name: Component
      var var10000: java.util.List
      run label71@{
         name = this.rootConfigName()
         if (previous != null) {
            var10000 = previous.forwardedUpdates
            if (var10000 != null) {
               return@label71
            }
         }

         var10000 = ArrayList()
      }

      val manager: ConfigRootUpdateManager = ConfigRootUpdateManager()
      val functions: java.util.List = ArrayList()
      val contentBuffer: Ref = Ref<>(this)
      val contextMisc: EntryCreator.CreatorContextMisc = EntryCreator.CreatorContextMisc()
         .put$fzzy_config(EntryCreators.INSTANCE.OPEN_SCREEN, { s: java.lang.String ->
            `this$0`.openScopedScreen(s)
         })
         .put$fzzy_config(EntryCreators.INSTANCE.COPY_BUFFER, this.copyBuffer)
         .put$fzzy_config(EntryCreators.INSTANCE.CONTENT_BUFFER, contentBuffer)

      for (rootConfig in this.configs.entrySet()) {
         val builder: java.lang.String = rootConfig.getKey() as java.lang.String
         val nameMap: ConfigSet = rootConfig.getValue() as ConfigSet
         if (!(builder == this.rootScope)) {
            val var40: ConfigScreenManager.ConfigScreenCache = this.screenCaches.get(builder)
            if (var40 != null) {
               manager.addChild(var40.manager)
            }

            val anchorPredicate: Config = nameMap.active
            val var41: java.lang.String = anchorPredicate.getId().toLanguageKey()
            val var42: ConfigApiImplClient = ConfigApiImplClient.INSTANCE
            val var10004: java.util.List = (anchorPredicate.getClass()::class).getAnnotations()
            val var10005: java.util.List = CollectionsKt.emptyList()
            val var10006: java.lang.String = anchorPredicate.getClass().getSimpleName()
            val var36: Translatable.Result = var42.getText$fzzy_config(anchorPredicate, var41, "", var10004, var10005, var10006)
            contentBuffer.set(anchorPredicate)
            contextMisc.put$fzzy_config(EntryCreators.INSTANCE.CONFIG, anchorPredicate)
            prepareRootScreenCache$applyToList(
               EntryCreators.INSTANCE
                  .createConfigEntry$fzzy_config(
                     EntryCreator.CreatorContext(
                        var41,
                        ConfigGroup.Companion.emptyGroups,
                        nameMap.clientOnly,
                        var36,
                        (anchorPredicate.getClass()::class).getAnnotations(),
                        ConfigApiImpl.INSTANCE.getActions$fzzy_config(anchorPredicate, (byte)1),
                        contextMisc
                     )
                  ),
               functions
            )
         }
      }

      for (var26 in this.subScopes) {
         if (!this.configs.containsKey(var26)) {
            prepareRootScreenCache$applyToList(
               EntryCreators.INSTANCE
                  .createNoPermsEntry$fzzy_config(
                     EntryCreator.CreatorContext(
                        var26,
                        ConfigGroup.Companion.emptyGroups,
                        false,
                        Translatable.Utils.createResult$default(
                           Translatable.Utils, FcText.INSTANCE.translatableWithFallback(var26, "fc.button.notLoaded") as Component, null, null, 6, null
                        ),
                        CollectionsKt.emptyList(),
                        SetsKt.emptySet(),
                        contextMisc
                     ),
                     "notLoaded"
                  ),
               functions
            )
         }
      }

      val var25: java.util.Map = LinkedHashMap()
      val var27: ConfigSet = this.configs.get(this.rootScope)
      if (var27 != null && this.rootScope != null) {
         val var29: java.util.Map = LinkedHashMap()
         val var32: java.util.Map = MapsKt.mutableMapOf(arrayOf(TuplesKt.to(this.rootScope, name)))
         val var34: Predicate = lambda_2@{ result: ConfigScreenManager.AnchorResult ->
            if (result.thing !is EntryAnchor) {
               return@lambda_2 false
            } else {
               `$nameMap`.put(result.scope, result.texts.name)
               return@lambda_2 false
            }
         }
         val var35: ConfigSingleUpdateManager = ConfigSingleUpdateManager(var27, var10000, playerPerms)
         manager.addChild(var35)
         this.walkConfig(var27, var29, var34, playerPerms, var35)
         val var37: java.util.List = CollectionsKt.plus(CollectionsKt.toList(var29.keySet()), CollectionsKt.listOf(this.scope))
         val var39: java.util.Map = this.buildScopeButtons(var32)

         for (var20 in var29.entrySet()) {
            val s: java.lang.String = var20.getKey() as java.lang.String
            val fs: java.util.List = var20.getValue() as java.util.List
            if (s == this.rootScope) {
               functions.addAll(fs)
            } else {
               var var43: Component = var32.get(s) as Component
               if (var43 == null) {
                  var43 = FcText.INSTANCE.EMPTY
               }

               var25.put(s, this.buildBuilder(var43, s, var37, var39, fs, manager))
            }
         }
      }

      var var10002: java.lang.String = this.rootScope
      if (this.rootScope == null) {
         var10002 = this.scope
      }

      val var30: ConfigScreenManager.ConfigScreenBuilder = this.buildBuilder(name, var10002, CollectionsKt.emptyList(), MapsKt.emptyMap(), functions, manager)
      var25.put(this.scope, var30)
      if (this.rootScope != null) {
         var25.put(this.rootScope, var30)
      }

      return ConfigScreenManager.ConfigScreenCache(var10000, manager, var25, playerPerms, customPermsKey, outOfGame)
   }

   private fun prepareSidebarData(): me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.SidebarData {
      val anchors: java.util.List = ArrayList()
      val anchorWidth: IntRef = IntRef()
      val anchorConsumer: Consumer = { result: ConfigScreenManager.AnchorResult ->
         // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
         // java.lang.NullPointerException: Cannot invoke "java.util.List.stream()" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.stats.Statement.getExprents()" is null
         //   at org.vineflower.kotlin.expr.KNewExprent.lambda$toJava$0(KNewExprent.java:128)
         //   at java.base/java.util.stream.ReferencePipeline$7$1FlatMap.accept(ReferencePipeline.java:288)
         //   at java.base/java.util.ArrayList$ArrayListSpliterator.forEachRemaining(ArrayList.java:1716)
         //   at java.base/java.util.stream.AbstractPipeline.copyInto(AbstractPipeline.java:570)
         //   at java.base/java.util.stream.AbstractPipeline.wrapAndCopyInto(AbstractPipeline.java:560)
         //   at java.base/java.util.stream.AbstractPipeline.evaluate(AbstractPipeline.java:635)
         //   at java.base/java.util.stream.AbstractPipeline.evaluateToArrayNode(AbstractPipeline.java:291)
         //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:652)
         //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:658)
         //   at java.base/java.util.stream.ReferencePipeline.toList(ReferencePipeline.java:663)
         //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:131)
         //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
         //   at org.jetbrains.java.decompiler.modules.decompiler.exps.AssignmentExprent.toJava(AssignmentExprent.java:161)
         //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.listToJava(ExprProcessor.java:925)
         //   at org.jetbrains.java.decompiler.modules.decompiler.stats.BasicBlockStatement.toJava(BasicBlockStatement.java:87)
      }

      for (configSet in this.configs.values()) {
         val config: Config = configSet.active
         val var10000: java.lang.String = config.getId().toLanguageKey()
         val var9: ConfigApiImplClient = ConfigApiImplClient.INSTANCE
         val var10004: java.util.List = (config.getClass()::class).getAnnotations()
         val var10005: java.util.List = CollectionsKt.emptyList()
         val var10006: java.lang.String = config.getClass().getSimpleName()
         anchorConsumer.accept(ConfigScreenManager.AnchorResult(var10000, config, var9.getText$fzzy_config(config, var10000, "", var10004, var10005, var10006)))
         ConfigApiImpl.INSTANCE
            .walk$fzzy_config(
               config,
               var10000,
               (byte)1,
               { var2: Any, var3: java.lang.String, var4: java.lang.String, thing: Any, thingProp: KMutableProperty, annotations: java.util.List, globalAnnotations: java.util.List, callback: ConfigApiImpl.WalkCallback ->
                  if (thing != null) {
                     if (thing is EntryParent) {
                        if ((thing as EntryParent).continueWalk()) {
                           callback.cont()
                        }
                     } else if (thing !is EntryCreator) {
                        val texts: Any = `this$0`.basicValidationStrategy(thing, thingProp.getReturnType(), var4, annotations)
                        var var10000: Any = texts
                        if (texts !is EntryParent) {
                           var10000 = null
                        }

                        if (var10000 as EntryParent != null && (var10000 as EntryParent).continueWalk()) {
                           callback.cont()
                        }
                     }

                     `$anchorConsumer`.accept(
                        ConfigScreenManager.AnchorResult(
                           var4,
                           thing,
                           ConfigApiImplClient.getText$fzzy_config$default(
                              ConfigApiImplClient.INSTANCE,
                              thing,
                              var4,
                              StringsKt.substringAfterLast$default(var4, '.', null, 2, null),
                              annotations,
                              globalAnnotations,
                              null,
                              32,
                              null
                           )
                        )
                     )
                  }
               }
            )
         }

      return ConfigScreenManager.SidebarData(anchors, anchorWidth.element + 1)
   }

   private fun walkConfig(
      set: ConfigSet,
      functionMap: MutableMap<String, MutableList<Creator>>,
      anchorPredicate: Predicate<me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.AnchorResult>,
      playerPermLevel: Int,
      manager: ConfigBaseUpdateManager
   ) {
      val config: Config = set.active
      val baseConfig: Config = set.base
      val var10000: java.lang.String = config.getId().toLanguageKey()
      val var14: ConfigApiImplClient = ConfigApiImplClient.INSTANCE
      val var10004: java.util.List = (config.getClass()::class).getAnnotations()
      val var10005: java.util.List = CollectionsKt.emptyList()
      val var10006: java.lang.String = config.getClass().getSimpleName()
      val configTexts: Translatable.Result = var14.getText$fzzy_config(config, var10000, "", var10004, var10005, var10006)
      val groups: LinkedList = LinkedList()
      anchorPredicate.test(ConfigScreenManager.AnchorResult(var10000, config, configTexts))
      val contentBuffer: Ref = Ref<>(config)
      val contextMisc: EntryCreator.CreatorContextMisc = EntryCreator.CreatorContextMisc()
         .put$fzzy_config(EntryCreators.INSTANCE.OPEN_SCREEN, { s: java.lang.String ->
            `this$0`.openScopedScreen(s)
         })
         .put$fzzy_config(EntryCreators.INSTANCE.COPY_BUFFER, this.copyBuffer)
         .put$fzzy_config(EntryCreators.INSTANCE.CONFIG, config)
         .put$fzzy_config(EntryCreators.INSTANCE.CONTENT_BUFFER, contentBuffer)
         if (configTexts.prefix != null) {
         walkConfig$applyToMap(
            EntryCreators.INSTANCE
               .createHeaderEntry$fzzy_config(
                  EntryCreator.CreatorContext(
                     var10000,
                     groups,
                     set.clientOnly,
                     configTexts,
                     (config.getClass()::class).getAnnotations(),
                     ConfigApiImpl.INSTANCE.getActions$fzzy_config(config, (byte)1),
                     contextMisc
                  )
               ),
            var10000,
            functionMap
         )
      }

      ConfigApiImpl.INSTANCE
         .walk$fzzy_config(
            config,
            var10000,
            (byte)1,
            { var12: Any, old: java.lang.String, var14: java.lang.String, thing: Any, var16: KMutableProperty, annotations: java.util.List, globalAnnotations: java.util.List, callback: ConfigApiImpl.WalkCallback ->
               if (thing != null) {
                  `$contentBuffer`.set(thing)
               }

               var var10000: java.util.List
               if (thing is EntryFlag) {
                  val prepareResult: java.lang.Iterable = EntryFlag.Flag.getEntries() as java.lang.Iterable
                  val skip2: java.util.Collection = ArrayList()

                  for (`element$iv$iv` in prepareResult) {
                     if ((thing as EntryFlag).hasFlag(`element$iv$iv` as EntryFlag.Flag)) {
                        skip2.add(`element$iv$iv`)
                     }
                  }

                  var10000 = skip2 as java.util.List
               } else {
                  var10000 = EntryFlag.Flag.Companion.NONE
               }

               val flags: java.util.List = CollectionsKt.toMutableList(var10000)
               val var31: Boolean = !ConfigApiImpl.INSTANCE.isDeprecated$fzzy_config(annotations)
               val var34: EntryCreator
               val var41: ConfigApiImplClient.PrepareResult
               if (thing is EntryCreator && var31) {
                  var34 = thing as EntryCreator
                  (thing as EntryCreator).prepare(var14, `$groups`, annotations, globalAnnotations)
                  walkConfig$setSeparate(`$config`, thing)
                  var41 = ConfigApiImplClient.INSTANCE
                     .prepare$fzzy_config(thing, `$playerPermLevel`, `$config`, `$prefix`, var14, annotations, globalAnnotations, `$set`.clientOnly, flags)
                  } else if (thing != null && var31) {
                  val var36: ObjectRef = ObjectRef()
                  ConfigApiImpl.INSTANCE
                     .drill$fzzy_config(
                        `$baseConfig`,
                        StringsKt.removePrefix(var14, "$`$prefix`."),
                        '.',
                        (byte)1,
                        { var3: Any, var4: java.lang.String, var5: java.lang.String, thing2: Any, drillProp: KMutableProperty, drillAnnotations: java.util.List, var9: java.util.List, var10: ConfigApiImpl.WalkCallback ->
                           val var10001: ValidatedField = `this$0`.basicValidationStrategy(thing2, drillProp.getReturnType(), `$new`, drillAnnotations)
                           `$basicValidation`.element = if (var10001 != null) var10001.instanceEntry() as ValidatedField else null
                        }
                     )
                     val var40: ValidatedField = var36.element as ValidatedField
                  if (var36.element as ValidatedField != null) {
                     var40.trySet(thing)
                     var40.setEntryKey(var14)
                     var34 = var40
                     walkConfig$setSeparate(`$config`, var40)
                     var40.prepare(var14, `$groups`, annotations, globalAnnotations)
                     var41 = ConfigApiImplClient.INSTANCE
                        .prepare$fzzy_config(var40, `$playerPermLevel`, `$config`, `$prefix`, var14, annotations, globalAnnotations, `$set`.clientOnly, flags)
                     } else {
                     var34 = null
                     var41 = ConfigApiImplClient.PrepareResult.Companion.FAIL
                  }
               } else {
                  var34 = null
                  var41 = ConfigApiImplClient.PrepareResult.Companion.FAIL
               }

               if (!var41.fail) {
                  if (var41.cont) {
                     callback.cont()
                  }

                  if (var34 is Updatable) {
                     (var34 as Updatable).setUpdateManager(`$manager`)
                     `$manager`.setUpdatableEntry(var34 as Updatable)
                  }

                  if (!`$anchorPredicate`.test(ConfigScreenManager.AnchorResult(var14, thing, var41.texts))) {
                     val var39: EntryCreator.CreatorContext = EntryCreator.CreatorContext(
         var14,
         if (`$groups`.isEmpty()) ConfigGroup.Companion.emptyGroups else LinkedList<>(`$groups`),
         `$set`.clientOnly,
         var41.texts,
         annotations,
         var41.actions,
         `$contextMisc`
      )
                     when (ConfigScreenManager.WhenMappings.$EnumSwitchMapping$0[var41.perms.ordinal()]) {
                        1 -> walkConfig$applyToMap(EntryCreators.INSTANCE.createNoPermsEntry$fzzy_config(var39, "noPerms"), old, `$functionMap`)
                        2 -> walkConfig$applyToMap(EntryCreators.INSTANCE.createNoPermsEntry$fzzy_config(var39, "outOfGame"), old, `$functionMap`)
                        else -> {
                           if (var34 != null) {
                              var10000 = var34.createEntry(var39)
                              if (var10000 != null) {
                                 walkConfig$applyToMap(var10000, old, `$functionMap`)
                              }
                           }
                        }
                     }
                  }

                  ConfigGroup.Companion.pop$fzzy_config(annotations, `$groups`)
               }
            }
         )
      }

   private fun buildScopeButtons(nameMap: Map<String, Component>): Map<String, Supplier<AbstractWidget>> {
      val var10000: Font = Minecraft.getInstance().font
      val textRenderer: Font = var10000
      val `destination$iv$iv`: java.util.Map = LinkedHashMap(MapsKt.mapCapacity(nameMap.size()))
      val `$this$associateByTo$iv$iv$iv`: java.lang.Iterable = nameMap.entrySet()
      val `destination$iv$iv$iv`: java.util.Map = `destination$iv$iv`

      for (`element$iv$iv$iv` in `$this$associateByTo$iv$iv$iv`) {
         `destination$iv$iv$iv`.put(
            (`element$iv$iv$iv` as Entry).getKey(),
            { 
               CustomButtonWidget.Companion
                  .builder(`$translation`, { it: CustomButtonWidget ->
                     `this$0`.openScopedScreen(`$name`)
                  })
                  .dimensions(0, 0, Math.min(100, `$textRenderer`.width(`$translation` as FormattedText) + 8), 20)
                  .narrationSupplier({ var1: Boolean, var2: Supplier ->
                     FcText.INSTANCE.translatable("fc.button.navigate", `$translation`)
                  })
                  .build() as AbstractWidget
            }
         )
      }

      return `destination$iv$iv$iv`
   }

   private fun buildBuilder(
      name: Component,
      scope: String,
      scopes: List<String>,
      scopeButtonFunctions: Map<String, Supplier<AbstractWidget>>,
      entries: List<Creator>,
      manager: UpdateManager
   ): me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.ConfigScreenBuilder {
      return { 
         val scopeSplit: java.util.List = StringsKt.split$default(`$scope`, arrayOf("."), false, 0, 6, null)
         var `$this$map$iv`: java.lang.Iterable = `$scopes`
         val `$i$f$map`: java.util.Collection = ArrayList()

         for (`$i$f$mapTo` in `$this$map$iv`) {
            if (scopeSplit.containsAll(StringsKt.split$default(`$i$f$mapTo` as java.lang.String, arrayOf("."), false, 0, 6, null))
               && !(`$i$f$mapTo` as java.lang.String == `$scope`)) {
               `$i$f$map`.add(`$i$f$mapTo`)
            }
         }

         val var42: java.lang.Iterable = CollectionsKt.sortedWith(`$i$f$map` as java.util.List, ConfigScreenManager$buildBuilder$lambda$0$$inlined$sortedBy$1())
         val `destination$iv$ivx`: java.util.Collection = ArrayList()

         for (var54 in var42) {
            val var57: Any = `$scopeButtonFunctions`.get(var54 as java.lang.String) as Supplier
            if (var57 != null) {
               `destination$iv$ivx`.add(var57)
            }
         }

         val var36: java.util.List = `destination$iv$ivx` as java.util.List
         val var58: Minecraft = Minecraft.getInstance()
         `$this$map$iv` = `$entries`
         val `destination$iv$ivxx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$entries`, 10))

         for (var53 in `$this$map$iv`) {
            `destination$iv$ivxx`.add((var53 as EntryCreator.Creator).entry)
         }

         ConfigScreen(
               `$name`,
               `$scope`,
               `$manager`,
               DynamicListWidget(
                  var58,
                  `destination$iv$ivxx` as MutableList<BiFunction<DynamicListWidget, Integer, ? extends DynamicListWidget.Entry>>,
                  0,
                  0,
                  290,
                  290,
                  DynamicListWidget.ListSpec(0, 0, 4, 0, 0, false, null, 123, null)
               ),
               var36,
               `this$0`.sidebar,
               { 
                  val var1: java.util.Iterator = `this$0`.screenCaches.entrySet().iterator()

                  while (var1.hasNext()) {
                     val cache: ConfigScreenManager.ConfigScreenCache = (var1.next() as Entry).getValue() as ConfigScreenManager.ConfigScreenCache
                     if (cache.manager.hasChanges()) {
                        cache.manager.apply(true)
                     }

                     cache.manager.invalidatePush()
                  }
               }
            )
            .setParent(Minecraft.getInstance().gui.screen())
         }
   }

   @JvmStatic
   fun MutableList<EntryCreator.Creator>.`prepareRootScreenCache$applyToList`(functions: MutableList<EntryCreator.Creator>) {
      for (creator in `$this$prepareRootScreenCache_u24applyToList`) {
         functions.add(creator)
      }
   }

   @JvmStatic
   fun MutableList<EntryCreator.Creator>.`walkConfig$applyToMap`(
      parent: java.lang.String, functionMap: MutableMap<java.lang.String, MutableList<EntryCreator.Creator>>
   ) {
      for (creator in `$this$walkConfig_u24applyToMap`) {
         functionMap.computeIfAbsent(parent, { p0: Any ->
            `$tmp0`(p0) as java.util.List
         }).add(creator)
      }
   }

   @JvmStatic
   fun `walkConfig$setSeparate`(config: Config, thing: Any) {
      if (config.saveType() === SaveType.SEPARATE && thing is EntryParent && thing is EntryFlag) {
         (thing as EntryFlag).setFlag(EntryFlag.Flag.SEPARATE)
      }
   }

   private class AnchorResult(scope: String, thing: Any?, texts: Result) {
      public final val scope: String
      public final val thing: Any?
      public final val texts: Result

      init {
         this.scope = scope
         this.thing = thing
         this.texts = texts
      }
   }

   private fun interface ConfigScreenBuilder {
      public abstract fun build(): ConfigScreen {
      }
   }

   private class ConfigScreenCache(forwardedUpdates: MutableList<me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.ForwardedUpdate>,
      manager: ConfigBaseUpdateManager,
      screenBuilders: Map<String, me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.ConfigScreenBuilder>,
      permLevel: Int,
      customPermsKey: Int,
      outOfWorld: Boolean
   ) {
      public final val forwardedUpdates: MutableList<me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.ForwardedUpdate>
      public final val manager: ConfigBaseUpdateManager
      private final val permLevel: Int
      private final val customPermsKey: Int
      private final val outOfWorld: Boolean
      private final val screens: SoftReference<Map<String, me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.ConfigScreenBuilder>>

      init {
         this.forwardedUpdates = forwardedUpdates
         this.manager = manager
         this.permLevel = permLevel
         this.customPermsKey = customPermsKey
         this.outOfWorld = outOfWorld
         this.screens = SoftReference<>(screenBuilders)
      }

      public fun isInvalid(permLevel: Int, customPermsKey: Int, outOfWorld: Boolean): Boolean {
         return this.permLevel != permLevel || this.customPermsKey != customPermsKey || this.outOfWorld != outOfWorld || this.screens.get() == null
      }

      public fun provideScreen(scope: String): Pair<ConfigScreen?, String> {
         val screenMap: java.util.Map = this.screens.get()
         val screenScope: java.lang.String = this.getValidSubScope(scope)
         val screenTry: ConfigScreenManager.ConfigScreenBuilder = if (screenMap != null)
            screenMap.get(screenScope) as ConfigScreenManager.ConfigScreenBuilder
            else
            null
            val var10000: Pair = Pair
         val var10002: ConfigScreen = if (screenTry != null) screenTry.build() else null
         var var10003: java.lang.String = screenScope
         if (screenScope == null) {
            var10003 = scope
         }

         var10000./* $VF: Unable to resugar constructor */<init>(var10002, var10003)
         return var10000
      }

      private tailrec fun getValidSubScope(scope: String): String? {
         var var2: ConfigScreenManager.ConfigScreenCache = this

         while (true) {
            val var10000: java.util.Map = var2.screens.get()
            if (var10000 == null) {
               return null
            }

            if (var10000.keySet().contains(scope)) {
               return scope
            }

            val validScopeTry: java.lang.String = StringsKt.substringBeforeLast$default(scope, '.', null, 2, null)
            if (validScopeTry == scope) {
               return null
            }

            var2 = var2
            scope = validScopeTry
         }
      }

      public fun receiveForwardedUpdate(config: Config, update: String, player: UUID, scope: String, summary: String) {
         val entry: ObjectRef = ObjectRef()
         val var10000: ConfigApiImpl = ConfigApiImpl.INSTANCE
         val var10002: java.lang.String = config.getId().toLanguageKey()
         var10000.walk$fzzy_config(
            config,
            var10002,
            (byte)1,
            { var3: Any, var4: java.lang.String, var5: java.lang.String, thing: Any, var7: KMutableProperty, var8: java.util.List, var9: java.util.List, callback: ConfigApiImpl.WalkCallback ->
               if (var5 == `$scope`) {
                  if (thing is me.fzzyhmstrs.fzzy_config.entry.Entry) {
                     `$entry`.element = thing
                     callback.cancel()
                  } else {
                     val basicThing: Updatable = `this$0`.manager.getUpdatableEntry(var5)
                     if (basicThing != null && basicThing is me.fzzyhmstrs.fzzy_config.entry.Entry) {
                        `$entry`.element = basicThing
                        callback.cancel()
                     }
                  }
               }
            }
         )
         if (entry.element != null) {
            try {
               val var9: java.util.List = this.forwardedUpdates
               val var10006: Any = entry.element
               var9.add(ConfigScreenManager.ForwardedUpdate(scope, update, player, var10006 as me.fzzyhmstrs.fzzy_config.entry.Entry<*, *>, summary))
            } catch (var8: java.lang.Throwable) {
            }
         }
      }
   }

   internal class ForwardedUpdate(scope: String, update: String, player: UUID, entry: me.fzzyhmstrs.fzzy_config.entry.Entry<*, *>, summary: String) {
      public final val scope: String
      public final val update: String
      public final val player: UUID
      public final val entry: me.fzzyhmstrs.fzzy_config.entry.Entry<*, *>
      public final val summary: String

      init {
         this.scope = scope
         this.update = update
         this.player = player
         this.entry = entry
         this.summary = summary
      }
   }

   internal inner class Sidebar {
      private final val data: me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenManager.SidebarData by LazyKt.lazy({ 
         `this$0`.prepareSidebarData()
      })
         private final get() {
            return this.data$delegate.getValue() as ConfigScreenManager.SidebarData
         }


      public fun getAnchors(): List<BiFunction<DynamicListWidget, Int, out me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry>> {
         return this.data.anchors
      }

      public fun getAnchorWidth(): Int {
         return this.data.anchorWidth
      }

      public fun needsSidebar(): Boolean {
         return ConfigScreenManager.this.configs.size() > 1 || this.data.anchors.size() > 1
      }
   }

   private class SidebarData(anchors: List<BiFunction<DynamicListWidget, Int, out me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry>>,
      anchorWidth: Int
   ) {
      public final val anchors: List<BiFunction<DynamicListWidget, Int, out me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry>>
      public final val anchorWidth: Int

      init {
         this.anchors = anchors
         this.anchorWidth = anchorWidth
      }
   }
}
