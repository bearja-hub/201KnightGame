public class StartingRoom extends Room {

    public StartingRoom() {
        super("Starting Room", "Medium");
    }

    @Override
    public void explore() {
        System.out.println("You are in the Starting Room.");
        System.out.println("You stand in a stone chamber lit by flickering torches.");
        System.out.println("You see a wooden table, an old book, and several doors.");

        markExplored();
    }

    public void searchForSecrets() {
        System.out.println("You search the room for hidden secrets...");
        System.out.println("You notice strange markings carved into the wall.");
    }

    public void displayPaths() {
        System.out.println("Available paths:");

        // Display the doors connected to this room.
        for (int i = 0; i < doors.size(); i++) {
            System.out.println((i + 1) + ". Door " + (i + 1));
        }
    }
}