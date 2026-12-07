import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * VictoryPanel displays the winning bender on a sunny platformer podium,
 * match stats, and Play Again / Quit buttons.
 */
public class VictoryPanel extends JPanel {

    public interface VictoryListener {
        void onPlayAgain();
        void onQuit();
    }

    private final VictoryListener listener;
    private Bender winner;
    private int totalRounds;

    private final JLabel winnerTitleLabel;
    private final JLabel statsLabel;
    private final Timer animTimer;
    private double animTime = 0.0;

    public VictoryPanel(VictoryListener listener) {
        this.listener = listener;
        setLayout(new BorderLayout());

        JPanel centerCanvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int w = getWidth();
                int h = getHeight();

                BenderRenderer.drawMenuLandscape(g2, w, h, animTime);

                if (winner != null) {
                    Element el = winner.getElement();
                    int groundY = (int) (h * 0.84);

                    // Golden brick winner's podium on the grass
                    int podW = 190;
                    int podH = 44;
                    int px = w / 2 - podW / 2;
                    int py = groundY - podH;
                    g2.setPaint(new GradientPaint(px, py, new Color(253, 224, 71),
                            px, groundY, new Color(234, 179, 8)));
                    g2.fillRoundRect(px, py, podW, podH, 10, 10);
                    g2.setColor(BenderRenderer.OUTLINE_DARK);
                    g2.setStroke(new BasicStroke(3f));
                    g2.drawRoundRect(px, py, podW, podH, 10, 10);

                    BenderRenderer.drawElementEmblem(g2, el, w / 2, py - 150, 56, animTime);
                    BenderRenderer.drawBender(g2, el, w / 2, py - 2, 1.35, true,
                            animTime, false, 0, false);
                }
            }
        };
        centerCanvas.setLayout(new BorderLayout());

        // Top victory plaque
        JPanel topBox = new JPanel();
        topBox.setOpaque(false);
        topBox.setLayout(new BoxLayout(topBox, BoxLayout.Y_AXIS));
        topBox.setBorder(BorderFactory.createEmptyBorder(26, 20, 10, 20));

        winnerTitleLabel = new JLabel("VICTORY!", SwingConstants.CENTER);
        winnerTitleLabel.setOpaque(true);
        winnerTitleLabel.setBackground(new Color(254, 240, 138));
        winnerTitleLabel.setForeground(new Color(120, 53, 15));
        winnerTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        winnerTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        winnerTitleLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BenderRenderer.OUTLINE_DARK, 3),
                BorderFactory.createEmptyBorder(8, 28, 8, 28)));

        statsLabel = new JLabel("", SwingConstants.CENTER);
        statsLabel.setOpaque(true);
        statsLabel.setBackground(new Color(255, 251, 235, 235));
        statsLabel.setForeground(BenderRenderer.OUTLINE_DARK);
        statsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        statsLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BenderRenderer.OUTLINE_DARK, 2),
                BorderFactory.createEmptyBorder(6, 18, 6, 18)));

        topBox.add(winnerTitleLabel);
        topBox.add(Box.createVerticalStrut(10));
        topBox.add(statsLabel);

        // Bottom buttons: Play Again & Quit
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 20));
        buttonRow.setOpaque(false);

        JButton playAgainBtn = createButton("Play Again", new Color(34, 197, 94), new Color(21, 128, 61));
        playAgainBtn.addActionListener(e -> listener.onPlayAgain());

        JButton quitBtn = createButton("Quit", new Color(239, 68, 68), new Color(185, 28, 28));
        quitBtn.addActionListener(e -> listener.onQuit());

        buttonRow.add(playAgainBtn);
        buttonRow.add(quitBtn);

        centerCanvas.add(topBox, BorderLayout.NORTH);
        centerCanvas.add(buttonRow, BorderLayout.SOUTH);
        add(centerCanvas, BorderLayout.CENTER);

        animTimer = new Timer(33, e -> {
            animTime += 0.033;
            repaint();
        });
    }

    public void showWinner(Battle battle, Bender winner) {
        this.winner = winner;
        this.totalRounds = battle.getRound();
        winnerTitleLabel.setText(winner.getName() + " Wins!");
        statsLabel.setText(winner.getElement() + " Bender  |  Remaining HP: "
                + winner.getHealth() + "/" + winner.getMaxHealth()
                + "  |  Chi: " + winner.getChi() + "/" + winner.getMaxChi()
                + "  |  Rounds: " + totalRounds);
        animTimer.start();
        repaint();
    }

    public void stopAnimation() {
        animTimer.stop();
    }

    private JButton createButton(String text, Color top, Color bottom) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                BenderRenderer.enableAntialiasing(g2);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(BenderRenderer.OUTLINE_DARK);
                g2.fillRoundRect(0, 3, w, h - 3, 14, 14);
                g2.setPaint(new GradientPaint(0, 0, top, 0, h - 4, bottom));
                g2.fillRoundRect(0, 0, w, h - 4, 14, 14);
                g2.setColor(BenderRenderer.OUTLINE_DARK);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(1, 1, w - 3, h - 6, 14, 14);
                super.paintComponent(g);
            }
        };
        btn.setPreferredSize(new Dimension(185, 50));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 17));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
