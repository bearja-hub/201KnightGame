// CSE201
// Project: Knight Game
// Team: Aidan Hageman, Will Myers, Joey Bear

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/** Text interface for A Knight in the Castle. */
public class Game {
	private static final Set<String> NEEDS_TARGET = Set.of("pick", "use", "read", "answer", "door");
	private static final Set<String> ALLOWED_BEFORE_LOOK = Set.of("look", "help", "quit");
	private static final Set<String> FILLER_WORDS = Set.of("up", "at", "the", "a", "an");
	private static final String LIBRARY_KEY = "golden key";
	private static final String LIBRARY_RIDDLE_ANSWER = "Piano";
	private static final String KEY_BOOK = "Secrets of the Castle"; // drops the golden key
	private static final int TRAP_DAMAGE = 25;

	// In door order; hidden doors go last
	private static final Map<String, List<String>> DOOR_DESCRIPTIONS = Map.of("Starting Room",
			List.of("A heavy oak door bound with iron"), "Armory",
			List.of("A narrow wooden door at the back of the room"), "Library",
			List.of("A tall door carved with a golden crown", "The narrow wooden door back to the Armory",
					"A narrow secret passage behind a bookcase"),
			"Throne Room", List.of("The secret passage back to the Library"));

	private final Scanner kb = new Scanner(System.in);
	private final character player;
	private final Map<String, Room> roomsByName = new HashMap<>();
	private Room room;
	private Door hiddenPassage; // Library's real way to the Throne Room
	private boolean hasQuit, foundBooks, keyDropped, riddleSolved, keyTurned, passageFound;

	// The first room is where the knight starts
	public Game(character player, Room... rooms) {
		this.player = player;
		this.room = rooms[0];
		for (Room r : rooms) {
			roomsByName.put(r.getRoomName(), r);
		}
	}

	public void displayMessage(String... lines) {
		for (String line : lines) {
			System.out.println(line);
		}
	}

	public void displayStatus(character c) {
		displayMessage("--- Status ---", "Health: " + c.getHealth() + "/" + c.getMaxHealth(),
				"Room: " + c.getCurrentRoom(), "Weapon: " + c.getCurrentWeapon(), "Armor: " + c.getCurrentArmor());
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

	public void displayInventory(character c) {
		if (c.getInventory().isEmpty()) {
			displayMessage("You are not carrying anything.");
			return;
		}
		displayMessage("--- Inventory ---");
		c.getInventory().forEach(item -> displayMessage("- " + item));
	}

	public String getInput() {
		System.out.print("> ");
		return kb.hasNextLine() ? kb.nextLine().trim() : "quit";
	}

	public boolean hasQuit() {
		return hasQuit;
	}

	// First word is the action, the rest is its target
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
		} else if (target.isEmpty() && NEEDS_TARGET.contains(action)) {
			displayMessage("\"" + action + "\" needs more detail. Type \"help\" to see how to use it.");
		} else {
			switch (action) {
			case "help" -> displayMenu();
			case "status" -> displayStatus(player);
			case "inventory" -> displayInventory(player);
			case "look" -> {
				if (target.isEmpty())
					lookAround();
				else
					lookAt(stripFiller(target));
			}
			case "search" -> searchRoom();
			case "doors" -> showDoors();
			case "read" -> readThing(target);
			case "answer" -> answerRiddle(target);
			case "pick" -> pickUpItem(stripFiller(target));
			case "use" -> useItem(stripFiller(target));
			case "door" -> goThroughDoor(target);
			case "fight" -> fight();
			case "quit" -> hasQuit = true;
			default -> displayMessage("Unknown command: " + parts[0] + ". Type \"help\" to see the list.");
			}
		}
	}

	// Armory gear and Library books stay hidden until looked at
	private void lookAround() {
		if (room instanceof Armory) {
			displayMessage("You are in the Armory.",
					"Racks of polished steel weapons and suits of armor line the stone walls of the Armory.");
		} else if (room instanceof Library) {
			displayMessage("You enter the Library.", "Tall bookshelves line the walls, filled with ancient books.",
					"A mysterious riddle is carved into a stone pedestal.");
			if (passageFound)
				displayMessage("A bookcase stands open, revealing a secret passage.");
		} else {
			room.explore();
		}
		room.markExplored();
		if (room.getMonster() != null)
			displayMessage(room.getMonster().getPresence());
	}

	private void lookAt(String thing) {
		String text;
		if (room.getMonster() != null && room.getMonster().getName().equalsIgnoreCase(thing)) {
			text = room.getMonster().getDescription();
		} else if (room instanceof Armory armory) {
			text = examineArmory(armory, thing.toLowerCase());
		} else if (room instanceof Library library) {
			text = examineLibrary(library, thing.toLowerCase());
		} else {
			text = room.examine(thing);
		}
		// "" means the room already printed it
		if (text == null)
			displayMessage("You do not see anything special about " + thing + ".");
		else if (!text.isEmpty())
			displayMessage(text);
	}

	private String examineArmory(Armory armory, String thing) {
		if (thing.contains("rack") || thing.contains("weapon") || thing.contains("suit") || thing.contains("armor")
				|| thing.equals("gear")) {
			armory.displayAvailableGear();
			return "";
		}
		if (thing.equals("door"))
			return "A narrow wooden door. It is not locked.";
		String gear = matchItem(thing, armory.getSpecialItems());
		if (!armory.getSpecialItems().contains(gear))
			return null;
		return isWeapon(armory, gear) ? armory.getWeaponDetails(gear) : armory.getArmorDetails(gear);
	}

	private String examineLibrary(Library library, String thing) {
		Door crownDoor = library.getDoors().get(0);
		if (thing.contains("shel") || thing.equals("books")) {
			foundBooks = true;
			library.displayBooks();
			return "";
		}
		if (thing.contains("pedestal")) {
			return riddleSolved ? "The riddle on the pedestal glows faintly. It has been solved."
					: "A mysterious riddle is carved into a stone pedestal.";
		}
		if (passageFound && (thing.contains("passage") || thing.contains("bookcase"))) {
			return "A bookcase has swung aside, revealing a narrow passage. Cold air drifts out of it.";
		}
		if (thing.contains("door")) {
			if (crownDoor.isTrapSprung())
				return "The crown door hangs open over a pit of iron spikes.";
			if (!crownDoor.isLocked())
				return "The crown door is unlocked.";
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
		if (room instanceof StartingRoom start)
			start.searchForSecrets();
		else if (room instanceof Library library)
			searchLibrary(library);
		else if (room instanceof ThroneRoom throne)
			throne.searchForSecrets();
		else
			displayMessage("You search the room, but find nothing hidden.");
	}

	// Finds the secret passage once the skeleton is beaten
	private void searchLibrary(Library library) {
		if (library.hasLivingMonster()) {
			displayMessage("You cannot search with the " + library.getMonster().getName() + " swinging at you!");
			return;
		}
		examineLibrary(library, "shelves");
		if (passageFound) {
			displayMessage("The bookcase already stands open on the secret passage.");
		} else if (hiddenPassage != null) {
			passageFound = true;
			library.addDoor(hiddenPassage);
			displayMessage("\nYou notice cold air drifting from behind one bookcase.",
					"When you pull on it, the bookcase swings aside, revealing a narrow secret passage!");
		}
	}

	private void showDoors() {
		List<String> descriptions = DOOR_DESCRIPTIONS.getOrDefault(room.getRoomName(), List.of());
		int count = Math.min(descriptions.size(), room.getDoors().size()); // skips hidden doors
		if (descriptions.isEmpty()) {
			displayMessage("There are no other doors here.");
			return;
		}
		displayMessage("You see " + count + (count == 1 ? " door:" : " doors:"));
		for (int i = 0; i < count; i++) {
			displayMessage((i + 1) + ". " + descriptions.get(i));
		}
	}

	private void readThing(String target) {
		String name = stripFiller(target);
		String text = null;
		if (room instanceof StartingRoom start) {
			text = start.read(name);
		} else if (room instanceof ThroneRoom throne) {
			text = throne.read(name);
		} else if (room instanceof Library library) {
			if (name.equalsIgnoreCase("riddle") || name.equalsIgnoreCase("pedestal")) {
				text = "Riddle: " + library.getRiddle();
			} else if (!foundBooks) {
				text = "You have not found a book like that yet. Maybe look at the shelves.";
			} else {
				// Keeps the "The" in "The Art of Swordsmanship"
				if (!library.readBook(target.trim()).startsWith("That book is not"))
					name = target.trim();
				text = library.readBook(name);
				if (name.equalsIgnoreCase(KEY_BOOK) && !keyDropped) {
					keyDropped = true;
					library.getSpecialItems().add(LIBRARY_KEY);
					text += "\nAs you turn the pages, a " + LIBRARY_KEY + " slips out and falls to the floor.";
				}
			}
		}
		displayMessage(text != null ? text : "You do not see " + name + " to read here.");
	}

	private void answerRiddle(String answer) {
		if (room instanceof StartingRoom start) {
			if (!start.trySecret(answer))
				displayMessage("That is not the right answer.");
		} else if (room instanceof ThroneRoom throne) {
			if (!throne.tryPassword(answer))
				displayMessage("Nothing happens.");
		} else if (room instanceof Library library) {
			if (library.solveRiddle(answer) && !riddleSolved) {
				riddleSolved = true;
				if (keyTurned)
					library.unlockThroneRoomDoor();
				else
					displayMessage("The stone seal on the crown door cracks open. The golden keyhole is still locked.");
			}
		} else {
			displayMessage("There is no riddle to answer here.");
		}
	}

	// "up the rusty key" -> "rusty key"
	private static String stripFiller(String text) {
		String[] words = text.trim().split("\\s+");
		int start = 0;
		while (start < words.length - 1 && FILLER_WORDS.contains(words[start].toLowerCase()))
			start++;
		return String.join(" ", Arrays.copyOfRange(words, start, words.length));
	}

	// "key" -> "rusty key"
	private static String matchItem(String text, List<String> items) {
		for (String item : items)
			if (item.equalsIgnoreCase(text))
				return item;
		for (String item : items)
			if (item.toLowerCase().contains(text.toLowerCase()))
				return item;
		return text;
	}

	private void pickUpItem(String name) {
		if (room instanceof Armory armory) {
			pickGear(armory, name);
			return;
		}
		name = matchItem(name, room.getSpecialItems());
		String item;
		if (room instanceof ThroneRoom throne)
			item = throne.takeItem(player, name);
		else if (room instanceof StartingRoom start)
			item = start.takeItem(name);
		else
			item = room.getSpecialItems().remove(name) ? name : null;

		if (item == null) {
			displayMessage("You do not see " + name + " here.");
		} else if (player.hasTreasure()) {
			displayMessage("\nYou win! Peace returns to the kingdom.");
			hasQuit = true;
		} else {
			player.pickUp(item);
		}
	}

	// Equips Armory gear
	private void pickGear(Armory armory, String text) {
		String gear = matchItem(text, armory.getSpecialItems());
		if (!armory.getSpecialItems().contains(gear))
			displayMessage("The Armory has no " + text + ".");
		else if (isWeapon(armory, gear))
			armory.selectWeapon(player, gear);
		else
			armory.selectArmor(player, gear);
	}

	// The crown door needs both the key and the riddle
	private boolean useLibraryKey(Library library, String item) {
		if (!item.equals(LIBRARY_KEY) || !library.getDoors().get(0).isLocked())
			return false;
		if (keyTurned) {
			displayMessage("The " + LIBRARY_KEY + " is already turned in the lock.");
			return true;
		}
		keyTurned = true;
		displayMessage("You turn the " + LIBRARY_KEY + " in the crown door's lock.");
		if (riddleSolved)
			library.unlockThroneRoomDoor();
		else
			displayMessage("The keyhole clicks, but a stone seal still holds the door shut.");
		return true;
	}

	private void useItem(String search) {
		String firstMatch = null;
		for (String item : player.getInventory()) {
			if (!item.toLowerCase().contains(search.toLowerCase()))
				continue;
			if (firstMatch == null)
				firstMatch = item;
			if (room instanceof Library library && useLibraryKey(library, item))
				return;
			for (Door door : room.getDoors()) {
				if (door.isLocked() && door.unlockWithKey(item)) {
					displayMessage("You use the " + item + ". A door unlocks.");
					return;
				}
			}
		}
		displayMessage(firstMatch == null ? "You are not carrying " + search + "."
				: "You use the " + firstMatch + ". Nothing happens.");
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
		if (room.hasLivingMonster()) {
			displayMessage("The " + room.getMonster().getName() + " blocks the way! You will have to fight it.");
			return;
		}
		if (room instanceof ThroneRoom throne && !throne.isDragonDefeated()) {
			displayMessage("The dragon's tail sweeps across the doorway. There is no escape!");
			return;
		}

		Door door = room.getDoors().get(index);
		door.enter(player);
		if (door.isLocked())
			return;
		if (door.isTrap()) {
			springTrap(door);
			return;
		}
		Room next = roomsByName.get(player.getCurrentRoom());
		if (next == null || next == room) {
			displayMessage("The door will not budge.");
			return;
		}
		room = next;
		displayMessage("The door swings open and you step through.");
		displayRoom(room);
		if (!room.isExplored())
			displayMessage("Type \"look\" to look around.");
	}

	// Hurts the knight the first time only
	private void springTrap(Door door) {
		if (!door.springTrap()) {
			displayMessage("Beyond the crown door is only the spiked pit. There is no way through.");
			return;
		}
		displayMessage("You step through the crown door, and the floor gives way!",
				"You land on a bed of iron spikes and barely climb back out into the Library.");
		player.takeDamage(TRAP_DAMAGE);
		if (!player.isAlive())
			hasQuit = true;
		else
			displayMessage("The crown door was a trap. There must be another way to the Throne Room.");
	}

	private void fight() {
		if (room.hasLivingMonster())
			room.getMonster().fight(player);
		else if (room instanceof ThroneRoom throne)
			throne.fightDragon(player);
		else
			displayMessage("There is nothing to fight here.");
		if (!player.isAlive())
			hasQuit = true;
	}

	public static void main(String[] args) {
		ThroneRoom throneRoom = new ThroneRoom();
		Library library = new Library();
		Armory armory = new Armory();
		StartingRoom startingRoom = new StartingRoom(armory);
		armory.addDoor(new Door(library, false, null, null, null));
		Door crownDoor = new Door(null, true, LIBRARY_KEY, library.getRiddle(), LIBRARY_RIDDLE_ANSWER);
		crownDoor.setTrap(true); // decoy
		library.addDoor(crownDoor);
		library.addDoor(new Door(armory, false, null, null, null));
		throneRoom.addDoor(new Door(library, false, null, null, null));
		armory.setMonster(Monster.goblin());
		library.setMonster(Monster.skeleton());

		character knight = new character("Knight", "Starting Room");
		Game game = new Game(knight, startingRoom, armory, library, throneRoom);
		game.hiddenPassage = new Door(throneRoom, false, null, null, null);

		game.displayMessage("Welcome to A Knight in the Castle!",
				"After a long battle, you wake inside a mysterious castle.",
				"Explore, solve its puzzles, and find the hidden treasure to restore peace to the kingdom.");
		game.displayMenu();
		game.displayRoom(startingRoom);
		startingRoom.displayArrival();
		while (!game.hasQuit()) {
			game.processCommand(game.getInput());
		}
		game.displayMessage("Thanks for playing!");
	}
}
