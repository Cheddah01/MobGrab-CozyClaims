package com.mobgrab;

import com.mobgrab.command.MobGrabCommand;
import com.mobgrab.compat.GeyserSupport;
import com.mobgrab.compat.ProtectionManager;
import com.mobgrab.config.ConfigManager;
import com.mobgrab.gui.MobToggleGUI;
import com.mobgrab.listener.PickupListener;
import com.mobgrab.listener.PlaceListener;
import com.mobgrab.preset.PresetManager;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class MobGrab extends JavaPlugin {

    private static MobGrab instance;

    public static final NamespacedKey MOB_DATA_KEY = new NamespacedKey("mobgrab", "mob_data");
    public static final NamespacedKey MOB_TYPE_KEY = new NamespacedKey("mobgrab", "mob_type");
    public static final NamespacedKey MOB_STACK_KEY = new NamespacedKey("mobgrab", "mob_stack");

    public static final NamespacedKey CV_VILLAGER_KEY = new NamespacedKey("clickvillagers", "villager");
    public static final NamespacedKey CV_TYPE_KEY = new NamespacedKey("clickvillagers", "type");
    public static final NamespacedKey CV_NBT_KEY = new NamespacedKey("clickvillagers", "nbt");

    private com.mobgrab.diagnostics.PickupDiagnostics pickupDiagnostics;
    private ConfigManager configManager;
    private MobToggleGUI mobToggleGUI;
    private GeyserSupport geyserSupport;
    private ProtectionManager protectionManager;
    private PresetManager presetManager;

    @Override
    public void onLoad() {
        // WG flags have to be registered before WorldGuard enables; skip if it's not installed
        try {
            Class.forName("com.sk89q.worldguard.WorldGuard");
            com.mobgrab.compat.MobGrabFlags.register(getLogger());
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
        }
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        pickupDiagnostics = new com.mobgrab.diagnostics.PickupDiagnostics(getLogger());
        configManager = new ConfigManager(this);
        mobToggleGUI = new MobToggleGUI(this);
        geyserSupport = new GeyserSupport(this);
        protectionManager = new ProtectionManager(this);
        presetManager = new PresetManager(this);

        getServer().getPluginManager().registerEvents(new PickupListener(this), this);
        getServer().getPluginManager().registerEvents(new PlaceListener(this), this);
        getServer().getPluginManager().registerEvents(new com.mobgrab.listener.ItemFireproofListener(this), this);
        getServer().getPluginManager().registerEvents(mobToggleGUI, this);

        // Mobs placed from old preset items are still frozen in the world; wake them as they load.
        var frozenMobs = new com.mobgrab.listener.FrozenMobListener(getLogger(),
                () -> getConfig().getBoolean("wake-noai-mobs", true));
        getServer().getPluginManager().registerEvents(frozenMobs, this);
        getServer().getScheduler().runTask(this, frozenMobs::sweepLoadedWorlds);

        var cmd = getCommand("mobgrab");
        if (cmd != null) {
            var handler = new MobGrabCommand(this);
            cmd.setExecutor(handler);
            cmd.setTabCompleter(handler);
        }

        getLogger().info("MobGrab v" + getPluginMeta().getVersion() + " enabled"
                + (geyserSupport.isAvailable() ? " (Geyser support active)" : "") + ".");
    }

    @Override
    public void onDisable() {
        if (pickupDiagnostics != null) pickupDiagnostics.clear();
        instance = null;
    }

    public static MobGrab getInstance() {
        return instance;
    }

    public com.mobgrab.diagnostics.PickupDiagnostics getPickupDiagnostics() {
        return pickupDiagnostics;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public MobToggleGUI getMobToggleGUI() {
        return mobToggleGUI;
    }

    public GeyserSupport getGeyserSupport() {
        return geyserSupport;
    }

    public ProtectionManager getProtectionManager() {
        return protectionManager;
    }

    public PresetManager getPresetManager() {
        return presetManager;
    }
}
