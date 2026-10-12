package com.mobgrab.compat;

import com.mobgrab.listener.PickupListener;
import gg.cozycrafters.cozyclaims.api.ClaimView;
import gg.cozycrafters.cozyclaims.api.CozyClaimsApi;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.ServicesManager;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CozyClaimsHookTest {
    private final UUID actor = UUID.randomUUID();
    private final World world = proxy(World.class, (p, m, a) -> null);
    private final Location inside = new Location(world, 5, 65, 5);
    private final Location outside = new Location(world, 20, 65, 5);
    private Location playerLocation = inside;
    private ClaimView claim;
    private boolean available = true;
    private boolean throwsOnLookup;
    private CozyClaimsApi provider = new CozyClaimsApi() {
        public boolean isAvailable() { return available; }
        public Optional<ClaimView> claimAt(Location location) {
            if (throwsOnLookup) throw new IllegalStateException("offline");
            return location.getBlockX() < 10 ? Optional.ofNullable(claim) : Optional.empty();
        }
    };
    private final ServicesManager services = proxy(ServicesManager.class, (p, m, a) -> {
        assertEquals("load", m.getName());
        assertEquals(CozyClaimsApi.class, a[0]);
        return provider;
    });
    private final Player player = proxy(Player.class, (p, m, a) -> switch (m.getName()) {
        case "getUniqueId" -> actor;
        case "getLocation" -> playerLocation;
        case "hasPermission", "isOp" -> true;
        default -> throw new AssertionError("Unexpected player call: " + m.getName());
    });
    private final CozyClaimsHook hook = new CozyClaimsHook(services, getClass().getClassLoader(), Logger.getAnonymousLogger());

    @Test void wildernessAllowed() { assertTrue(hook.canGrab(player, inside)); }
    @Test void ownerAllowed() {
        claim = new ClaimView(1, actor, false);
        assertTrue(hook.canGrab(player, inside));
    }
    @Test void foreignClaimDeniedRegardlessOfPermissions() {
        claim = new ClaimView(1, UUID.randomUUID(), false);
        assertFalse(hook.canGrab(player, inside));
    }
    @Test void cannotReachIntoForeignClaim() {
        claim = new ClaimView(1, UUID.randomUUID(), false);
        playerLocation = outside;
        assertFalse(hook.canGrab(player, inside));
    }
    @Test void cannotReachOutOfForeignClaim() {
        claim = new ClaimView(1, UUID.randomUUID(), false);
        assertFalse(hook.canGrab(player, outside));
    }
    @Test void adminClaimDeniedEvenWithOwner() {
        claim = new ClaimView(1, actor, true);
        assertFalse(hook.canGrab(player, inside));
    }
    @Test void unownedClaimDenied() {
        claim = new ClaimView(1, null, false);
        assertFalse(hook.canGrab(player, inside));
    }
    @Test void unavailableApiDenied() {
        available = false;
        assertFalse(hook.canGrab(player, outside));
    }
    @Test void providerRemovalIsNotCached() {
        assertTrue(hook.canGrab(player, inside));
        provider = null;
        assertFalse(hook.canGrab(player, inside));
    }
    @Test void lookupExceptionDenied() {
        throwsOnLookup = true;
        assertFalse(hook.canGrab(player, inside));
    }
    @Test void invalidLocationDenied() {
        assertFalse(hook.canGrab(player, new Location(null, 5, 65, 5)));
    }
    @Test void diagnosticReasonsDistinguishApiAndBothClaimLocations() {
        available = false;
        assertEquals("CLAIMS_API_UNAVAILABLE", hook.pickupDenial(player, inside));
        available = true;
        var savedProvider = provider;
        provider = null;
        assertEquals("CLAIMS_API_UNREGISTERED", hook.pickupDenial(player, inside));
        provider = savedProvider;
        claim = new ClaimView(1, UUID.randomUUID(), false);
        assertTrue(hook.pickupDenial(player, inside).startsWith("MOB_LOCATION_NOT_OWNER"));
        assertTrue(hook.pickupDenial(player, outside).startsWith("PLAYER_LOCATION_NOT_OWNER"));
        claim = new ClaimView(1, actor, false);
        assertNull(hook.pickupDenial(player, inside));
    }

    @Test void nonAdminCannotStartPickupDiagnostics() {
        var sender = proxy(org.bukkit.command.CommandSender.class, (p, m, a) -> {
            if (m.getName().equals("hasPermission")) return false;
            if (m.getName().equals("sendMessage")) return null;
            throw new AssertionError("Unexpected call: " + m.getName());
        });
        assertTrue(new com.mobgrab.command.MobGrabCommand(null)
                .onCommand(sender, null, "mobgrab", new String[]{"debugpickup", "Owner"}));
    }

    @Test void absentPublicApiFailsInitialization() {
        assertThrows(IllegalStateException.class, () -> new CozyClaimsHook(services, new ClassLoader(null) {}, Logger.getAnonymousLogger()));
    }
    @Test void cancelledInteractionNeverReachesPickupLogic() throws Exception {
        var entity = proxy(LivingEntity.class, (p, m, a) -> { throw new AssertionError("Mob must not be touched"); });
        var event = new PlayerInteractEntityEvent(player, entity, EquipmentSlot.HAND);
        event.setCancelled(true);
        new PickupListener(null).onPlayerInteractEntity(event);
        assertTrue(event.isCancelled());
        var handler = PickupListener.class.getMethod("onPlayerInteractEntity", PlayerInteractEntityEvent.class).getAnnotation(EventHandler.class);
        assertTrue(handler.ignoreCancelled());
        assertEquals(EventPriority.HIGHEST, handler.priority());
    }

    @Test void updateCommandDoesNotDownloadOrTouchPlugin() {
        var messages = new java.util.ArrayList<net.kyori.adventure.text.Component>();
        var sender = proxy(org.bukkit.command.CommandSender.class, (p, m, a) -> {
            if (m.getName().equals("hasPermission")) return true;
            if (m.getName().equals("sendMessage")) {
                messages.add((net.kyori.adventure.text.Component) a[0]);
                return null;
            }
            throw new AssertionError("Unexpected updater call: " + m.getName());
        });
        assertTrue(new com.mobgrab.command.MobGrabCommand(null).onCommand(sender, null, "mobgrab", new String[]{"update"}));
        assertEquals(1, messages.size());
        assertTrue(((net.kyori.adventure.text.TextComponent) messages.getFirst()).content().contains("Automatic updates are disabled"));
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }
}
