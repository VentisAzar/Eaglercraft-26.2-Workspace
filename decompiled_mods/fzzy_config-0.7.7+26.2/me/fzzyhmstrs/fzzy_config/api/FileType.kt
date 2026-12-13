package me.fzzyhmstrs.fzzy_config.api

import java.util.function.Function
import kotlin.enums.EnumEntries
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.util.ValidationResult.ErrorEntry.Type
import net.peanuuutz.tomlkt.TomlElement

public enum class FileType(suffix: String,
   encoder: Function<TomlElement, ValidationResult<String>>,
   decoder: Function<String, ValidationResult<TomlElement>>,
   encodeType: Type<String>,
   decodeType: Type<String>
) {
   TOML(
      ".toml",
      ConfigApiImpl.INSTANCE.me/fzzyhmstrs/fzzy_config/api/FileType##Lambda_0_133(ConfigApiImpl.INSTANCE),
      ConfigApiImpl.INSTANCE.me/fzzyhmstrs/fzzy_config/api/FileType##Lambda_1_133(ConfigApiImpl.INSTANCE),
      ValidationResult.ErrorEntry.Type<>("TOML Encoding Problem", false, false, false, 14, null),
      ValidationResult.ErrorEntry.Type<>("TOML Decoding Problem", false, false, false, 14, null)
   ),
   JSON(
      ".json",
      ConfigApiImpl.INSTANCE.me/fzzyhmstrs/fzzy_config/api/FileType##Lambda_2_133(ConfigApiImpl.INSTANCE),
      ConfigApiImpl.INSTANCE.me/fzzyhmstrs/fzzy_config/api/FileType##Lambda_3_133(ConfigApiImpl.INSTANCE),
      ValidationResult.ErrorEntry.Type<>("JSON Encoding Problem", false, false, false, 14, null),
      ValidationResult.ErrorEntry.Type<>("JSON Decoding Problem", false, false, false, 14, null)
   ),
   JSON5(
      ".json5",
      ConfigApiImpl.INSTANCE.me/fzzyhmstrs/fzzy_config/api/FileType##Lambda_4_133(ConfigApiImpl.INSTANCE),
      ConfigApiImpl.INSTANCE.me/fzzyhmstrs/fzzy_config/api/FileType##Lambda_5_133(ConfigApiImpl.INSTANCE),
      ValidationResult.ErrorEntry.Type<>("JSON5 Encoding Problem", false, false, false, 14, null),
      ValidationResult.ErrorEntry.Type<>("JSON5 Decoding Problem", false, false, false, 14, null)
   ),
   JSONC(
      ".jsonc",
      ConfigApiImpl.INSTANCE.me/fzzyhmstrs/fzzy_config/api/FileType##Lambda_4_133(ConfigApiImpl.INSTANCE),
      ConfigApiImpl.INSTANCE.me/fzzyhmstrs/fzzy_config/api/FileType##Lambda_5_133(ConfigApiImpl.INSTANCE),
      ValidationResult.ErrorEntry.Type<>("JSONC Encoding Problem", false, false, false, 14, null),
      ValidationResult.ErrorEntry.Type<>("JSONC Decoding Problem", false, false, false, 14, null)
   );

   private final val suffix: String
   private final val encoder: Function<TomlElement, ValidationResult<String>>
   private final val decoder: Function<String, ValidationResult<TomlElement>>
   internal final val encodeType: Type<String>
   internal final val decodeType: Type<String>

   init {
      this.suffix = suffix
      this.encoder = encoder
      this.decoder = decoder
      this.encodeType = encodeType
      this.decodeType = decodeType
   }

   public fun suffix(): String {
      return this.suffix
   }

   public fun encode(input: TomlElement): ValidationResult<String> {
      val var10000: Any = this.encoder.apply(input)
      return var10000 as ValidationResult<java.lang.String>
   }

   public fun decode(input: String): ValidationResult<TomlElement> {
      val var10000: Any = this.decoder.apply(input)
      return var10000 as ValidationResult<TomlElement>
   }

   @JvmStatic
   fun getEntries(): EnumEntries<FileType> {
      $ENTRIES
   }
}
