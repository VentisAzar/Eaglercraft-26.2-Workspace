package dev.architectury.registry.registries.options;

import net.minecraft.resources.Identifier;

public record DefaultIdRegistrarOption(Identifier defaultId) implements RegistrarOption {
}
