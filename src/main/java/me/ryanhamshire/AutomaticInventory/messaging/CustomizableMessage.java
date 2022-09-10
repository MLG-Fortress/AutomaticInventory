package me.ryanhamshire.AutomaticInventory.messaging;

import me.ryanhamshire.AutomaticInventory.messaging.Messages;

public class CustomizableMessage {
	public Messages id;
	public String text;
	public String notes;

	public CustomizableMessage(Messages id, String text, String notes) {
		this.id = id;
		this.text = text;
		this.notes = notes;
	}
}
