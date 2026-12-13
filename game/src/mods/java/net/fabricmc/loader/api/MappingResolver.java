package net.fabricmc.loader.api;

public interface MappingResolver {
	String mapClassName(String namespace, String className);
	String unmapClassName(String targetNamespace, String className);
	String mapFieldName(String namespace, String owner, String name, String descriptor);
	String mapMethodName(String namespace, String owner, String name, String descriptor);
	String getCurrentRuntimeNamespace();
}
