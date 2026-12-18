package net.fabricmc.fabric.api.client.particle.v1;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;

public interface ParticleProviderRegistry {
	static ParticleProviderRegistry getInstance() {
		return InstanceHolder.INSTANCE;
	}

	<T extends ParticleOptions> void register(ParticleType<T> type, ParticleProvider<T> provider);

	<T extends ParticleOptions> void register(ParticleType<T> type, PendingParticleFactory<T> factory);

	@FunctionalInterface
	interface PendingParticleFactory<T extends ParticleOptions> {
		ParticleProvider<T> create(SpriteSet sprites);
	}

	final class InstanceHolder {
		static final ParticleProviderRegistry INSTANCE = new ParticleProviderRegistry() {
			@Override
			public <T extends ParticleOptions> void register(ParticleType<T> type, ParticleProvider<T> provider) {}

			@Override
			public <T extends ParticleOptions> void register(ParticleType<T> type, PendingParticleFactory<T> factory) {}
		};
	}
}
