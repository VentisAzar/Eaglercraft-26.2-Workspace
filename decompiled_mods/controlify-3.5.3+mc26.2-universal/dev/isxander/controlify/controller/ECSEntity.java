package dev.isxander.controlify.controller;

import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.Identifier;

public interface ECSEntity {
   Map<Identifier, ECSComponent> getAllComponents();

   <T extends ECSComponent> boolean setComponent(T component);

   boolean removeComponent(Identifier id);

   <T extends ECSComponent> Optional<T> getComponent(Identifier id);
}
