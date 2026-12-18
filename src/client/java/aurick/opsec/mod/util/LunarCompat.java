package aurick.opsec.mod.util;

import aurick.opsec.mod.config.OpsecConfig;
import aurick.opsec.mod.config.SpoofSettings;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;*/
//?} else {
import net.minecraft.resources.ResourceLocation;
//?}

import java.util.Set;

/**
 * Runtime hooks for Lunar Client's Ichor/Fabric pipeline.
 *
 * <p>Lunar is itself a modded client: its built-in Apollo/cosmetics layer speaks its own
 * plugin channels ({@code lunarclient:pm}, {@code lunar:apollo}, {@code apollo:json}).
 * OpSec's channel filter treats every non-whitelisted namespace as a user mod channel,
 * which would drop Lunar's own traffic and break cosmetics/Apollo even while the client
 * is still advertising the real Lunar brand. Treat those channels as part of the client
 * when we are actually running under Lunar and the active spoof mode keeps a Lunar brand
 * (fabric mode, or spoofing as Lunar Client); a plain vanilla/Badlion spoof still blocks
 * them so the client stays fully hidden.</p>
 */
public final class LunarCompat {
    private static final String ICHOR_API_CLASS = "com.moonsworth.lunar.ichor.api.IchorAPI";
    private static final String ICHOR_API_RESOURCE = "com/moonsworth/lunar/ichor/api/IchorAPI.class";

    /** Channels Lunar Client itself registers on the game connection. */
    private static final Set<String> NATIVE_CHANNELS = Set.of(
            "lunarclient:pm",
            "lunar:apollo",
            "apollo:json"
    );

    private static final boolean RUNNING_ON_LUNAR = detectLunar();

    private LunarCompat() {}

    private static boolean detectLunar() {
        ClassLoader[] candidates = {
                LunarCompat.class.getClassLoader(),
                Thread.currentThread().getContextClassLoader(),
                ClassLoader.getSystemClassLoader()
        };
        for (ClassLoader loader : candidates) {
            if (loader == null) continue;
            try {
                if (loader.getResource(ICHOR_API_RESOURCE) != null) return true;
            } catch (Throwable ignored) {}
            try {
                Class.forName(ICHOR_API_CLASS, false, loader);
                return true;
            } catch (Throwable ignored) {}
        }
        return false;
    }

    /** True when the game was launched by Lunar Client's Ichor loader. */
    public static boolean isRunningOnLunar() {
        return RUNNING_ON_LUNAR;
    }

    /**
     * Whether a channel id belongs to Lunar Client itself and should pass through
     * instead of being filtered as a mod channel. Only true under Lunar, and only while
     * the active mode is consistent with advertising Lunar.
     */
    //? if >=1.21.11 {
    /*public static boolean isAllowedNativeChannel(Identifier channel) {*/
    //?} else {
    public static boolean isAllowedNativeChannel(ResourceLocation channel) {
    //?}
        if (!RUNNING_ON_LUNAR || channel == null) return false;
        if (!NATIVE_CHANNELS.contains(channel.toString())) return false;
        return shouldPreserveNativeChannels();
    }

    private static boolean shouldPreserveNativeChannels() {
        SpoofSettings settings = OpsecConfig.getInstance().getSettings();
        if (!settings.isSpoofAsVanilla()) return true;
        return settings.getBrandOverride() == SpoofSettings.BrandOverride.LUNAR_CLIENT;
    }
}
