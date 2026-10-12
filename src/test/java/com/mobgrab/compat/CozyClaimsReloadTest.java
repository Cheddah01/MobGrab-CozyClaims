package com.mobgrab.compat;

import java.net.URLClassLoader;
import java.util.concurrent.atomic.AtomicReference;
import java.util.Optional;
import java.util.UUID;
import java.lang.reflect.Proxy;
import java.util.logging.Logger;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.ServicesManager;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CozyClaimsReloadTest {
    @Test void pickupRecoversAfterClaimsClassLoaderReplacement() throws Exception {
        Map<Class<?>, Object> providers = new HashMap<>();
        var services = (ServicesManager) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{ServicesManager.class}, (p,m,a) -> {
            if (m.getName().equals("load")) return providers.get(a[0]);
            throw new AssertionError(m.getName());
        });
        var firstLoader = apiLoader();
        var replacementLoader = apiLoader();
        var firstType = firstLoader.loadClass("gg.cozycrafters.cozyclaims.api.CozyClaimsApi");
        var replacementType = replacementLoader.loadClass(firstType.getName());
        assertNotSame(firstType, replacementType);
        var currentLoader = new AtomicReference<ClassLoader>(firstLoader);
        UUID actor = UUID.randomUUID();
        register(providers, firstType, actor);
        var hook = new CozyClaimsHook(services, currentLoader::get, Logger.getAnonymousLogger());
        var world = (World) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{World.class}, (p,m,a) -> null);
        var location = new Location(world, 0, 64, 0);
        var player = (Player) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{Player.class}, (p,m,a) -> switch (m.getName()) {
            case "getUniqueId" -> actor;
            case "getLocation" -> location;
            default -> throw new AssertionError(m.getName());
        });
        assertTrue(hook.canGrab(player, location));
        // No pickup occurs during disable: the next click must detect the new loader.
        providers.remove(firstType);
        currentLoader.set(replacementLoader);
        assertFalse(hook.canGrab(player, location), "Deny until the new provider is registered");
        register(providers, replacementType, actor);
        assertNotNull(services.load(replacementType));
        assertTrue(hook.canGrab(player, location), "Owner pickup must recover without restarting MobGrab");
        // Even a still-registered provider must not be used while disabled.
        currentLoader.set(null);
        assertFalse(hook.canGrab(player, location));
        currentLoader.set(replacementLoader);
        assertTrue(hook.canGrab(player, location));
        register(providers, replacementType, UUID.randomUUID());
        assertFalse(hook.canGrab(player, location), "Foreign claims must remain protected after reload");
        currentLoader.set(new ClassLoader(null) {});
        assertFalse(hook.canGrab(player, location), "An incompatible reload must fail closed");
        currentLoader.set(replacementLoader);
        register(providers, replacementType, actor);
        assertTrue(hook.canGrab(player, location), "A later compatible reload must recover");
    }
    private static void register(Map<Class<?>, Object> providers, Class<?> type, UUID owner) throws Exception {
        Object claim = type.getClassLoader().loadClass("gg.cozycrafters.cozyclaims.api.ClaimView")
                .getConstructor(long.class, UUID.class, boolean.class).newInstance(1L, owner, false);
        Object api = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (p,m,a) -> switch(m.getName()) {
            case "isAvailable" -> true;
            case "claimAt" -> Optional.of(claim);
            default -> throw new AssertionError(m.getName());
        });
        providers.put(type, api);
    }
    private static ClassLoader apiLoader() {
        return new URLClassLoader(new java.net.URL[]{gg.cozycrafters.cozyclaims.api.CozyClaimsApi.class.getProtectionDomain().getCodeSource().getLocation()}, CozyClaimsReloadTest.class.getClassLoader()) {
            @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                if (!name.startsWith("gg.cozycrafters.cozyclaims.api.")) return super.loadClass(name, resolve);
                synchronized (getClassLoadingLock(name)) {
                    Class<?> type = findLoadedClass(name);
                    if (type == null) type = findClass(name);
                    if (resolve) resolveClass(type);
                    return type;
                }
            }
        };
    }
}
