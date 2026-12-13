package mezz.jei.gui.config;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import net.mezzdev.config.api.value.IConfigValue;
import net.mezzdev.config.api.value.serializer.IDeserializeResult;
import net.mezzdev.config.gui.api.ConfigValueApplyMode;
import net.mezzdev.config.gui.api.ConfigValueEditorType;
import net.mezzdev.config.gui.api.IConfigScreenValue;
import net.mezzdev.config.gui.api.IConfigValueEditorSerializer;
import net.minecraft.network.chat.Component;

final class AlignmentConfigValueGuiAdapter implements IConfigScreenValue<Alignment> {
   public static final ConfigValueEditorType<Alignment> EDITOR_TYPE = ConfigValueEditorType.create("jei", "alignment");
   private static final IConfigValueEditorSerializer<Alignment> SERIALIZER = new AlignmentConfigValueGuiAdapter.AlignmentSerializer();
   private final String localizationKey;
   private final IConfigValue<HorizontalAlignment> horizontalAlignment;
   private final IConfigValue<VerticalAlignment> verticalAlignment;

   public AlignmentConfigValueGuiAdapter(
      String localizationKey, IConfigValue<HorizontalAlignment> horizontalAlignment, IConfigValue<VerticalAlignment> verticalAlignment
   ) {
      this.localizationKey = localizationKey;
      this.horizontalAlignment = horizontalAlignment;
      this.verticalAlignment = verticalAlignment;
   }

   public String getName() {
      return "alignment";
   }

   public String getLocalizationKey() {
      return this.localizationKey;
   }

   public Alignment getValue() {
      return Alignment.from((HorizontalAlignment)this.horizontalAlignment.get(), (VerticalAlignment)this.verticalAlignment.get());
   }

   public Alignment getDefaultValue() {
      return Alignment.from(
         (HorizontalAlignment)this.horizontalAlignment.getEditorInfo().getDefaultValue(),
         (VerticalAlignment)this.verticalAlignment.getEditorInfo().getDefaultValue()
      );
   }

   public boolean set(Alignment value) {
      if (!SERIALIZER.isValid(value)) {
         throw new IllegalArgumentException("Invalid alignment: " + value);
      }

      boolean horizontalChanged = this.horizontalAlignment.set(value.horizontalAlignment());
      boolean verticalChanged = this.verticalAlignment.set(value.verticalAlignment());
      return horizontalChanged || verticalChanged;
   }

   public Runnable addListener(Consumer<Alignment> listener) {
      Runnable removeHorizontalListener = this.horizontalAlignment.addListener(value -> listener.accept(this.getValue()));
      Runnable removeVerticalListener = this.verticalAlignment.addListener(value -> listener.accept(this.getValue()));
      return () -> {
         removeHorizontalListener.run();
         removeVerticalListener.run();
      };
   }

   public ConfigValueApplyMode getApplyMode() {
      return ConfigValueApplyMode.IMMEDIATE;
   }

   public IConfigValueEditorSerializer<Alignment> getSerializer() {
      return SERIALIZER;
   }

   private static final class AlignmentSerializer implements IConfigValueEditorSerializer<Alignment> {
      private static final List<Alignment> VALID_VALUES = List.of(Alignment.values());

      public String serialize(Alignment value) {
         return value.name();
      }

      public IDeserializeResult<Alignment> deserialize(String string) {
         string = string.trim();
         if (string.startsWith("\"") && string.endsWith("\"")) {
            string = string.substring(1, string.length() - 1);
         }

         try {
            return IDeserializeResult.success(Alignment.valueOf(string));
         } catch (IllegalArgumentException e) {
            return IDeserializeResult.failure("Invalid alignment name: %s".formatted(e.getMessage()));
         }
      }

      public boolean isValid(Alignment value) {
         return VALID_VALUES.contains(value);
      }

      public Optional<List<Alignment>> getAllValidValues() {
         return Optional.of(VALID_VALUES);
      }

      public String getValidValuesDescription() {
         return VALID_VALUES.toString();
      }

      public ConfigValueEditorType<Alignment> getEditorType() {
         return AlignmentConfigValueGuiAdapter.EDITOR_TYPE;
      }

      public Component getLocalizedValueName(String configValueLocalizationKey, Alignment value) {
         return Component.translatable("jei.config.value.Alignment." + value.name() + ".name");
      }
   }
}
