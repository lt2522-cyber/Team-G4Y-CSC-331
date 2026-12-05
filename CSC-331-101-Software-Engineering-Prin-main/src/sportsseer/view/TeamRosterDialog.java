package sportsseer.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import sportsseer.model.PlayerSeason;
import sportsseer.model.TeamSeason;

/**
 * Pop-up window that shows one team-season's record and its full
 * roster, so a user can look at either side of a matchup without
 * leaving the Matchup Prediction tab. Team A and Team B share this
 * one class. It only displays data handed to it by the frame; it
 * never changes the frame's selections or results.
 */
public final class TeamRosterDialog extends JDialog {

    // needed because JDialog is Serializable
    private static final long serialVersionUID = 1L;

    // starting dialog size in pixels (user can resize)
    private static final int WIDTH = 620;
    private static final int HEIGHT = 440;

    // roster table column headers
    private static final String[] COLUMNS = {"Player", "Points/Game",
        "Rebounds/Game", "Assists/Game", "3PT%"};

    // preferred width of the Player column, wider than the numbers
    private static final int PLAYER_COLUMN_WIDTH = 180;

    /**
     * Builds the dialog. Call setVisible(true) to show it.
     * @param owner the main window, which owns this dialog
     * @param team the team-season to show
     * @param players that team's players that season
     */
    public TeamRosterDialog(JFrame owner, TeamSeason team,
            List<PlayerSeason> players) {
        super(owner, team.toString(), ModalityType.DOCUMENT_MODAL);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(buildHeader(team), BorderLayout.NORTH);
        content.add(buildRoster(players), BorderLayout.CENTER);
        content.add(buildButtons(), BorderLayout.SOUTH);
        setContentPane(content);

        // closing only disposes this dialog; the main window is untouched
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setResizable(true);
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(owner);
    }

    /**
     * @param team the team-season
     * @return heading plus record and scoring averages
     */
    private JPanel buildHeader(TeamSeason team) {
        JLabel heading = new JLabel(team.getTeamName() + " ("
                + team.getSeason() + ")");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 16f));

        JPanel stats = new JPanel(new GridLayout(0, 2, 12, 4));
        stats.add(new JLabel("Wins: " + team.getWins()));
        stats.add(new JLabel("Losses: " + team.getLosses()));
        stats.add(new JLabel("Points per game: "
                + SportsSeerFrame.stat(team.getPointsPerGame())));
        stats.add(new JLabel("Points allowed per game: "
                + SportsSeerFrame.stat(team.getPointsAllowedPerGame())));

        JPanel header = new JPanel(new BorderLayout(4, 8));
        header.add(heading, BorderLayout.NORTH);
        header.add(stats, BorderLayout.CENTER);
        return header;
    }

    /**
     * @param players the roster, already filtered by the controller
     * @return a scrollable read-only table, or a message if empty
     */
    private JComponent buildRoster(List<PlayerSeason> players) {
        if (players.isEmpty()) {
            JLabel none = new JLabel(
                    "No player data is available for this team-season.",
                    SwingConstants.CENTER);
            none.setBorder(BorderFactory.createEtchedBorder());
            return none;
        }

        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
            private static final long serialVersionUID = 1L;

            /** The roster is for viewing only. */
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (PlayerSeason p : players) {
            model.addRow(new Object[] {p.getPlayerName(),
                SportsSeerFrame.stat(p.getPointsPerGame()),
                SportsSeerFrame.stat(p.getReboundsPerGame()),
                SportsSeerFrame.stat(p.getAssistsPerGame()),
                SportsSeerFrame.stat(p.getThreePointPercentage())});
        }

        JTable table = new JTable(model);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);

        // right-align the number columns so decimals line up
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c = 1; c < COLUMNS.length; c++) {
            table.getColumnModel().getColumn(c).setCellRenderer(right);
        }
        table.getColumnModel().getColumn(0)
                .setPreferredWidth(PLAYER_COLUMN_WIDTH);

        JPanel roster = new JPanel(new BorderLayout(4, 4));
        roster.add(new JLabel("Roster (" + players.size() + " players)"),
                BorderLayout.NORTH);
        roster.add(new JScrollPane(table), BorderLayout.CENTER);
        return roster;
    }

    /** @return the Close button row (Escape also closes) */
    private JPanel buildButtons() {
        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(close);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.add(close);
        return buttons;
    }
}
