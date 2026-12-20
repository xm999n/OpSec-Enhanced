package aurick.opsec.mod.mixin.client;

/**
 * Legacy placeholder. The Client Information Normalizer was removed; the outgoing
 * {@code ClientInformation} packet is no longer modified, so every field is sent exactly
 * as configured by the player.
 */
public final class ServerboundClientInformationPacketMixin {
    private ServerboundClientInformationPacketMixin() {}
}
