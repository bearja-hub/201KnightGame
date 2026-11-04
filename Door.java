
public class Door {

    private Room destination;
    private boolean isLocked;
    private String requiredKey;
    private String riddle;
    private String correctAnswer;

    public Door(Room destination, boolean isLocked,
                String requiredKey, String riddle,
                String correctAnswer) {
        this.destination = destination;
        this.isLocked = isLocked;
        this.requiredKey = requiredKey;
        this.riddle = riddle;
        this.correctAnswer = correctAnswer;
    }

    public boolean attemptUnlock(String answer) {
        if (answer != null && correctAnswer != null
                && answer.trim().equalsIgnoreCase(correctAnswer.trim())) {
            isLocked = false;
            return true;
        }

        return false;
    }

    public boolean unlockWithKey(String key) {
        if (key != null && requiredKey != null
                && key.equalsIgnoreCase(requiredKey)) {
            isLocked = false;
            return true;
        }

        return false;
    }

    public void enter(character character) {
        if (isLocked) {
            System.out.println("The door is locked!");
            return;
        }

        if (character != null && destination != null) {
            character.move(destination.getRoomName());
        }
    }
}
 
