package net.fabricmc.fabric.api.networking.v1;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class PayloadTypeRegistry {
	private static final PayloadTypeRegistry PLAY_S2C = new PayloadTypeRegistry();
	private static final PayloadTypeRegistry PLAY_C2S = new PayloadTypeRegistry();
	private static final PayloadTypeRegistry CONFIGURATION_S2C = new PayloadTypeRegistry();
	private static final PayloadTypeRegistry CONFIGURATION_C2S = new PayloadTypeRegistry();

	private PayloadTypeRegistry() {}

	public static PayloadTypeRegistry playS2C() {
		return PLAY_S2C;
	}

	public static PayloadTypeRegistry playC2S() {
		return PLAY_C2S;
	}

	public static PayloadTypeRegistry configurationS2C() {
		return CONFIGURATION_S2C;
	}

	public static PayloadTypeRegistry configurationC2S() {
		return CONFIGURATION_C2S;
	}

	public static PayloadTypeRegistry clientboundPlay() {
		return PLAY_S2C;
	}

	public static PayloadTypeRegistry serverboundPlay() {
		return PLAY_C2S;
	}

	public static PayloadTypeRegistry clientboundConfiguration() {
		return CONFIGURATION_S2C;
	}

	public static PayloadTypeRegistry serverboundConfiguration() {
		return CONFIGURATION_C2S;
	}

	public <T extends CustomPacketPayload> CustomPacketPayload.Type<T> register(CustomPacketPayload.Type<T> type, net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.FriendlyByteBuf, T> codec) {
		return type;
	}
}
