import javax.swing.JFrame;
import javax.swing.JTabbedPane;

// The app's main window. It holds the GameManager and shows the Game tab.
// (Later: it will autosave after every change and add the History tab.)
// BEYOND CSC110: "extends JFrame" means MainWindow is a kind of Swing window (inheritance).
public class MainWindow extends JFrame {
    private GameManager manager;

    public MainWindow() {
        manager = new GameManager();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Game", new BoardPanel(manager, this));
        add(tabs);

        setSize(460, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}
