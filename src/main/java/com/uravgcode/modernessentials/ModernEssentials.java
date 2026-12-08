package com.uravgcode.modernessentials;

import com.github.retrooper.packetevents.PacketEvents;
import com.uravgcode.modernessentials.manager.ModuleManager;
import com.uravgcode.modernessentials.update.ConfigUpdater;
import com.uravgcode.modernessentials.update.UpdateChecker;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

@NullMarked
@SuppressWarnings("UnstableApiUsage")
public final class ModernEssentials extends JavaPlugin implements Listener {
    private static @Nullable ModernEssentials instance = null;

    private final ConfigUpdater configUpdater;
    private final ModuleManager moduleManager;

    public static ModernEssentials instance() {
        return Objects.requireNonNull(instance, "plugin not initialized");
    }

    public ModernEssentials() {
        configUpdater = new ConfigUpdater(this);
        moduleManager = new ModuleManager(this);
    }

    @Override
    public void onLoad() {
        ModernEssentials.instance = this;
        try {
            PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
            PacketEvents.getAPI().getSettings().reEncodeByDefault(false).checkForUpdates(false);
            PacketEvents.getAPI().load();
        } catch (Exception exception) {
            getComponentLogger().error("Failed to load PacketEvents API: {}", exception.getMessage());
        }
    }

    @Override
    public void onEnable() {
        try {
            PacketEvents.getAPI().init();
        } catch (Exception exception) {
            getComponentLogger().error("Failed to initialize PacketEvents API: {}", exception.getMessage());
        }

        getServer().getPluginManager().registerEvents(this, this);
        reload();
    }

    @Override
    public void onDisable() {
        try {
            PacketEvents.getAPI().terminate();
        } catch (Exception exception) {
            getComponentLogger().error("Failed to terminate PacketEvents API: {}", exception.getMessage());
        }
    }

    @EventHandler
    public void onServerLoad(ServerLoadEvent event) {
        if (event.getType() != ServerLoadEvent.LoadType.STARTUP) return;
        if (!getConfig().getBoolean("updates.check", true)) return;
        UpdateChecker.checkForUpdate(getComponentLogger());
    }

    public void reload() {
        saveDefaultConfig();
        reloadConfig();
        configUpdater.updateConfig();
        moduleManager.reloadModules();
    }
}
