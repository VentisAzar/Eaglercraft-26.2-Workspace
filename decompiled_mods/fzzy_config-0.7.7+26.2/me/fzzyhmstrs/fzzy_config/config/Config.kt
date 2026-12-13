package me.fzzyhmstrs.fzzy_config.config

import java.io.File
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.api.SaveType
import me.fzzyhmstrs.fzzy_config.entry.EntryAnchor
import me.fzzyhmstrs.fzzy_config.entry.EntryAnchor.Anchor
import me.fzzyhmstrs.fzzy_config.event.api.ServerUpdateContext
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.Walkable
import me.fzzyhmstrs.fzzy_config.util.platform.impl.PlatformUtils
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Config.kt\nme/fzzyhmstrs/fzzy_config/config/Config\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,273:1\n31#2:274\n31#2:275\n31#2:276\n*S KotlinDebug\n*F\n+ 1 Config.kt\nme/fzzyhmstrs/fzzy_config/config/Config\n*L\n259#1:274\n265#1:275\n271#1:276\n*E\n"])
public open class Config @JvmOverloads  public constructor(identifier: Identifier,
      subfolder: String = "",
      folder: String = identifier.getNamespace(),
      name: String = identifier.getPath()
   ) :
   Walkable,
   Translatable,
   EntryAnchor {
   protected final val identifier: Identifier
   public final val subfolder: String
   public final val folder: String
   public final val name: String

   init {
      this.identifier = identifier
      this.subfolder = subfolder
      this.folder = folder
      this.name = name
   }

   public fun getId(): Identifier {
      return this.identifier
   }

   public fun getDir(): File {
      return if (!(this.subfolder == ""))
         File(File(PlatformUtils.INSTANCE.configDir(), this.folder), this.subfolder)
         else
         (if (!(this.folder == "")) File(PlatformUtils.INSTANCE.configDir(), this.folder) else PlatformUtils.INSTANCE.configDir())
      }

   public fun save() {
      ConfigApi.save(this)
   }

   public open fun defaultPermLevel(): Int {
      return 2
   }

   public open fun fileType(): FileType {
      return FileType.TOML
   }

   public open fun saveType(): SaveType {
      return SaveType.OVERWRITE
   }

   public open fun update(deserializedVersion: Int) {
   }

   public open fun onSyncClient() {
   }

   public open fun onSyncServer() {
   }

   public open fun onUpdateClient() {
   }

   @Deprecated(message = "Scheduled for removal 0.9.0. Will stop functioning by 0.8.0. Will not crash in 0.8.0, but will not be wired in any more. Replace with the version that uses a ServerUpdateContext input. This may not be called in all cases, potentially skipping needed events")
   public open fun onUpdateServer(playerEntity: ServerPlayer) {
   }

   public open fun onUpdateServer(context: ServerUpdateContext) {
      val player: ServerPlayer = context.getPlayer()
      if (player != null) {
         this.onUpdateServer(player)
      }
   }

   public override fun anchorEntry(anchor: Anchor): Anchor {
      return EntryAnchor.Anchor.decoration$default(anchor, TextureDeco.INSTANCE.DECO_FOLDER, 0, 0, 6, null)
   }

   @Internal
   public override fun anchorId(scope: String): String {
      return this.translationKey()
   }

   public override fun toString(): String {
      return ConfigApi.serializeConfig$default(this, ArrayList(), (byte)0, 4, null)
   }

   public override fun translationKey(): String {
      val var10000: java.lang.String = this.getId().toLanguageKey()
      return var10000
   }

   public override fun descriptionKey(): String {
      return "${this.getId().toLanguageKey()}.desc"
   }

   public override fun prefixKey(): String {
      return "${this.getId().toLanguageKey()}.prefix"
   }

   public override fun translation(fallback: String?): MutableComponent {
      val var10000: Translatable.Result = Translatable.Utils.getScopedResult(this.translationKey())
      if (var10000 != null) {
         val var4: Any = var10000.name
         if (var4 != null) {
            var var5: MutableComponent = (MutableComponent)var4
            if (var4 !is MutableComponent) {
               var5 = null
            }

            var5 = var5
            if (var5 != null) {
               return var5
            }
         }
      }

      return Translatable.super.translation(fallback)
   }

   public override fun description(fallback: String?): MutableComponent {
      val var10000: Translatable.Result = Translatable.Utils.getScopedResult(this.translationKey())
      if (var10000 != null) {
         val var4: Any = var10000.desc
         if (var4 != null) {
            var var5: MutableComponent = (MutableComponent)var4
            if (var4 !is MutableComponent) {
               var5 = null
            }

            var5 = var5
            if (var5 != null) {
               return var5
            }
         }
      }

      return Translatable.super.description(fallback)
   }

   public override fun prefix(fallback: String?): MutableComponent {
      val var10000: Translatable.Result = Translatable.Utils.getScopedResult(this.translationKey())
      if (var10000 != null) {
         val var4: Any = var10000.prefix
         if (var4 != null) {
            var var5: MutableComponent = (MutableComponent)var4
            if (var4 !is MutableComponent) {
               var5 = null
            }

            var5 = var5
            if (var5 != null) {
               return var5
            }
         }
      }

      return Translatable.super.prefix(fallback)
   }

   @JvmOverloads
   open fun Config(identifier: Identifier, subfolder: java.lang.String, folder: java.lang.String) {
      this(identifier, subfolder, folder, null, 8, null)
   }

   @JvmOverloads
   open fun Config(identifier: Identifier, subfolder: java.lang.String) {
      this(identifier, subfolder, null, null, 12, null)
   }

   @JvmOverloads
   open fun Config(identifier: Identifier) {
      this(identifier, null, null, null, 14, null)
   }
}
