// CSE201
// Project: Knight Game
// Team: Aidan Hageman, Will Myers, Joey Bear

import java.util.ArrayList;
import java.util.List;

public class Library extends Room {

    // Instance variables
    private String riddleQuestion;
    private String riddleAnswer;
    private List<String> availableBooks;
    private boolean isRiddleSolved;

    // Constructor
    public Library() {
        super("Medium", "Library");

        this.riddleQuestion = "What has keys but cannot open locks?";
        this.riddleAnswer = "Piano";
        this.availableBooks = new ArrayList<>();
        this.isRiddleSolved = false;

        // Add available books
        availableBooks.add("History of the Kingdom");
        availableBooks.add("Legends of Dragons");
        availableBooks.add("The Art of Swordsmanship");
        availableBooks.add("Secrets of the Castle");
    }

    // Displays the available books
    public void displayBooks() {
        System.out.println("--- Available Books ---");

        for (String book : availableBooks) {
            System.out.println("- " + book);
        }
    }

    // Allows the player to read a book
    public String readBook(String bookTitle) {
        if (bookTitle.equalsIgnoreCase("History of the Kingdom")) {
            return "This book tells the history of the kingdom.";
        }
        else if (bookTitle.equalsIgnoreCase("Legends of Dragons")) {
            return "This book describes the dragons and their weaknesses.";
        }
        else if (bookTitle.equalsIgnoreCase("The Art of Swordsmanship")) {
            return "This book teaches the techniques of sword fighting.";
        }
        else if (bookTitle.equalsIgnoreCase("Secrets of the Castle")) {
            return "This book mentions a hidden passage leading to the Throne Room.";
        }
        else {
            return "That book is not available in the library.";
        }
    }

    // Returns the library riddle
    public String getRiddle() {
        return riddleQuestion;
    }

    // Checks the player's answer
    public boolean solveRiddle(String answer) {
        if (answer != null &&
            answer.trim().equalsIgnoreCase(riddleAnswer)) {

            isRiddleSolved = true;
            System.out.println("Correct! You have solved the riddle.");
            return true;
        }

        System.out.println("That is not the correct answer.");
        return false;
    }

    // Unlocks the Throne Room door after solving the riddle
    public boolean unlockThroneRoomDoor() {
        if (!isRiddleSolved) {
            System.out.println("You must solve the riddle before unlocking the door.");
            return false;
        }

        for (Door door : doors) {
            if (door.attemptUnlock(riddleAnswer)) {
                System.out.println("The Throne Room door unlocks!");
                return true;
            }
        }

        return false;
    }

    // Explores the library
    @Override
    public void explore() {
        System.out.println("You enter the Library.");
        System.out.println("Tall bookshelves line the walls, filled with ancient books.");
        System.out.println("A mysterious riddle is carved into a stone pedestal.");

        displayBooks();

        System.out.println("\nRiddle: " + getRiddle());

        markExplored();
    }
}
