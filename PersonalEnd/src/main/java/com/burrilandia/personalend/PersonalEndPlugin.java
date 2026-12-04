package com.burrilandia.personalend;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.block.Biome;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.UUID;

public final class PersonalEndPlugin extends JavaPlugin implements Listener {

    private static final String WORLD_PREFIX = "personalend_";
    private static final int PLATFORM_X = 100;
    private static final int PLATFORM_Y = 49;
    private static final int PLATFORM_Z = 0;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("PersonalEnd activado. Cada jugador tendrá su propio End.");
    }

    @Override
    public void onDisable() {
        saveConfig();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPortal(PlayerPortalEvent event) {
        if (event.getCause() != PlayerPortalEvent.TeleportCause.END_PORTAL) {
            return;
        }

        World fromWorld = event.getFrom().getWorld();
        if (fromWorld == null) {
            return;
        }

        UUID playerId = event.getPlayer().getUniqueId();

        // Salida desde el End personal hacia el Overworld.
        if (isPersonalEnd(fromWorld)) {
            Location returnLocation = loadReturnLocation(playerId);
            if (returnLocation != null && returnLocation.getWorld() != null) {
                event.setTo(returnLocation);
            }
            return;
        }

        // Solo redirigir portales del Overworld. No tocar el Nether ni otros mundos.
        if (fromWorld.getEnvironment() != World.Environment.NORMAL) {
            return;
        }

        // Guardar el punto de entrada para que el jugador regrese al mismo lugar.
        saveReturnLocation(playerId, event.getFrom());

        try {
            World personalWorld = getOrCreatePersonalEnd(playerId);
            if (personalWorld == null) {
                event.setCancelled(true);
                event.getPlayer().sendMessage("§cNo se pudo cargar tu End personal. Avisa a un administrador.");
                return;
            }

            Location arrival = new Location(
                    personalWorld,
                    PLATFORM_X + 0.5,
                    PLATFORM_Y + 1.0,
                    PLATFORM_Z + 0.5,
                    event.getPlayer().getLocation().getYaw(),
                    0.0f
            );
            event.setTo(arrival);
            event.getPlayer().sendMessage("§5Has entrado a tu End personal.");
        } catch (Exception exception) {
            getLogger().severe("Error creando el End personal de " + event.getPlayer().getName()
                    + ": " + exception.getMessage());
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cHubo un error al preparar tu End. Avisa a un administrador.");
        }
    }

    private World getOrCreatePersonalEnd(UUID playerId) {
        String worldName = WORLD_PREFIX + playerId.toString().replace("-", "");
        File worldFolder = new File(Bukkit.getWorldContainer(), worldName);
        boolean isNewWorld = !worldFolder.exists();

        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            WorldCreator creator = new WorldCreator(worldName);
            creator.environment(World.Environment.THE_END);
            creator.generateStructures(true);
            world = Bukkit.createWorld(creator);
        }

        if (world == null) {
            return null;
        }

        if (isNewWorld) {
            createSafeArrivalPlatform(world);
            world.setSpawnLocation(PLATFORM_X, PLATFORM_Y + 1, PLATFORM_Z);
            if (world.getEnderDragonBattle() != null) {
                world.getEnderDragonBattle().setPreviouslyKilled(false);
            }
        }

        // Cargar el área central para que el combate vanilla del Dragón pueda inicializarse.
        world.getChunkAt(0, 0).load();
        return world;
    }

    private void createSafeArrivalPlatform(World world) {
        // Plataforma de obsidiana separada del centro donde aparece el Dragón.
        for (int x = PLATFORM_X - 2; x <= PLATFORM_X + 2; x++) {
            for (int z = PLATFORM_Z - 2; z <= PLATFORM_Z + 2; z++) {
                world.getBlockAt(x, PLATFORM_Y, z).setType(org.bukkit.Material.OBSIDIAN, false);
                for (int y = PLATFORM_Y + 1; y <= PLATFORM_Y + 3; y++) {
                    world.getBlockAt(x, y, z).setType(org.bukkit.Material.AIR, false);
                }
            }
        }
    }

    private boolean isPersonalEnd(World world) {
        return world.getEnvironment() == World.Environment.THE_END
                && world.getName().startsWith(WORLD_PREFIX);
    }

    private void saveReturnLocation(UUID playerId, Location location) {
        String path = "players." + playerId + ".return";
        getConfig().set(path + ".world", location.getWorld().getName());
        getConfig().set(path + ".x", location.getX());
        getConfig().set(path + ".y", location.getY());
        getConfig().set(path + ".z", location.getZ());
        getConfig().set(path + ".yaw", location.getYaw());
        getConfig().set(path + ".pitch", location.getPitch());
        saveConfig();
    }

    private Location loadReturnLocation(UUID playerId) {
        String path = "players." + playerId + ".return";
        String worldName = getConfig().getString(path + ".world");
        if (worldName == null) {
            return null;
        }

        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            world = Bukkit.getWorld(worldName);
        }
        if (world == null) {
            getLogger().warning("No se encontró el mundo de regreso '" + worldName
                    + "' para el jugador " + playerId);
            return null;
        }

        return new Location(
                world,
                getConfig().getDouble(path + ".x"),
                getConfig().getDouble(path + ".y"),
                getConfig().getDouble(path + ".z"),
                (float) getConfig().getDouble(path + ".yaw"),
                (float) getConfig().getDouble(path + ".pitch")
        );
    }
}
