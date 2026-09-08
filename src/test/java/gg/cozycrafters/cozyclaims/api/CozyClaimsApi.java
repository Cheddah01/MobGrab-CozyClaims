package gg.cozycrafters.cozyclaims.api;
import java.util.Optional;
import org.bukkit.Location;
/** Test-only fixture for the public API surface used by the reflective adapter. */
public interface CozyClaimsApi {
    boolean isAvailable();
    Optional<ClaimView> claimAt(Location location);
}
