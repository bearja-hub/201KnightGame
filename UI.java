// CSE201
// Project: Knight Game
// Team: Aidan Hageman, Will Myers, Joey Bear

import java.util.Scanner;
import java.util.Set;

/**
 * Text interface for A Knight in the Castle. For now it shows off the
 * commands using the Starting Room, the only room built so far.
 */
public class UI {
	private static Set<String> NEEDS_TARGET = Set.of("pick", "use", "read", "answer", "door");
	private static Set<String> NEEDS_LOOK = Set.of("search", "doors", "pick", "use", "read", "answer", "door");

	private Scanner kb = new Scanner(System.in);
	private character player;
	private StartingRoom room;
	private boolean hasQuit;

	public UI(character player, StartingRoom room) {
		this.player = player;
		this.room = room;
	}

	// Output
	public void displayMessage(String message) {
		System.out.println(message);
	}

	public void displayStatus(character character) {
		displayMessage("--- Status ---");
		displayMessage("Health: " + character.getHealth() + "/" + character.getMaxHealth());
		displayMessage("Room: " + character.getCurrentRoom());
		displayMessage("Weapon: " + character.getCurrentWeapon());
		displayMessage("Armor: " + character.getCurrentArmor());
	}

	public void displayRoom(Room room) {
		displayMessage("--- " + room.getRoomName() + " ---");
	}

	public void displayMenu() {
		displayMessage("""
			--- Commands ---
			help              show this list
			status            show health, room, and gear
			inventory         show the items you are carrying
			look              explore the current room
			search            search the room for secrets
			doors             count and describe the doors here
			read <name>       read a book or writing
			answer <text>     answer a riddle
			pick <item>       pick up an item
			use <item>        use an item, like a key on a door
			door <number>     go through a door
			quit              leave the game""");
	}

	public void displayInventory(character character) {
		if (character.getInventory().isEmpty()) {
			displayMessage("You are not carrying anything.");
			return;
		}
		displayMessage("--- Inventory ---");
		character.getInventory().forEach(item -> displayMessage("- " + item));
	}

	// Input
	public String getInput() {
		System.out.print("> ");
		return kb.hasNextLine() ? kb.nextLine().trim() : "quit";
	}

	public boolean hasQuit() {
		return hasQuit;
	}

	/**
	 * Runs and processes only the first word of the command. Every word after the first word is what the command is using.
	 */
	public void processCommand(String command) {
		if (command == null || command.isBlank()) {
			displayMessage("Type a command, or \"help\" to see the list.");
			return;
		}

		String[] parts = command.trim().split("\\s+", 2);
		String action = parts[0].toLowerCase();
		String target = parts.length > 1 ? parts[1] : "";

		// The player has to look around before doing anything in the room
		if (!room.isExplored() && NEEDS_LOOK.contains(action)) {
			displayMessage("You have not looked around yet. Try \"look\".");
			return;
		}

		if (target.isEmpty() && NEEDS_TARGET.contains(action)) {
			displayMessage("\"" + action + "\" needs more detail. Type \"help\" to see how to use it.");
			return;
		}

		switch (action) {
			case "help" -> displayMenu();
			case "status" -> displayStatus(player);
			case "inventory" -> displayInventory(player);
			case "look" -> room.explore();
			case "search" -> room.searchForSecrets();
			case "doors" -> showDoors();
			case "read" -> readThing(target);
			case "answer" -> answerRiddle(target);
			case "pick" -> pickUpItem(target);
			case "use" -> useItem(target);
			case "door" -> goThroughDoor(target);
			case "quit" -> hasQuit = true;
			default -> displayMessage("Unknown command: " + parts[0] + ". Type \"help\" to see the list.");
		}
	}

	// Only describes how the door looks, so it never hints at what is behind it
	private void showDoors() {
		displayMessage("You see 1 door:");
		displayMessage("1. A heavy oak door bound with iron");
	}

	private void readThing(String name) {
		String text = room.read(name);
		displayMessage(text != null ? text : "You do not see " + name + " to read here.");
	}

	private void answerRiddle(String answer) {
		if (!room.trySecret(answer)) {
			displayMessage("That is not the right answer.");
		}
	}

	private void pickUpItem(String itemName) {
		String item = room.takeItem(itemName);
		if (item == null) {
			displayMessage("You do not see " + itemName + " here.");
		} else {
			player.pickUp(item);
		}
	}

	private void useItem(String itemName) {
		Door door = room.getDoors().get(0);
		for (String item : player.getInventory()) {
			if (item.equalsIgnoreCase(itemName)) {
				displayMessage("You use the " + item + ".");
				if (door.isLocked() && door.unlockWithKey(item)) {
					displayMessage("The door unlocks.");
				}
				return;
			}
		}
		displayMessage("You are not carrying " + itemName + ".");
	}

	private void goThroughDoor(String doorNumber) {
		if (!doorNumber.equals("1")) {
			displayMessage("There is no door " + doorNumber + " here.");
			return;
		}

		Door door = room.getDoors().get(0);
		door.enter(player);
		if (!door.isLocked()) {
			displayMessage("The door swings open and you step through.");
			displayMessage("\n (End of demo)");
			hasQuit = true;
		}
	}

	public static void main(String[] args) {
		character knight = new character("Knight", "Starting Room");
		StartingRoom startingRoom = new StartingRoom();
		UI ui = new UI(knight, startingRoom);

		ui.displayMessage("Welcome to A Knight in the Castle!");
		ui.displayMessage("After a long battle, you wake inside a mysterious castle.");
		ui.displayMessage("Explore, solve its puzzles, and find the hidden treasure to restore peace to the kingdom.");
		ui.displayMenu();
		ui.displayRoom(startingRoom);
		startingRoom.displayArrival();

		while (!ui.hasQuit()) {
			ui.processCommand(ui.getInput());
		}
		ui.displayMessage("Thanks for playing!");
	}
}
