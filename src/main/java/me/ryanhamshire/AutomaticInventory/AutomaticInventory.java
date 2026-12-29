package me.ryanhamshire.AutomaticInventory;

import me.ryanhamshire.AutomaticInventory.commands.*;
import me.ryanhamshire.AutomaticInventory.configuration.Features;
import me.ryanhamshire.AutomaticInventory.configuration.GlobalConfig;
import me.ryanhamshire.AutomaticInventory.configuration.PlayerConfig;
import me.ryanhamshire.AutomaticInventory.hooks.LWCHook;
import me.ryanhamshire.AutomaticInventory.listeners.*;
import me.ryanhamshire.AutomaticInventory.messaging.LocalizedMessages;
import org.bstats.bukkit.Metrics;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.logging.Logger;

public class AutomaticInventory extends JavaPlugin {
	public static AutomaticInventory instance;
	public static Logger log;

	public void onEnable() {
		log = getLogger();
		instance = this;

		var dataFolder = this.initializeDataFolder();
		GlobalConfig.initialize(dataFolder);
		LocalizedMessages.initialize(dataFolder);

		var playerConfigFolder = this.initializePlayerConfigFolder();
		PlayerConfig.initialize(playerConfigFolder);

		for (Player player : this.getServer().getOnlinePlayers()) {
			PlayerConfig.initializePlayer(player);
		}

		var pluginManager = this.getServer().getPluginManager();
		pluginManager.registerEvents(new ConfigurationListener(), this);
		pluginManager.registerEvents(new DepositAllAdvertisementListener(), this);
		pluginManager.registerEvents(new QuickDepositListener(), this);
		pluginManager.registerEvents(new RefillStacksListener(), this);
		pluginManager.registerEvents(new SortChestsListener(), this);
		pluginManager.registerEvents(new SortInventoryListener(), this);

		this.registerCommand("autorefill", new AutoRefillCommand());
		this.registerCommand("autosort", new AutoSortCommand());
		this.registerCommand("depositall", new DepositAllCommand());
		this.registerCommand("quickdeposit", new QuickDepositCommand());

		if (pluginManager.getPlugin("LWC") != null) {
			LWCHook.enable();
		}

		try {
			new Metrics(this, 3547);
		} catch (Throwable ignored) {
		}
	}

	private <T extends AutomaticInventoryCommand> void registerCommand(String commandName, T command) {
		var pluginCommand = this.getCommand(commandName);
		if (pluginCommand == null) {
			return;
		}

		pluginCommand.setExecutor(command);
		pluginCommand.setTabCompleter(command);
	}

	public void onDisable() {
		for (Player player : this.getServer().getOnlinePlayers()) {
			var data = PlayerConfig.fromPlayer(player);
			data.saveChanges();
			data.waitForSaveComplete();
		}

		log.info("AutomaticInventory disabled.");
	}

	public static boolean hasPermission(Features feature, Player player) {
		return switch (feature) {
			case SortInventory -> player.hasPermission("automaticinventory.sortinventory");
			case SortChests -> player.hasPermission("automaticinventory.sortchests");
			case RefillStacks -> player.hasPermission("automaticinventory.refillstacks");
			case QuickDeposit -> player.hasPermission("automaticinventory.quickdeposit");
			case DepositAll -> player.hasPermission("automaticinventory.depositall");
		};
	}

	private File initializeDataFolder() {
		var dataFolder = this.getDataFolder();
		//the 4.0.0 build used the lowercase plugin name, so its data folder is lowercase
		var oldDataFolder = new File(dataFolder.getParentFile(), "automaticinventory");
		if (isDistinctFolder(oldDataFolder, dataFolder)) {
			if (!dataFolder.exists()) {
				AutomaticInventory.log.info("Migrating config folder...");
				if (oldDataFolder.renameTo(dataFolder)) {
					AutomaticInventory.log.info("Migrated config folder successfully.");
					return dataFolder;
				}
				AutomaticInventory.log.warning("Failed to migrate config folder!");
			} else {
				copyMissingFiles(oldDataFolder, dataFolder);
			}
		}
		if (!dataFolder.exists() && !dataFolder.mkdirs()) {
			AutomaticInventory.log.warning("Could not create config directory.");
		}

		return dataFolder;
	}

	private File initializePlayerConfigFolder() {
		var dataFolder = this.getDataFolder();
		var playerConfigFolder = new File(dataFolder.getPath() + File.separator + "PlayerConfig");
		//the 2.x line stored per-player files under PlayerData, with the same file names and keys
		var oldPlayerDataFolder = new File(dataFolder.getPath() + File.separator + "PlayerData");
		if (oldPlayerDataFolder.isDirectory()) {
			if (!playerConfigFolder.exists() && oldPlayerDataFolder.renameTo(playerConfigFolder)) {
				AutomaticInventory.log.info("Migrated PlayerData folder to PlayerConfig.");
			} else {
				copyMissingFiles(oldPlayerDataFolder, playerConfigFolder);
			}
		}
		if (!playerConfigFolder.exists() && !playerConfigFolder.mkdirs()) {
			AutomaticInventory.log.warning("Could not create player config directory.");
		}

		return playerConfigFolder;
	}

	//true when oldFolder exists and is not the same folder as newFolder on a case-insensitive filesystem
	private static boolean isDistinctFolder(File oldFolder, File newFolder) {
		try {
			return oldFolder.isDirectory() && !oldFolder.getCanonicalFile().equals(newFolder.getCanonicalFile());
		} catch (IOException e) {
			return false;
		}
	}

	//copies files from the old folder that the new folder does not have yet, never overwriting
	private static void copyMissingFiles(File oldFolder, File newFolder) {
		var files = oldFolder.listFiles();
		if (files == null) {
			return;
		}
		if (!newFolder.exists() && !newFolder.mkdirs()) {
			AutomaticInventory.log.warning("Could not create directory " + newFolder.getPath() + " for migration.");
			return;
		}
		for (var file : files) {
			var target = new File(newFolder, file.getName());
			if (file.isDirectory()) {
				copyMissingFiles(file, target);
			} else if (!target.exists()) {
				try {
					Files.copy(file.toPath(), target.toPath());
					AutomaticInventory.log.info("Migrated " + file.getPath() + " to " + target.getPath() + ".");
				} catch (IOException e) {
					AutomaticInventory.log.warning("Failed to migrate " + file.getPath() + ": " + e.getMessage());
				}
			}
		}
	}
}
