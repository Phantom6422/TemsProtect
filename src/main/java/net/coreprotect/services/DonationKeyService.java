package net.coreprotect.services;

/**
 * Compatibility facade for upstream donation-key call sites.
 *
 * <p>TemsProtect is an internal build and has no donation or licence state.</p>
 */
public final class DonationKeyService {

    private DonationKeyService() {
        throw new IllegalStateException("Utility class");
    }

    public static void reset() {
    }
}
