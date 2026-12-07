import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

// The History tab: a Completed / Unfinished switch (D18), Player and Mode filters, a table of games,
// a Move Review box that lists the moves of the game picked in the table (F9), and a Totals table (F10).
// It asks the GameManager for the lists and filters; it never decides a rule itself.
// BEYOND CSC110: "extends JPanel" means HistoryPanel is a kind of Swing panel (inheritance).
public class HistoryPanel extends JPanel {
    private static final String ALL = "All";
    private static final String NO_MATCH = "No games match.";
    private static final String PICK_A_GAME = "Click a game to see its moves.";
    private static final String[] COLUMNS = {"#", "X", "O", "Mode", "Result", "Moves"};
    private static final String[] TOTALS_COLUMNS = {"Name", "W", "L", "D"};
    private static final String NO_COMPLETED = "No completed games.";

    private GameManager manager;
    private JRadioButton completedButton;
    private JRadioButton unfinishedButton;
    private JComboBox<String> playerBox;
    private JComboBox<String> modeBox;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextArea reviewArea;
    private DefaultTableModel totalsModel;
    private ArrayList<Game> shownGames;
    private JLabel emptyLabel;
    private boolean refreshing;

    public HistoryPanel(GameManager manager) {
        this.manager = manager;
        this.refreshing = false;

        // BEYOND CSC110: a layout manager decides where Swing puts each part of the panel.
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildFilterBar(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildRightSide(), BorderLayout.EAST);
        emptyLabel = new JLabel(" ");
        add(emptyLabel, BorderLayout.SOUTH);
        refresh();
    }

    // The row of controls above the table: the list switch and the two filters.
    private JPanel buildFilterBar() {
        completedButton = new JRadioButton("Completed", true);
        unfinishedButton = new JRadioButton("Unfinished");
        // BEYOND CSC110: a ButtonGroup makes sure only one radio button is picked at a time.
        ButtonGroup group = new ButtonGroup();
        group.add(completedButton);
        group.add(unfinishedButton);

        playerBox = new JComboBox<String>();
        modeBox = new JComboBox<String>(new String[] {ALL, Game.TWO_PLAYER, Game.VS_COMPUTER});

        // BEYOND CSC110: a lambda (e -> ...) is a tiny method that runs when the control changes.
        completedButton.addActionListener(e -> refresh());
        unfinishedButton.addActionListener(e -> refresh());
        playerBox.addActionListener(e -> filterChanged());
        modeBox.addActionListener(e -> filterChanged());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        bar.add(completedButton);
        bar.add(unfinishedButton);
        bar.add(new JLabel("  Player:"));
        bar.add(playerBox);
        bar.add(new JLabel("Mode:"));
        bar.add(modeBox);
        return bar;
    }

    // The table of games. BEYOND CSC110: a JTable shows rows and columns; its "model" holds the data.
    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            // BEYOND CSC110: this small override stops players from typing into the table cells.
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        // BEYOND CSC110: this lambda runs whenever the player clicks a different row in the table.
        table.getSelectionModel().addListSelectionListener(e -> showReview());
        return new JScrollPane(table);
    }

    // The right side of the tab: Move Review on top, Totals underneath.
    private JPanel buildRightSide() {
        JPanel side = new JPanel(new BorderLayout(0, 8));
        side.add(buildReviewBox(), BorderLayout.CENTER);
        side.add(buildTotalsBox(), BorderLayout.SOUTH);
        return side;
    }

    // The Totals table (Name, W, L, D). It always uses every completed game, not the filters.
    private JScrollPane buildTotalsBox() {
        totalsModel = new DefaultTableModel(TOTALS_COLUMNS, 0) {
            // BEYOND CSC110: this small override stops players from typing into the table cells.
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JScrollPane scroll = new JScrollPane(new JTable(totalsModel));
        scroll.setBorder(BorderFactory.createTitledBorder("Totals (completed games only)"));
        // BEYOND CSC110: a preferred size tells the layout how big to make this box.
        scroll.setPreferredSize(new Dimension(240, 150));
        return scroll;
    }

    // One row per player name from GameManager.getTotals, or a single "No completed games." row.
    private void fillTotals() {
        totalsModel.setRowCount(0);
        ArrayList<PlayerTotals> totals = manager.getTotals();
        if (totals.size() == 0) {
            Object[] row = {NO_COMPLETED, "", "", ""};
            totalsModel.addRow(row);
        }
        for (PlayerTotals playerTotals : totals) {
            Object[] row = {playerTotals.getName(), playerTotals.getWins(),
                    playerTotals.getLosses(), playerTotals.getDraws()};
            totalsModel.addRow(row);
        }
    }

    // The Move Review box: a read-only text area with a title border, beside the table.
    private JScrollPane buildReviewBox() {
        reviewArea = new JTextArea(PICK_A_GAME, 15, 21);
        reviewArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(reviewArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Move Review"));
        return scroll;
    }

    // Lists every move of the picked game, one per line, in the order they were played.
    private void showReview() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shownGames.size()) {
            reviewArea.setText(PICK_A_GAME);
            return;
        }
        Game game = shownGames.get(row);
        String text = game.getXName() + " (X) vs " + game.getOName() + " (O): " + game.getResultText() + "\n\n";
        for (Move move : game.getMoves()) {
            text = text + move.toString() + "\n";
        }
        reviewArea.setText(text);
        reviewArea.setCaretPosition(0);
    }

    // Called when a dropdown changes. Skipped while refresh() is refilling the Player list.
    private void filterChanged() {
        if (!refreshing) {
            refresh();
        }
    }

    // Reloads the Player list, the games table, and the Totals from the manager. MainWindow calls this when the tab opens.
    public void refresh() {
        refreshing = true;
        refillPlayerBox();
        refreshing = false;
        shownGames = getShownGames();
        fillTable(shownGames);
        fillTotals();
        reviewArea.setText(PICK_A_GAME);
    }

    // Puts every player name in the Player dropdown, keeping the current choice if it still exists.
    private void refillPlayerBox() {
        String chosen = (String) playerBox.getSelectedItem();
        playerBox.removeAllItems();
        playerBox.addItem(ALL);
        ArrayList<String> names = manager.getPlayerNames();
        for (String name : names) {
            playerBox.addItem(name);
        }
        if (chosen != null && names.contains(chosen)) {
            playerBox.setSelectedItem(chosen);
        }
    }

    // The chosen list (Completed or Unfinished) after the Player and Mode filters.
    private ArrayList<Game> getShownGames() {
        ArrayList<Game> games = manager.getHistoryCompletedGames();
        if (unfinishedButton.isSelected()) {
            games = manager.getUnfinishedGames();
        }
        String player = (String) playerBox.getSelectedItem();
        if (!player.equals(ALL)) {
            games = manager.filterByPlayer(games, player);
        }
        String mode = (String) modeBox.getSelectedItem();
        if (!mode.equals(ALL)) {
            games = manager.filterByMode(games, mode);
        }
        return games;
    }

    // One table row per game, numbered from 1. If no games are left, the label under the table says so.
    private void fillTable(ArrayList<Game> games) {
        tableModel.setRowCount(0);
        if (games.size() == 0) {
            emptyLabel.setText(NO_MATCH);
        } else {
            emptyLabel.setText(" ");
        }
        for (int i = 0; i < games.size(); i++) {
            Game game = games.get(i);
            Object[] row = {i + 1, game.getXName(), game.getOName(), game.getMode(),
                    game.getResultText(), game.getMoves().size()};
            tableModel.addRow(row);
        }
    }
}
