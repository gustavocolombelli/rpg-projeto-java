import rpg.core.Game;
import rpg.view.Layout;

public class Main {
    public static void main(String[] args) {
        Game game = new Game();
        Layout view = new Layout(game);
        view.start();
    }
}