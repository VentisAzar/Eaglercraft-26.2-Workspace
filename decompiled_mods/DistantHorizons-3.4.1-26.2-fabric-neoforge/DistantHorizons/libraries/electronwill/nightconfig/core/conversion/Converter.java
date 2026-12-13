package DistantHorizons.libraries.electronwill.nightconfig.core.conversion;

@Deprecated
public interface Converter<FieldType, ConfigValueType> {
   FieldType convertToField(ConfigValueType var1);

   ConfigValueType convertFromField(FieldType var1);
}
