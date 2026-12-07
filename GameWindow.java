import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * GameWindow is the main application JFrame that holds all GUI screens
 * (MenuPanel, BattlePanel, VictoryPanel) and switches between them with CardLayout.
 */
public class GameWindow extends JFrame {

    private static final String SCREEN_MENU = "MENU";
    private static final String SCREEN_BATTLE = "BATTLE";
    private static final String SCREEN_VICTORY = "VICTORY";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel container = new JPanel(cardLayout);

    private MenuPanel menuPanel;
    private BattlePanel battlePanel;
    private VictoryPanel victoryPanel;

    public GameWindow() {
        super("Elemental Benders — Arena Battle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(880, 620));
        setPreferredSize(new Dimension(1040, 720));

        menuPanel = new MenuPanel((p1, p2, vsComputer) -> startNewBattle(p1, p2, vsComputer));

        battlePanel = new BattlePanel(new BattlePanel.BattleEndListener() {
            @Override
            public void onBattleFinished(Battle battle, Bender winner) {
                showVictory(battle, winner);
            }

            @Override
            public void onReturnToMenu() {
                returnToMenu();
            }
        });

        victoryPanel = new VictoryPanel(new VictoryPanel.VictoryListener() {
            @Override
            public void onPlayAgain() {
                playAgain();
            }

            @Override
            public void onQuit() {
                quitGame();
            }
        });

        container.add(menuPanel, SCREEN_MENU);
        container.add(battlePanel, SCREEN_BATTLE);
        container.add(victoryPanel, SCREEN_VICTORY);

        setContentPane(container);
        pack();
        setLocationRelativeTo(null); // center window on screen
        cardLayout.show(container, SCREEN_MENU);
    }

    private void startNewBattle(Bender p1, Bender p2, boolean vsComputer) {
        menuPanel.stopAnimation();
        Battle battle = new Battle(p1, p2, vsComputer);
        battlePanel.startBattle(battle);
        cardLayout.show(container, SCREEN_BATTLE);
    }

    private void showVictory(Battle battle, Bender winner) {
        victoryPanel.showWinner(battle, winner);
        cardLayout.show(container, SCREEN_VICTORY);
    }

    private void returnToMenu() {
        menuPanel.resetToTitle();
        cardLayout.show(container, SCREEN_MENU);
    }

    private void playAgain() {
        victoryPanel.stopAnimation();
        menuPanel.resetToModeSelect();
        cardLayout.show(container, SCREEN_MENU);
    }

    private void quitGame() {
        menuPanel.stopAnimation();
        victoryPanel.stopAnimation();
        battlePanel.stopTimers();
        dispose();
        System.exit(0);
    }
}
