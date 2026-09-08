package gg.cozycrafters.cozyclaims.api;
import java.util.UUID;
/** Test-only fixture; never bundled in MobGrab. */
public record ClaimView(long id, UUID owner, boolean adminClaim) {}
