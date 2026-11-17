// CSE201
// Project: Knight Game
// Team: Aidan Hageman, Will Myers, Joey Bear

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/** Text interface for A Knight in the Castle. */
public class UI {
	private static Set<String> NEEDS_TARGET = Set.of("pick", "use", "read", "answer", "door");
	// Commands allowed before "look"
	private static Set<String> ALLOWED_BEFORE_LOOK = Set.of("look", "help", "quit");
	// Words ignored before an item name
	private static Set<String> FILLER_WORDS = Set.of("up", "at", "the", "a", "an");
	// The Throne Room door needs this key and the Library riddle's answer
	private static final String LIBRARY_KEY = "golden key";
	private static final String LIBRARY_RIDDLE_ANSWER = "Piano";
	// Reading this book drops the key
	private static final String KEY_BOOK = "Secrets of the Castle";

	// Door descriptions for each room, in door order
	private static Map<String, List<String>> DOOR_DESCRIPTIONS = Map.of(
			"Starting Room", List.of("A heavy oak door bound with iron"),
			"Armory", List.of("A narrow wooden door at the back of the room"),
			"Library", List.of("A tall door carved with a golden crown", "The narrow wooden door back to the Armory"),
			"Throne Room", List.of("The tall crown door back to the Library"));

	private Scanner kb = new Scanner(System.in);
	private character player;
	private Room room;
	private Map<String, Room> roomsByName = new HashMap<>();
	private boolean hasQuit;
	private boolean foundBooks;
	private boolean keyDropped;
	private boolean riddleSolved;
	private boolean keyTurned;

	// The first room given is where the knight starts
	public UI(character player, Room... rooms) {
		this.player = player;
		this.room = rooms[0];
		for (Room r : rooms) {
			roomsByName.put(r.getRoomName(), r);
		}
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
			look              look around the current room
			look <thing>      look closely at something
			search            search the room for secrets
			doors             count and describe the doors here
			read <name>       read a book or writing
			answer <text>     answer a riddle or speak a password
			pick <item>       pick up an item, or pick gear in the Armory
			use <item>        use an item, like a key on a door
			door <number>     go through a door
			fight             attack an enemy in the room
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

	/** Runs one command. The first word is the action, the rest is its target. */
	public void processCommand(String command) {
		if (command == null || command.isBlank()) {
			displayMessage("Type a command, or \"help\" to see the list.");
			return;
		}

		String[] parts = command.trim().split("\\s+", 2);
		String action = parts[0].toLowerCase();
		String target = parts.length > 1 ? parts[1] : "";

		if (!room.isExplored() && !ALLOWED_BEFORE_LOOK.contains(action)) {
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
			case "look" -> {
				if (target.isEmpty()) {
					lookAround();
				} else {
					lookAt(target);
				}
			}
			case "search" -> searchRoom();
			case "doors" -> showDoors();
			case "read" -> readThing(target);
			case "answer" -> answerRiddle(target);
			case "pick" -> pickUpItem(target);
			case "use" -> useItem(target);
			case "door" -> goThroughDoor(target);
			case "fight" -> fight();
			case "quit" -> hasQuit = true;
			default -> displayMessage("Unknown command: " + parts[0] + ". Type \"help\" to see the list.");
		}
	}

	// The Armory and Library list everything in explore(), so their gear,
	// books, and riddle are held back until the player looks at them
	private void lookAround() {
		if (room instanceof Armory) {
			displayMessage("You are in the Armory.");
			displayMessage("Racks of polished steel weapons and suits of armor line the stone walls of the Armory.");
			room.markExplored();
		} else if (room instanceof Library) {
			displayMessage("You enter the Library.");
			displayMessage("Tall bookshelves line the walls, filled with ancient books.");
			displayMessage("A mysterious riddle is carved into a stone pedestal.");
			room.markExplored();
		} else {
			room.explore();
		}
	}

	private void lookAt(String target) {
		String thing = stripFiller(target);
		String text;
		if (room instanceof Armory armory) {
			text = examineArmory(armory, thing.toLowerCase());
		} else if (room instanceof Library library) {
			text = examineLibrary(library, thing.toLowerCase());
		} else {
			text = room.examine(thing);
		}
		// An empty result means the room already printed it
		if (text == null) {
			displayMessage("You do not see anything special about " + thing + ".");
		} else if (!text.isEmpty()) {
			displayMessage(text);
		}
	}

	private String examineArmory(Armory armory, String thing) {
		if (thing.contains("rack") || thing.contains("weapon") || thing.contains("suit")
				|| thing.contains("armor") || thing.equals("gear")) {
			armory.displayAvailableGear();
			return "";
		}
		if (thing.equals("door")) {
			return "A narrow wooden door. It is not locked.";
		}
		String gear = matchItem(thing, armory.getSpecialItems());
		if (!armory.getSpecialItems().contains(gear)) {
			return null;
		}
		return isWeapon(armory, gear) ? armory.getWeaponDetails(gear) : armory.getArmorDetails(gear);
	}

	private String examineLibrary(Library library, String thing) {
		if (thing.contains("shel") || thing.equals("books")) {
			foundBooks = true;
			library.displayBooks();
			return "";
		}
		if (thing.contains("pedestal")) {
			return riddleSolved
					? "The riddle on the pedestal glows faintly. It has been solved."
					: "A mysterious riddle is carved into a stone pedestal.";
		}
		if (thing.contains("door")) {
			if (!library.getDoors().get(0).isLocked()) {
				return "The crown door is unlocked.";
			}
			return "A tall door carved with a golden crown. It has two locks: a golden keyhole, "
					+ "and a stone seal marked with the same carving as the pedestal.";
		}
		if (keyDropped && thing.contains("key") && library.getSpecialItems().contains(LIBRARY_KEY)) {
			return "A " + LIBRARY_KEY + " lies on the floor where it fell.";
		}
		return null;
	}

	private static boolean isWeapon(Armory armory, String gear) {
		return !armory.getWeaponDetails(gear).startsWith("No details");
	}

	private void searchRoom() {
		if (room instanceof StartingRoom start) {
			start.searchForSecrets();
		} else if (room instanceof Library library) {
			examineLibrary(library, "shelves");
		} else if (room instanceof ThroneRoom throne) {
			throne.searchForSecrets();
		} else {
			displayMessage("You search the room, but find nothing hidden.");
		}
	}

	private void showDoors() {
		List<String> descriptions = DOOR_DESCRIPTIONS.getOrDefault(room.getRoomName(), List.of());
		if (descriptions.isEmpty()) {
			displayMessage("There are no other doors here.");
			return;
		}

		displayMessage("You see " + descriptions.size() + (descriptions.size() == 1 ? " door:" : " doors:"));
		for (int i = 0; i < descriptions.size(); i++) {
			displayMessage((i + 1) + ". " + descriptions.get(i));
		}
	}

	private void readThing(String target) {
		String name = stripFiller(target);
		String text = null;

		if (room instanceof StartingRoom start) {
			text = start.read(name);
		} else if (room instanceof Library library) {
			String lower = name.trim().toLowerCase();
			if (lower.equals("riddle") || lower.equals("pedestal")) {
				text = "Riddle: " + library.getRiddle();
			} else if (!foundBooks) {
				text = "You have not found a book like that yet. Maybe look at the shelves.";
			} else {
				// Try the full text first, so "The Art of Swordsmanship" keeps its "The"
				if (!library.readBook(target.trim()).startsWith("That book is not")) {
					name = target.trim();
				}
				text = library.readBook(name);
				if (name.equalsIgnoreCase(KEY_BOOK) && !keyDropped) {
					keyDropped = true;
					library.getSpecialItems().add(LIBRARY_KEY);
					text += "\nAs you turn the pages, a " + LIBRARY_KEY + " slips out and falls to the floor.";
				}
			}
		} else if (room instanceof ThroneRoom throne) {
			text = throne.read(name);
		}

		displayMessage(text != null ? text : "You do not see " + name + " to read here.");
	}

	private void answerRiddle(String answer) {
		if (room instanceof StartingRoom start) {
			if (!start.trySecret(answer)) {
				displayMessage("That is not the right answer.");
			}
		} else if (room instanceof Library library) {
			if (library.solveRiddle(answer) && !riddleSolved) {
				riddleSolved = true;
				if (keyTurned) {
					library.unlockThroneRoomDoor();
				} else {
					displayMessage("The stone seal on the crown door cracks open. The golden keyhole is still locked.");
				}
			}
		} else if (room instanceof ThroneRoom throne) {
			if (!throne.tryPassword(answer)) {
				displayMessage("Nothing happens.");
			}
		} else {
			displayMessage("There is no riddle to answer here.");
		}
	}

	// "up the rusty key" -> "rusty key"
	private static String stripFiller(String text) {
		String[] words = text.trim().split("\\s+");
		int start = 0;
		while (start < words.length - 1 && FILLER_WORDS.contains(words[start].toLowerCase())) {
			start++;
		}
		return String.join(" ", java.util.Arrays.copyOfRange(words, start, words.length));
	}

	// "key" -> "rusty key"
	private static String matchItem(String text, List<String> items) {
		for (String item : items) {
			if (item.equalsIgnoreCase(text)) {
				return item;
			}
		}
		for (String item : items) {
			if (item.toLowerCase().contains(text.toLowerCase())) {
				return item;
			}
		}
		return text;
	}

	private void pickUpItem(String text) {
		String itemName = stripFiller(text);
		if (!(room instanceof Armory)) {
			itemName = matchItem(itemName, room.getSpecialItems());
		}

		if (room instanceof Armory armory) {
			pickGear(armory, itemName);
			return;
		}

		if (room instanceof ThroneRoom throne) {
			if (throne.takeItem(player, itemName) == null) {
				displayMessage("You do not see " + itemName + " here.");
			} else if (player.hasTreasure()) {
				displayMessage("\nYou win! Peace returns to the kingdom.");
				hasQuit = true;
			}
			return;
		}

		String item = null;
		if (room instanceof StartingRoom start) {
			item = start.takeItem(itemName);
		} else if (room.getSpecialItems().remove(itemName)) {
			item = itemName;
		}

		if (item == null) {
			displayMessage("You do not see " + itemName + " here.");
		} else {
			player.pickUp(item);
		}
	}

	// Equips Armory gear
	private void pickGear(Armory armory, String text) {
		String gear = matchItem(text, armory.getSpecialItems());
		if (!armory.getSpecialItems().contains(gear)) {
			displayMessage("The Armory has no " + text + ".");
		} else if (isWeapon(armory, gear)) {
			armory.selectWeapon(player, gear);
		} else {
			armory.selectArmor(player, gear);
		}
	}

	// The crown door opens only after both the key and the riddle
	private boolean useLibraryKey(Library library, String item) {
		if (!item.equals(LIBRARY_KEY) || !library.getDoors().get(0).isLocked()) {
			return false;
		}
		if (keyTurned) {
			displayMessage("The " + LIBRARY_KEY + " is already turned in the lock.");
			return true;
		}

		keyTurned = true;
		displayMessage("You turn the " + LIBRARY_KEY + " in the crown door's lock.");
		if (riddleSolved) {
			library.unlockThroneRoomDoor();
		} else {
			displayMessage("The keyhole clicks, but a stone seal still holds the door shut.");
		}
		return true;
	}

	// Tries each matching item on the locked doors
	private void useItem(String text) {
		String search = stripFiller(text).toLowerCase();
		String firstMatch = null;

		for (String item : player.getInventory()) {
			if (!item.toLowerCase().contains(search)) {
				continue;
			}
			if (firstMatch == null) {
				firstMatch = item;
			}
			if (room instanceof Library library && useLibraryKey(library, item)) {
				return;
			}
			for (Door door : room.getDoors()) {
				if (door.isLocked() && door.unlockWithKey(item)) {
					displayMessage("You use the " + item + ". A door unlocks.");
					return;
				}
			}
		}

		if (firstMatch == null) {
			displayMessage("You are not carrying " + stripFiller(text) + ".");
		} else {
			displayMessage("You use the " + firstMatch + ". Nothing happens.");
		}
	}

	private void goThroughDoor(String doorNumber) {
		int index;
		try {
			index = Integer.parseInt(doorNumber.trim()) - 1;
		} catch (NumberFormatException e) {
			index = -1;
		}

		if (index < 0 || index >= room.getDoors().size()) {
			displayMessage("There is no door " + doorNumber + " here.");
			return;
		}

		if (room instanceof ThroneRoom throne && !throne.isDragonDefeated()) {
			displayMessage("The dragon's tail sweeps across the doorway. There is no escape!");
			return;
		}

		Door door = room.getDoors().get(index);
		door.enter(player);
		if (door.isLocked()) {
			return;
		}

		Room next = roomsByName.get(player.getCurrentRoom());
		if (next == null || next == room) {
			displayMessage("The door will not budge.");
			return;
		}

		displayMessage("The door swings open and you step through.");
		room = next;
		displayRoom(room);
		if (!room.isExplored()) {
			displayMessage("Type \"look\" to look around.");
		}
	}

	private void fight() {
		if (!(room instanceof ThroneRoom throne)) {
			displayMessage("There is nothing to fight here.");
			return;
		}

		throne.fightDragon(player);
		if (!player.isAlive()) {
			hasQuit = true;
		}
	}

	public static void main(String[] args) {
		// Build the castle
		ThroneRoom throneRoom = new ThroneRoom();
		Library library = new Library();
		Armory armory = new Armory();
		StartingRoom startingRoom = new StartingRoom(armory);
		armory.addDoor(new Door(library, false, null, null, null));
		library.addDoor(new Door(throneRoom, true, LIBRARY_KEY, library.getRiddle(), LIBRARY_RIDDLE_ANSWER));
		library.addDoor(new Door(armory, false, null, null, null));
		throneRoom.addDoor(new Door(library, false, null, null, null));

		character knight = new character("Knight", "Starting Room");
		UI ui = new UI(knight, startingRoom, armory, library, throneRoom);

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
