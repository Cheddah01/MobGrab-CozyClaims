package com.mobgrab.compat;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.function.Supplier;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.plugin.java.JavaPlugin;

/** Uses only the public API, without requiring an unpublished compile-time JAR. */
public final class CozyClaimsHook {
    private final ServicesManager services;
    private final Supplier<ClassLoader> currentLoader;
    private ApiBinding binding;
    private final Logger log;
    private boolean failureReported;

    public CozyClaimsHook(JavaPlugin plugin) {
        this(plugin.getServer().getServicesManager(), () -> apiClassLoader(plugin), plugin.getLogger());
    }

    private static ClassLoader apiClassLoader(JavaPlugin plugin) {
        var claims = plugin.getServer().getPluginManager().getPlugin("CozyClaims");
        if (claims == null || !claims.isEnabled()) {
            return null;
        }
        return claims.getClass().getClassLoader();
    }

    CozyClaimsHook(ServicesManager services, ClassLoader loader, Logger log) {
        this(services, () -> loader, log);
    }

    CozyClaimsHook(ServicesManager services, Supplier<ClassLoader> currentLoader, Logger log) {
        this.services = services;
        this.currentLoader = currentLoader;
        this.log = log;
        ClassLoader loader = currentLoader.get();
        if (loader == null) {
            throw new IllegalStateException("Public CozyClaims must be enabled before MobGrab");
        }
        binding = bind(loader);
    }

    private static ApiBinding bind(ClassLoader loader) {
        try {
            Class<?> apiType = Class.forName("gg.cozycrafters.cozyclaims.api.CozyClaimsApi", true, loader);
            Class<?> view = Class.forName("gg.cozycrafters.cozyclaims.api.ClaimView", true, loader);
            return new ApiBinding(loader, apiType, apiType.getMethod("isAvailable"),
                    apiType.getMethod("claimAt", Location.class), view.getMethod("owner"),
                    view.getMethod("adminClaim"));
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new IllegalStateException("MobGrab requires the public CozyClaims API with claim ownership lookup", e);
        }
    }

    private record ApiBinding(ClassLoader loader, Class<?> apiType, Method available,
                              Method claimAt, Method owner, Method adminClaim) {}

    public boolean canGrab(Player player, Location mobLocation) {
        return pickupDenial(player, mobLocation) == null;
    }

    /** Null means allowed; otherwise describes the exact failed claim check. */
    public String pickupDenial(Player player, Location mobLocation) {
        try {
            // A hot reload replaces the API classes as well as the service provider.
            ClassLoader loader = currentLoader.get();
            if (loader == null) {
                binding = null;
                return "CLAIMS_DISABLED";
            }
            if (binding == null || binding.loader() != loader) {
                binding = null; // Never retain a stale binding if replacement fails.
                binding = bind(loader);
            }
            Object api = services.load(binding.apiType());
            if (api == null) return "CLAIMS_API_UNREGISTERED";
            if (!Boolean.TRUE.equals(binding.available().invoke(api))) return "CLAIMS_API_UNAVAILABLE";
            UUID actor = player.getUniqueId();
            String denial = locationDenial(api, actor, mobLocation);
            if (denial != null) {
                failureReported = false;
                return "MOB_LOCATION_" + denial;
            }
            denial = locationDenial(api, actor, player.getLocation());
            failureReported = false;
            return denial == null ? null : "PLAYER_LOCATION_" + denial;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            if (!failureReported) {
                log.warning("CozyClaims lookup failed; mob pickup is blocked: " + e);
                failureReported = true;
            }
            return "CLAIMS_LOOKUP_FAILED " + e.getClass().getSimpleName();
        }
    }

    private String locationDenial(Object api, UUID actor, Location location) throws ReflectiveOperationException {
        if (location == null || location.getWorld() == null) return "INVALID";
        Optional<?> claim = (Optional<?>) binding.claimAt().invoke(api, location);
        if (claim.isEmpty()) return null;
        if (!Boolean.FALSE.equals(binding.adminClaim().invoke(claim.get()))) return "ADMIN_CLAIM";
        Object owner = binding.owner().invoke(claim.get());
        return actor.equals(owner) ? null : "NOT_OWNER owner=" + owner;
    }
}
