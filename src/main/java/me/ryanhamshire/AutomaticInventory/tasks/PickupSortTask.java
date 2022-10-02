package me.ryanhamshire.AutomaticInventory.tasks;

import me.ryanhamshire.AutomaticInventory.configuration.PlayerConfig;
import me.ryanhamshire.AutomaticInventory.listeners.SortInventoryListener;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class PickupSortTask implements Runnable {
	private final Player player;
	private final PlayerConfig playerConfig;
	private final Inventory playerInventory;

	public PickupSortTask(Player player, PlayerConfig playerConfig, Inventory playerInventory) {
		this.player = player;
		this.playerConfig = playerConfig;
		this.playerInventory = playerInventory;
	}

	@Override
	public void run() {
		if (this.playerConfig.firstEmptySlot == playerInventory.firstEmpty()) {
			this.playerConfig.firstEmptySlot = -1;
			return;
		}

		SortInventoryListener.sortPlayerIfEnabled(this.player, this.playerConfig, this.playerInventory);

		this.playerConfig.firstEmptySlot = -1;
	}
}
