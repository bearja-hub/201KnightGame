
import java.util.ArrayList;
import java.util.List;

public abstract class Room {

    // Instance variables
    protected String roomSize;
    protected List<String> specialItems;
    protected int decisionCounter;
    protected boolean isExplored;
    protected List<Door> doors;
    protected String roomName;
    // The monster guarding this room, or null
    protected Monster monster;

    // Constructor
    public Room(String roomSize, String roomName) {
    	this.roomName = roomName;
        this.roomSize = roomSize;
        this.specialItems = new ArrayList<>();
        this.decisionCounter = 0;
        this.isExplored = false;
        this.doors = new ArrayList<>();
    }

    // Inspects the gear available in the room
    public String inspectGear() {
        if (specialItems.isEmpty()) {
            return "There is no special gear in this room.";
        }

        return "Special items in this room: " + specialItems;
    }

    // Handles leaving the room
    public void leaveRoom(Character character) {
        if (character == null) {
            return;
        }

        // The character can choose a door to leave through.
        // Door selection and movement can be handled by
        // Character, Game, or UI
    }

    // Marks the room as explored
    public void markExplored() {
        isExplored = true;
    }

    // Adds a door to rooms
    public void addDoor(Door door) {
        if (door != null) {
            doors.add(door);
        }
    }

    // Getters
    public String getRoomName() {
        return roomName;
    }
    
    public String getRoomSize() {
        return roomSize;
    }

    public List<String> getSpecialItems() {
        return specialItems;
    }

    public int getDecisionCounter() {
        return decisionCounter;
    }

    public boolean isExplored() {
        return isExplored;
    }

    public List<Door> getDoors() {
        return doors;
    }
    public Monster getMonster() {
        return monster;
    }

    public void setMonster(Monster monster) {
        this.monster = monster;
    }

    // True while a monster here is still standing
    public boolean hasLivingMonster() {
        return monster != null && !monster.isDefeated();
    }

    public abstract void explore();

    // Describes one thing in the room up close, for "look <thing>".
    // Gives null if there is nothing by that name. Rooms override this.
    public String examine(String thing) {
        return null;
    }
}
