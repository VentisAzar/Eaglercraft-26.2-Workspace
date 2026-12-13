package com.electronwill.nightconfig.core.conversion;

public interface Converter<FieldType, ConfigValueType> {
   FieldType convertToField(ConfigValueType var1);

   ConfigValueType convertFromField(FieldType var1);
}
