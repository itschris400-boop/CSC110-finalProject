import javax.swing.JFrame;
import javax.swing.JTabbedPane;

// The app's main window. For now it holds one Two Player game and shows it on the Game tab.
// (Later: it will hold the GameManager, autosave after every change, and add the History tab.)
// BEYOND CSC110: "extends JFrame" means MainWindow is a kind of Swing window (inheritance).
public class MainWindow extends JFrame {

    public MainWindow() {
        Game game = new Game("Player X", "Player O", Game.TWO_PLAYER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Game", new BoardPanel(game, this));
        add(tabs);

        setSize(460, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}
