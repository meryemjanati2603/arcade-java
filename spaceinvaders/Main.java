//Main.java
public class Main {
    public static void main(String[] arg) {
        View view = new View();
        SpaceInvaders game = new SpaceInvaders(view);
        Controller controller = new Controller(view, game);
    }
}
