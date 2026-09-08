package com.mobgrab.compat;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.plugin.java.JavaPlugin;

/** Uses only the public API, without requiring an unpublished compile-time JAR. */
public final class CozyClaimsHook {
    private final ServicesManager services;
    private final Class<?> apiType;
    private final Method available;
    private final Method claimAt;
    private final Method owner;
    private final Method adminClaim;
    private final Logger log;
    private boolean failureReported;

    public CozyClaimsHook(JavaPlugin plugin) {
        this(plugin.getServer().getServicesManager(), apiClassLoader(plugin), plugin.getLogger());
    }

    private static ClassLoader apiClassLoader(JavaPlugin plugin) {
        var claims = plugin.getServer().getPluginManager().getPlugin("CozyClaims");
        if (claims == null || !claims.isEnabled()) {
            throw new IllegalStateException("Public CozyClaims must be enabled before MobGrab");
        }
        return claims.getClass().getClassLoader();
    }

    CozyClaimsHook(ServicesManager services, ClassLoader loader, Logger log) {
        this.services = services;
        this.log = log;
        try {
            apiType = Class.forName("gg.cozycrafters.cozyclaims.api.CozyClaimsApi", true, loader);
            Class<?> view = Class.forName("gg.cozycrafters.cozyclaims.api.ClaimView", true, loader);
            available = apiType.getMethod("isAvailable");
            claimAt = apiType.getMethod("claimAt", Location.class);
            owner = view.getMethod("owner");
            adminClaim = view.getMethod("adminClaim");
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new IllegalStateException("MobGrab requires the public CozyClaims API with claim ownership lookup", e);
        }
    }

    public boolean canGrab(Player player, Location mobLocation) {
        try {
            // Resolve the current provider each time: never trust a stale API after disable/reload.
            Object api = services.load(apiType);
            if (api == null || !Boolean.TRUE.equals(available.invoke(api))) return false;
            UUID actor = player.getUniqueId();
            boolean allowed = ownsOrWilderness(api, actor, mobLocation)
                    && ownsOrWilderness(api, actor, player.getLocation());
            failureReported = false;
            return allowed;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            if (!failureReported) {
                log.warning("CozyClaims lookup failed; mob pickup is blocked: " + e);
                failureReported = true;
            }
            return false;
        }
    }

    private boolean ownsOrWilderness(Object api, UUID actor, Location location) throws ReflectiveOperationException {
        if (location == null || location.getWorld() == null) return false;
        Optional<?> claim = (Optional<?>) claimAt.invoke(api, location);
        if (claim.isEmpty()) return true;
        return Boolean.FALSE.equals(adminClaim.invoke(claim.get()))
                && actor.equals(owner.invoke(claim.get()));
    }
}
