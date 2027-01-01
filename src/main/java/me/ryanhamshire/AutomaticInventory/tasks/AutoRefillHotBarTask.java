package me.ryanhamshire.AutomaticInventory.tasks;

import me.ryanhamshire.AutomaticInventory.configuration.PlayerConfig;
import me.ryanhamshire.AutomaticInventory.messaging.Messages;
import me.ryanhamshire.AutomaticInventory.utilities.Chat;
import me.ryanhamshire.AutomaticInventory.utilities.ItemUtilities;
import me.ryanhamshire.AutomaticInventory.utilities.Level;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;

public class AutoRefillHotBarTask implements Runnable {
	private final Player player;
	private final PlayerInventory targetInventory;
	private final int slotToRefill;
	private final ItemStack stackToReplace;

	public AutoRefillHotBarTask(Player player, PlayerInventory targetInventory, int slotToRefill, ItemStack stackToReplace) {
		this.player = player;
		this.targetInventory = targetInventory;
		this.slotToRefill = slotToRefill;
		this.stackToReplace = stackToReplace;
	}

	@Override
	public void run() {
		var currentStack = this.targetInventory.getItem(this.slotToRefill);
		if (currentStack != null) {
			return;
		}

		ItemStack bestMatchStack = null;
		var bestMatchSlot = -1;
		var bestMatchStackSize = Integer.MAX_VALUE;
		for (var i = 0; i < 36; i++) {
			var itemInSlot = this.targetInventory.getItem(i);
			if (itemInSlot == null) {
				continue;
			}

			if (isSimilarIgnoringDamage(itemInSlot, this.stackToReplace)) {
				var stackSize = itemInSlot.getAmount();
				if (stackSize < bestMatchStackSize) {
					bestMatchStack = itemInSlot;
					bestMatchSlot = i;
					bestMatchStackSize = stackSize;
				}

				if (bestMatchStackSize == 1) {
					break;
				}
			}
		}

		if (bestMatchStack == null) {
			return;
		}

		this.targetInventory.setItem(this.slotToRefill, bestMatchStack);
		this.targetInventory.clear(bestMatchSlot);

		var playerConfig = PlayerConfig.fromPlayer(player);
		if (!playerConfig.hasReceivedRestackInfo()) {
			Chat.sendMessage(player, Level.Info, Messages.AutoRefillEducation);
			playerConfig.setReceivedRestackInfo(true);
		}
	}

	// isSimilar compares damage, so a fresh replacement never matches the
	// broken (fully damaged) stack being replaced
	private static boolean isSimilarIgnoringDamage(ItemStack a, ItemStack b) {
		return withoutDamage(a).isSimilar(withoutDamage(b));
	}

	private static ItemStack withoutDamage(ItemStack stack) {
		var clone = stack.clone();
		if (clone.getItemMeta() instanceof Damageable damageable) {
			damageable.setDamage(0);
			clone.setItemMeta(damageable);
		}
		return clone;
	}
}
