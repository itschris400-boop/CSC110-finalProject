import javax.swing.JFrame;
import javax.swing.JTabbedPane;

// The app's main window. It loads the saved games when it opens, holds the GameManager, and shows the Game tab.
// save() is called after every change (autosave, D9). If there is no save file yet, the sample games load instead.
// BEYOND CSC110: "extends JFrame" means MainWindow is a kind of Swing window (inheritance).
public class MainWindow extends JFrame {
    private static final String SAVE_FILE = "data/tictacno-save.txt";
    private static final String SAMPLE_FILE = "data/sample-save.txt";

    private GameManager manager;
    private GameFileStore store;

    public MainWindow() {
        store = new GameFileStore(SAVE_FILE);
        if (store.fileExists()) {
            manager = store.load();
        } else {
            manager = new GameFileStore(SAMPLE_FILE).load();
        }

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Game", new BoardPanel(manager, this));
        add(tabs);

        setSize(460, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // Writes every game to the save file. Returns "" if it worked, otherwise a message to show.
    public String save() {
        return store.save(manager);
    }
}
