package mezz.jei.library.config;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import mezz.jei.common.config.legacy.LegacyConfigValueMigrator;
import mezz.jei.common.config.legacy.LegacyModNameFormatSerializer;
import mezz.jei.common.util.function.CachedSupplierTransformer;
import net.mezzdev.config.api.schema.builder.IConfigCategoryBuilder;
import net.mezzdev.config.api.schema.builder.IConfigSchemaBuilder;
import net.mezzdev.config.api.value.IConfigValue;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class ModIdFormatConfig implements IModIdFormatConfig {
   private static final List<ChatFormatting> validModNameFormats = Arrays.stream(ChatFormatting.values())
      .filter(chatFormatting -> chatFormatting != ChatFormatting.RESET)
      .toList();
   private static final LegacyModNameFormatSerializer LEGACY_SERIALIZER = new LegacyModNameFormatSerializer(validModNameFormats);
   protected static final List<ChatFormatting> defaultModNameFormat = List.of(ChatFormatting.BLUE, ChatFormatting.ITALIC);
   public static final String MOD_NAME_FORMAT_CODE = "%MODNAME%";
   private final Supplier<Component> modNameFormat;
   private final IConfigValue<List<ChatFormatting>> configValue;
   private @Nullable Component cachedOverride;

   public ModIdFormatConfig(IConfigSchemaBuilder builder) {
      IConfigCategoryBuilder modName = builder.addCategory("modName");
      this.configValue = modName.addEnumList("modNameFormat", defaultModNameFormat, validModNameFormats).build();
      this.modNameFormat = new CachedSupplierTransformer<>(this.configValue::get, ModIdFormatConfig::toFormatString);
   }

   public ModIdFormatConfig(IConfigSchemaBuilder builder, List<Path> legacyPaths) {
      this(builder);
      LegacyConfigValueMigrator.register(builder, legacyPaths, this.configValue, "modName", "modNameFormat", LEGACY_SERIALIZER);
   }

   private static Component toFormatString(List<ChatFormatting> values) {
      return values.isEmpty() ? Component.empty() : Component.literal("%MODNAME%").withStyle(values.toArray(ChatFormatting[]::new));
   }

   private Component getOverride() {
      if (this.cachedOverride == null) {
         this.cachedOverride = ModIdFormatDetectionHelper.detectModNameTooltipFormatting();
      }

      return this.cachedOverride;
   }

   @Override
   public final Component getModNameFormat() {
      Component override = this.getOverride();
      return !override.getString().isEmpty() ? override : this.modNameFormat.get();
   }

   @Override
   public final boolean isModNameFormatOverrideActive() {
      return !this.getOverride().getString().isEmpty();
   }

   public static Component detectModNameTooltipFormatting(List<Component> tooltip) {
      if (tooltip.size() <= 1) {
         return Component.empty();
      }

      for (int lineNum = 1; lineNum < tooltip.size(); lineNum++) {
         Component line = tooltip.get(lineNum);
         Component result = detectModNameTooltipFormatting(line);
         if (!result.getString().isEmpty()) {
            return result;
         }
      }

      return Component.empty();
   }

   private static Component detectModNameTooltipFormatting(Component line) {
      return StyledTextHelper.replaceFirst(line, "Minecraft", Component.literal("%MODNAME%")).orElseGet(Component::empty);
   }

   public static Component replaceModNameFormatCode(Component format, String modName) {
      return StyledTextHelper.replaceFirst(format, "%MODNAME%", Component.literal(modName)).orElseGet(() -> format.copy().append(Component.literal(modName)));
   }
}
