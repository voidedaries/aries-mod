package dev.voidedaries.aries.client.render.player;

import java.util.Map;
import java.util.UUID;

public final class PlayerAppearanceRegistry {

    private PlayerAppearanceRegistry() {}

    // client-side appearance overrides for trusted players.
    // these are intentionally not synced and only affect clients running Aries.
    public static final Map<UUID, PlayerAppearance> APPEARANCES = Map.of(
        UUID.fromString("9ec585c6-9393-49bb-88e8-41129022dad8"),
        new PlayerAppearance("VoidedAries", 1.5f, 1f, 1f, 1f, 1f),
        UUID.fromString("5e62bfe5-9e6e-49fa-b7f8-70ebefdb5f94"),
        new PlayerAppearance("Dokkan", 1f, 1f, 1f, 1f, -1f),
        UUID.fromString("705e727d-4244-4da9-ad55-b10d20749fbb"),
        new PlayerAppearance("LordOfSins", 0.1f, 1f, 1f, 1f, 1f)
    );

    public static PlayerAppearance get(UUID uuid) {
        return APPEARANCES.get(uuid);
    }

}
