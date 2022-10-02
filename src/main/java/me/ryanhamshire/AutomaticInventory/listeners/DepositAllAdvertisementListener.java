package me.ryanhamshire.AutomaticInventory.listeners;

import me.ryanhamshire.AutomaticInventory.configuration.Features;
import me.ryanhamshire.AutomaticInventory.configuration.PlayerConfig;
import me.ryanhamshire.AutomaticInventory.messaging.Messages;
import me.ryanhamshire.AutomaticInventory.utilities.Chat;
import me.ryanhamshire.AutomaticInventory.utilities.Level;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.PlayerInventory;

public class DepositAllAdvertisementListener implements Listener {
	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void onInventoryClose(InventoryCloseEvent event) {
		var bottomInventory = event.getView().getBottomInventory();
		if (bottomInventory.getType() != InventoryType.PLAYER) {
			return;
		}

		var holder = ((PlayerInventory)bottomInventory).getHolder();
		if (!(holder instanceof Player player)) {
			return;
		}

		var playerConfig = PlayerConfig.fromPlayer(player);

		if (player.getGameMode() != GameMode.CREATIVE && Math.random() < .1 && !playerConfig.isReceivedDepositAllInfo() && PlayerConfig.featureEnabled(Features.DepositAll, player)) {
			var topInventory = event.getView().getTopInventory();
			if (topInventory.getType() == InventoryType.CHEST) {
				Chat.sendMessage(player, Level.Instr, Messages.DepositAllAdvertisement);
				playerConfig.setReceivedDepositAllInfo(true);
			}
		}
	}
}
