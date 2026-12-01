// CSE201
// Project: Knight Game
// Team: Aidan Hageman, Will Myers, Joey Bear

import java.util.Map;

/** A monster that guards a room. The knight must defeat it before using the room's doors. */
public class Monster {
	// Damage the knight deals each round, by weapon from the Armory
	private static final Map<String, Integer> WEAPON_DAMAGE = Map.of(
			"dragon-slayer lance", 40,
			"broadsword", 20,
			"war mace", 15,
			"longbow", 10);
	private static final int UNARMED_DAMAGE = 5;

	// How much each armor softens a monster's hit
	private static final Map<String, Integer> ARMOR_PROTECTION = Map.of(
			"dragonscale shield & plate", 6,
			"iron chainmail", 5,
			"leather tunic", 2);

	private final String name;
	private final String presence;
	private final String description;
	private final int maxHealth;
	private final int attack;
	// A weapon that deals double damage to this monster, or null
	private final String weakness;
	private int health;

	public Monster(String name, String presence, String description, int maxHealth, int attack, String weakness) {
		this.name = name;
		this.presence = presence;
		this.description = description;
		this.maxHealth = maxHealth;
		this.health = maxHealth;
		this.attack = attack;
		this.weakness = weakness;
	}

	public static Monster goblin() {
		return new Monster("goblin",
				"A snarling goblin crouches between the racks, a rusty dagger in its fist. It blocks the way out.",
				"A wiry green goblin with yellow eyes. Its dagger is chipped, but sharp.",
				25, 10, null);
	}

	public static Monster skeleton() {
		return new Monster("skeleton",
				"A skeleton in rotted armor rattles to its feet between the shelves, raising a notched sword.",
				"Old bones held together by dark magic. A heavy blow might shatter them.",
				40, 12, "war mace");
	}

	/** Fights one round. Returns true once the monster is defeated. */
	public boolean fight(character knight) {
		if (knight == null || !knight.isAlive()) {
			return false;
		}
		if (isDefeated()) {
			System.out.println("The " + name + " is already defeated.");
			return true;
		}

		knight.fight("the " + name);

		String weapon = knight.getCurrentWeapon();
		int damage = weaponDamage(weapon);
		boolean weak = weakness != null && weakness.equalsIgnoreCase(weapon);
		if (weak) {
			damage *= 2;
		}
		health = Math.max(0, health - damage);
		System.out.println("You strike with your " + describe(weapon, "bare hands") + " for " + damage + " damage."
				+ (weak ? " It is especially effective!" : "")
				+ " " + capitalize(name) + " health: " + health + "/" + maxHealth);

		if (isDefeated()) {
			System.out.println("The " + name + " collapses and does not get up.");
			return true;
		}

		String armor = lower(knight.getCurrentArmor());
		int protection = 0;
		if (ARMOR_PROTECTION.containsKey(armor)) {
			protection = ARMOR_PROTECTION.get(armor);
		}
		int hit = Math.max(1, attack - protection);
		System.out.println("The " + name + " strikes back!");
		knight.takeDamage(hit);
		return false;
	}

	public String getName() {
		return name;
	}

	/** The line shown when the knight looks around a room with this monster in it. */
	public String getPresence() {
		return isDefeated() ? "The " + name + " lies defeated on the floor." : presence;
	}

	public String getDescription() {
		return isDefeated() ? "The " + name + " lies still." : description;
	}

	public int getHealth() {
		return health;
	}

	public boolean isDefeated() {
		return health == 0;
	}

	public static int weaponDamage(String weapon) {
		String key = lower(weapon);
		if (WEAPON_DAMAGE.containsKey(key)) {
			return WEAPON_DAMAGE.get(key);
		}
		return UNARMED_DAMAGE;
	}

	private static String lower(String text) {
		return text == null ? "" : text.toLowerCase();
	}

	// character stores "None" when nothing is equipped
	private static String describe(String gear, String fallback) {
		return gear == null || gear.equalsIgnoreCase("None") ? fallback : gear;
	}

	private static String capitalize(String text) {
		return text.substring(0, 1).toUpperCase() + text.substring(1);
	}
}
