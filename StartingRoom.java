import java.util.List;

public class StartingRoom extends Room {
	private static final String KEY_NAME = "rusty key";
	private static final List<String> RIDDLE_ANSWERS = List.of("sword", "a sword");

	private boolean foundMarkings;
	private boolean stoneOpened;

	public StartingRoom() {
		super("Medium", "Starting Room");
		this.foundMarkings = false;
		this.stoneOpened = false;

		// The exit door opens with the key hidden behind the stone.
		// Nothing is built past it yet, so its destination is null.
		// Replace null with the next room when that room exists.
		doors.add(new Door(null, true, KEY_NAME, null, null));
	}

	// The part of the description shown when the game starts
	public void displayArrival() {
		System.out.println("You are in the Starting Room.");
		System.out.println("You stand in a stone chamber lit by flickering torches.");
	}

	@Override
	public void explore() {
		displayArrival();
		System.out.println("You see a wooden table with an old book on it, and one heavy door.");

		if (stoneOpened) {
			System.out.println("A loose stone sits open in the wall.");
			if (specialItems.contains(KEY_NAME)) {
				System.out.println("A " + KEY_NAME + " rests inside it.");
			}
		}

		markExplored();
	}

	public void searchForSecrets() {
		System.out.println("You search the room for hidden secrets...");
		System.out.println("You notice strange markings carved into the wall, around a loose stone.");
		foundMarkings = true;
	}

	public void displayPaths() {
		System.out.println("Available paths:");

		// Display the doors connected to this room.
		for (int i = 0; i < doors.size(); i++) {
			System.out.println((i + 1) + ". Door " + (i + 1));
		}
	}

	// Gives the text of something readable here, or null if there is none
	public String read(String thing) {
		String name = thing.trim().toLowerCase();

		if (name.equals("old book") || name.equals("book")) {
			return "One line is still clear on the brittle pages:\n"
					+ "\"Search these walls, knight. What they ask, every knight already knows.\"";
		}

		if (foundMarkings && (name.equals("markings") || name.equals("wall"))) {
			return "The markings read:\n"
					+ "\"I have a blade and a hilt, and every knight carries me.\n"
					+ "Name me, and the stone will open.\"";
		}

		return null;
	}

	// Takes an item out of the room. Gives its exact name, or null if it is not here.
	public String takeItem(String itemName) {
		if (specialItems.contains(KEY_NAME) && KEY_NAME.equalsIgnoreCase(itemName)) {
			specialItems.remove(KEY_NAME);
			return KEY_NAME;
		}

		return null;
	}

	// Checks the answer to the riddle in the markings
	public boolean trySecret(String text) {
		if (!foundMarkings) {
			return false;
		}

		if (stoneOpened) {
			System.out.println("The stone is already open.");
			return true;
		}

		if (RIDDLE_ANSWERS.contains(text.trim().toLowerCase())) {
			stoneOpened = true;
			specialItems.add(KEY_NAME);
			System.out.println("The loose stone grinds open. A " + KEY_NAME + " rests inside.");
			return true;
		}

		return false;
	}
}
