// (C) 2026 myerswt3@miamioh.edu

// Developed for CSE 201.
// Project: Knight Game

import java.util.ArrayList;
import java.util.List;

public class character {
    private int health;
    private int maxHealth;
    private String currentRoom;
    private String currentWeapon;
    private String currentArmor;
    private List<String> inventory;
    private boolean hasTreasure;
    private boolean isAlive;

    // Constructor
    public character(String name, String startingRoom) {
        this.maxHealth = 100;
        this.health = 100;
        this.currentRoom = startingRoom;
        this.currentWeapon = "None";
        this.currentArmor = "None";
        this.inventory = new ArrayList<>();
        this.hasTreasure = false;
        this.isAlive = true;
    }

    // Methods
    public void move(String roomName) {
        if (!isAlive) {
            System.out.println("You cannot move because you are dead.");
            return;
        }
        this.currentRoom = roomName;
        System.out.println("Moved to: " + roomName);
    }

    public void explore() {
        if (!isAlive) return;
        System.out.println("Exploring " + currentRoom + "...");
    }

    public void chooseWeapon(String weaponName) {
        this.currentWeapon = weaponName;
        System.out.println("Equipped weapon: " + weaponName);
    }

    public void chooseArmor(String armorName) {
        this.currentArmor = armorName;
        System.out.println("Equipped armor: " + armorName);
    }

    public void pickUp(String itemName) {
        inventory.add(itemName);
        System.out.println("Picked up: " + itemName);
    }

    public void readBook(String bookTitle) {
        System.out.println("Reading book: " + bookTitle);
    }

    public boolean solveRiddle(String riddle, String answer) {
        // Simple logic for riddle solving; caller can check actual answer validity
        System.out.println("Attempting riddle: " + riddle + " with answer: " + answer);
        return false; 
    }

    public void fight(String monsterName) {
        if (!isAlive) return;
        System.out.println("Engaging in battle with " + monsterName + "!");
    }

    public void takeDamage(int amount) {
        this.health -= amount;
        System.out.println("Took " + amount + " damage. Current health: " + health);
        if (this.health <= 0) {
            this.health = 0;
            die();
        }
    }

    public boolean enterPassword(String password) {
        System.out.println("Entered password: " + password);
        return false;
    }

    public void chooseDoor(int doorNumber) {
        System.out.println("Chose door number: " + doorNumber);
    }

    public void obtainTreasure() {
        this.hasTreasure = true;
        System.out.println("You have obtained the hidden treasure and restored peace to the kingdom!");
    }

    public void die() {
        this.isAlive = false;
        System.out.println("The knight has fallen. Game over.");
    }

    public boolean isAlive() {
        return this.isAlive;
    }

    // Getters and Setters
    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public String getCurrentRoom() {
        return currentRoom;
    }

    public String getCurrentWeapon() {
        return currentWeapon;
    }

    public String getCurrentArmor() {
        return currentArmor;
    }

    public List<String> getInventory() {
        return inventory;
    }

    public boolean hasTreasure() {
        return hasTreasure;
    }
}
