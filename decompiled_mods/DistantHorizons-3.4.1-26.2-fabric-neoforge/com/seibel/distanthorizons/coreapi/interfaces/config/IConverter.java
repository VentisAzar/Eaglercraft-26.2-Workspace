package com.seibel.distanthorizons.coreapi.interfaces.config;

public interface IConverter<CoreType, ApiType> {
   CoreType convertToCoreType(ApiType var1);

   ApiType convertToApiType(CoreType var1);
}
