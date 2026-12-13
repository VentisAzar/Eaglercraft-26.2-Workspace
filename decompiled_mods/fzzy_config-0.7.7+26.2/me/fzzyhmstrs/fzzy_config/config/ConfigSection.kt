package me.fzzyhmstrs.fzzy_config.config

import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.entry.EntryAnchor
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntryDeserializer
import me.fzzyhmstrs.fzzy_config.entry.EntryParent
import me.fzzyhmstrs.fzzy_config.entry.EntrySerializer
import me.fzzyhmstrs.fzzy_config.entry.EntryAnchor.Anchor
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.Creator
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContext
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.screen.entry.EntryCreators
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.util.TranslatableEntry
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.util.Walkable
import net.peanuuutz.tomlkt.TomlElement
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nConfigSection.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigSection.kt\nme/fzzyhmstrs/fzzy_config/config/ConfigSection\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,100:1\n27#2:101\n*S KotlinDebug\n*F\n+ 1 ConfigSection.kt\nme/fzzyhmstrs/fzzy_config/config/ConfigSection\n*L\n53#1:101\n*E\n"])
public open class ConfigSection :
   Walkable,
   EntryDeserializer<ConfigSection>,
   EntrySerializer<ConfigSection>,
   TranslatableEntry,
   EntryParent,
   EntryAnchor,
   EntryCreator {
   @Internal
   @NotNull
   public final var translatableEntryKey: String = "fc.config.generic.section"

   @Deprecated(message = "Implement the override using ValidationResult.ErrorEntry.Mutable. Scheduled for removal in 0.8.0.", replaceWith = @ReplaceWith(expression = "serializeEntry(input, flags).get()", imports = []))
   @Internal
   public fun serializeEntry(input: ConfigSection?, errorBuilder: MutableList<String>, flags: Byte): TomlElement {
      return this.serializeEntry(input, flags).log({ s: java.lang.String, var2: java.lang.Throwable ->
         `$errorBuilder`.add(s)
      }).get()
   }

   @Internal
   public fun serializeEntry(input: ConfigSection?, flags: Byte): ValidationResult<TomlElement> {
      var var10001: ConfigSection = input
      if (input == null) {
         var10001 = this
      }

      val `$this$cast$iv`: Any = ConfigApiImpl.INSTANCE.serializeToToml$fzzy_config(var10001, "Error(s) encountered serializing config section", flags)
      if (`$this$cast$iv` == null) {
         throw NullPointerException("null cannot be cast to non-null type me.fzzyhmstrs.fzzy_config.util.ValidationResult<net.peanuuutz.tomlkt.TomlElement>")
      } else {
         return (ValidationResult<TomlElement>)`$this$cast$iv`
      }
   }

   @Deprecated(message = "Implement the override without an errorBuilder. Scheduled for removal in 0.8.0. In 0.7.0, the provided ValidationResult should encapsulate all encountered errors, and all passed errors will be incorporated into a parent result as applicable.", replaceWith = @ReplaceWith(expression = "deserializeEntry(toml, fieldName, flags)", imports = []))
   @Internal
   public override fun deserializeEntry(toml: TomlElement, errorBuilder: MutableList<String>, fieldName: String, flags: Byte): ValidationResult<ConfigSection> {
      return this.deserializeEntry(toml, fieldName, flags).log({ s: java.lang.String, var2: java.lang.Throwable ->
         `$errorBuilder`.add(s)
      })
   }

   @Internal
   public override fun deserializeEntry(toml: TomlElement, fieldName: String, flags: Byte): ValidationResult<ConfigSection> {
      return ConfigApiImpl.INSTANCE.deserializeFromToml$fzzy_config(this, toml, "Error(s) encountered deserializing config section", flags)
   }

   public override fun anchorEntry(anchor: Anchor): Anchor {
      return EntryAnchor.Anchor.decoration$default(anchor, TextureDeco.INSTANCE.DECO_MAP, 0, 0, 6, null).type(EntryAnchor.AnchorType.SECTION)
   }

   public override fun anchorId(scope: String): String {
      return this.translatableEntryKey
   }

   public override fun createEntry(context: CreatorContext): List<Creator> {
      return EntryCreators.INSTANCE.createSectionEntry$fzzy_config(context)
   }

   public override fun actions(): Set<Action> {
      return ConfigApiImpl.INSTANCE.getActions$fzzy_config(this, (byte)1)
   }

   public override fun toString(): String {
      return ConfigApi.serializeConfig$default(this, ArrayList(), (byte)0, 4, null)
   }
}
