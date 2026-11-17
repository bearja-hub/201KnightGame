// CSE201
// Project: Knight Game
// Team: Aidan Hageman, Will Myers, Joey Bear

import java.util.Map;

/** The final room: fight the dragon, then find the treasure. */
public class ThroneRoom extends Room {
	private static final String TREASURE_NAME = "hidden treasure";
	// King Aldric's word, found in the Library's "History of the Kingdom"
	private static final String PASSWORD = "valor";
	private static final int DRAGON_MAX_HEALTH = 100;

	// Damage the knight deals each round, by weapon from the Armory
	private static final Map<String, Integer> WEAPON_DAMAGE = Map.of(
			"dragon-slayer lance", 40,
			"broadsword", 20,
			"war mace", 15,
			"longbow", 10);
	private static final int UNARMED_DAMAGE = 5;

	// Fire damage the knight takes each round, by armor from the Armory
	private static final Map<String, Integer> FIRE_DAMAGE = Map.of(
			"dragonscale shield & plate", 10,
			"iron chainmail", 30,
			"leather tunic", 45);
	private static final int UNARMORED_FIRE_DAMAGE = 50;

	private int dragonHealth;
	private boolean dragonDefeated;
	private boolean foundCompartment;
	private boolean compartmentOpen;

	public ThroneRoom() {
		super("Large", "Throne Room");
		this.dragonHealth = DRAGON_MAX_HEALTH;
		this.dragonDefeated = false;
		this.foundCompartment = false;
		this.compartmentOpen = false;
	}

	@Override
	public void explore() {
		System.out.println("You are in the Throne Room.");
		System.out.println("A long red carpet leads to a golden throne under a shattered stained-glass window.");

		if (!dragonDefeated) {
			System.out.println("A great dragon is coiled around the throne. Smoke curls from its nostrils as it wakes.");
			System.out.println("You will have to fight it.");
		} else {
			System.out.println("The dragon lies still at the foot of the throne.");
			if (compartmentOpen && specialItems.contains(TREASURE_NAME)) {
				System.out.println("The " + TREASURE_NAME + " glitters in the open compartment behind the throne.");
			}
		}
		System.out.println("Behind you, the crown door leads back to the Library.");

		markExplored();
	}

	/** Fights one round. Returns true once the dragon is defeated. */
	public boolean fightDragon(character knight) {
		if (knight == null || !knight.isAlive()) {
			return false;
		}

		if (dragonDefeated) {
			System.out.println("The dragon is already defeated.");
			return true;
		}

		knight.fight("the dragon");
		decisionCounter++;

		int damage = weaponDamage(knight.getCurrentWeapon());
		dragonHealth = Math.max(0, dragonHealth - damage);
		System.out.println("You strike with your " + describe(knight.getCurrentWeapon(), "bare hands")
				+ " for " + damage + " damage. Dragon health: " + dragonHealth + "/" + DRAGON_MAX_HEALTH);

		if (dragonHealth == 0) {
			dragonDefeated = true;
			System.out.println("The dragon lets out a final roar and collapses. The Throne Room falls silent.");
			return true;
		}

		int burn = fireDamage(knight.getCurrentArmor());
		String armor = describe(knight.getCurrentArmor(), "clothes");
		if (burn <= FIRE_DAMAGE.get("dragonscale shield & plate")) {
			System.out.println("The dragon breathes fire! The flames wash harmlessly off your " + armor + ".");
		} else {
			System.out.println("The dragon breathes fire! The flames burn right through your " + armor + ".");
		}
		knight.takeDamage(burn);

		return false;
	}

	// Only works once the dragon is defeated
	public void searchForSecrets() {
		if (!dragonDefeated) {
			System.out.println("You cannot search with a dragon breathing down your neck!");
			return;
		}

		if (foundCompartment) {
			System.out.println("You have already found the compartment behind the throne.");
			return;
		}

		foundCompartment = true;
		System.out.println("Behind the throne, one golden panel sounds hollow when you knock on it.");
		System.out.println("It has no handle. Words are carved around its edge.");
	}

	/** Opens the hidden panel if the password is right. */
	public boolean tryPassword(String word) {
		if (!foundCompartment || word == null) {
			return false;
		}

		if (compartmentOpen) {
			System.out.println("The panel is already open.");
			return true;
		}

		if (word.trim().equalsIgnoreCase(PASSWORD)) {
			compartmentOpen = true;
			specialItems.add(TREASURE_NAME);
			System.out.println("You speak the word. With a click, the golden panel swings open.");
			System.out.println("Inside rests the " + TREASURE_NAME + "!");
			return true;
		}

		return false;
	}

	// Returns readable text, or null
	public String read(String thing) {
		String name = thing.trim().toLowerCase();

		if (foundCompartment && (name.equals("panel") || name.contains("words") || name.equals("edge"))) {
			return "The words around the panel read:\n"
					+ "\"Speak the word the old king lived by, and what the kingdom lost is yours.\"";
		}

		return null;
	}

	@Override
	public String examine(String thing) {
		String name = thing.trim().toLowerCase();

		switch (name) {
			case "dragon":
				return dragonDefeated
						? "The dragon lies still. Its scales have gone dull and grey."
						: "Its scales overlap like plates of armor, and smoke curls from its jaws.";
			case "throne", "golden throne":
				if (!dragonDefeated) {
					return "You cannot get near the throne while the dragon is coiled around it.";
				}
				return "A throne of gold, worn smooth where the old king once sat. Its back is a wall of golden panels.";
			case "panel", "golden panel", "panels":
				if (!foundCompartment) {
					return dragonDefeated ? "The panels all look alike from here." : null;
				}
				if (!compartmentOpen) {
					return "The hollow panel has no handle. Words are carved around its edge.";
				}
				return specialItems.contains(TREASURE_NAME)
						? "The panel stands open. The " + TREASURE_NAME + " rests inside."
						: "The panel stands open, and the compartment is empty.";
			case "window", "stained-glass window":
				return "Most of the glass has fallen out. Only a picture of a crowned king remains.";
			case "carpet", "red carpet":
				return "A long red carpet, scorched black in places.";
			case "door", "crown door":
				return "The tall crown door leads back to the Library.";
			default:
				return null;
		}
	}

	/** Takes the treasure, which wins the game. */
	public String takeItem(character knight, String itemName) {
		if (specialItems.contains(TREASURE_NAME) && TREASURE_NAME.equalsIgnoreCase(itemName.trim())) {
			specialItems.remove(TREASURE_NAME);
			if (knight != null) {
				knight.pickUp(TREASURE_NAME);
				knight.obtainTreasure();
			}
			return TREASURE_NAME;
		}

		return null;
	}

	public boolean isDragonDefeated() {
		return dragonDefeated;
	}

	public int getDragonHealth() {
		return dragonHealth;
	}

	private static int weaponDamage(String weapon) {
		return weapon == null ? UNARMED_DAMAGE : WEAPON_DAMAGE.getOrDefault(weapon.toLowerCase(), UNARMED_DAMAGE);
	}

	private static int fireDamage(String armor) {
		return armor == null ? UNARMORED_FIRE_DAMAGE : FIRE_DAMAGE.getOrDefault(armor.toLowerCase(), UNARMORED_FIRE_DAMAGE);
	}

	// character stores "None" when nothing is equipped
	private static String describe(String gear, String fallback) {
		return gear == null || gear.equalsIgnoreCase("None") ? fallback : gear;
	}
}
