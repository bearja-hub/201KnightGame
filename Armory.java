// (C) 2026 myerswt3@miamioh.edu

// Developed for CSE 201.
// Project: Knight Game

import java.util.ArrayList;
import java.util.List;

public class Armory extends Room {

    // Lightweight inner classes to satisfy List<Weapon> and List<Armor> from the UML
    public static class Weapon {
        private String name;
        private String description;

        public Weapon(String name, String description) {
            this.name = name;
            this.description = description;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }
    }

    public static class Armor {
        private String name;
        private String description;

        public Armor(String name, String description) {
            this.name = name;
            this.description = description;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }
    }

    // Attributes from UML (from Room())
    private List<Weapon> availableWeapons;
    private List<Armor> availableArmor;
    private String description;

    // Primary Constructor
    public Armory() {
        super("Large", "Armory");
        this.description = "Racks of polished steel weapons and suits of armor line the stone walls of the Armory.";
        this.availableWeapons = new ArrayList<>();
        this.availableArmor = new ArrayList<>();

        // Classic medieval gear per project requirements
        availableWeapons.add(new Weapon("Dragon-Slayer Lance", "A heavy, enchanted spear forged to pierce thick dragon scales."));
        availableWeapons.add(new Weapon("Broadsword", "A balanced steel blade reliable against skeletons and rival knights."));
        availableWeapons.add(new Weapon("War Mace", "A flanged iron mace effective at crushing bone and heavy plate."));
        availableWeapons.add(new Weapon("Longbow", "A tall yew bow with iron-tipped arrows, best for ranged skirmishes."));

        availableArmor.add(new Armor("Dragonscale Shield & Plate", "Fire-resistant tempered armor built to withstand intense heat."));
        availableArmor.add(new Armor("Iron Chainmail", "Flexible interlocking rings that offer modest protection against blades."));
        availableArmor.add(new Armor("Leather Tunic", "Light and quiet, but offers almost no protection against fire or claws."));

        for (Weapon w : availableWeapons) {
            specialItems.add(w.getName());
        }
        for (Armor a : availableArmor) {
            specialItems.add(a.getName());
        }
    }

    @Override
    public void explore() {
        System.out.println("You are in the " + roomName + ".");
        System.out.println(description);
        displayAvailableGear();
        markExplored();
    }

    public void displayAvailableGear() {
        System.out.println("\n--- Available Weapons ---");
        for (Weapon w : availableWeapons) {
            System.out.println("- " + w.getName() + ": " + w.getDescription());
        }

        System.out.println("\n--- Available Armor ---");
        for (Armor a : availableArmor) {
            System.out.println("- " + a.getName() + ": " + a.getDescription());
        }
    }

    public boolean selectWeapon(character character, String weaponName) {
        if (character == null || weaponName == null) {
            return false;
        }

        for (Weapon w : availableWeapons) {
            if (w.getName().equalsIgnoreCase(weaponName.trim())) {
                character.chooseWeapon(w.getName());
                decisionCounter++;
                return true;
            }
        }

        System.out.println("That weapon is not available in the Armory.");
        return false;
    }

    public boolean selectArmor(character character, String armorName) {
        if (character == null || armorName == null) {
            return false;
        }

        for (Armor a : availableArmor) {
            if (a.getName().equalsIgnoreCase(armorName.trim())) {
                character.chooseArmor(a.getName());
                decisionCounter++;
                return true;
            }
        }

        System.out.println("That armor is not available in the Armory.");
        return false;
    }

    public String getWeaponDetails(String weaponName) {
        if (weaponName == null) {
            return "Unknown weapon.";
        }
        for (Weapon w : availableWeapons) {
            if (w.getName().equalsIgnoreCase(weaponName.trim())) {
                return w.getName() + " - " + w.getDescription();
            }
        }
        return "No details found for weapon: " + weaponName;
    }

    public String getArmorDetails(String armorName) {
        if (armorName == null) {
            return "Unknown armor.";
        }
        for (Armor a : availableArmor) {
            if (a.getName().equalsIgnoreCase(armorName.trim())) {
                return a.getName() + " - " + a.getDescription();
            }
        }
        return "No details found for armor: " + armorName;
    }
}