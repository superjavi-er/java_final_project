import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * MenuPanel handles the three pre-battle screens with a bright platformer aesthetic:
 *   1. TITLE            - Sunny landscape title screen with Start Game button
 *   2. MODE_SELECT      - Player vs Computer or Player vs Player
 *   3. CHARACTER_SELECT - Pick elements & names for both fighters
 */
public class MenuPanel extends JPanel {

    /** Callback interface so GameWindow starts the battle without MenuPanel owning BattlePanel. */
    public interface StartBattleListener {
        void onStartBattle(Bender player1, Bender player2, boolean vsComputer);
    }

    private static final String CARD_TITLE = "TITLE";
    private static final String CARD_MODE = "MODE";
    private static final String CARD_CHAR_SELECT = "CHAR_SELECT";

    private final StartBattleListener listener;
    private final CardLayout cards = new CardLayout();
    private final Timer animTimer;
    private double animTime = 0.0;

    // Selection state
    private boolean vsComputer = true;
    private Element p1Element = null;
    private Element p2Element = null;
    private boolean pickingPlayerOne = true;
    private String p1CustomName = "";
    private String p2CustomName = "";

    // Character select UI components
    private JLabel selectHeaderLabel;
    private JLabel p1SummaryLabel;
    private JLabel p2SummaryLabel;
    private JTextField nameField;
    private JButton randomCpuButton;
    private JButton startBattleButton;
    private final ElementCard[] elementCards = new ElementCard[4];

    public MenuPanel(StartBattleListener listener) {
        this.listener = listener;
        setLayout(cards);

        add(buildTitleScreen(), CARD_TITLE);
        add(buildModeScreen(), CARD_MODE);
        add(buildCharacterSelectScreen(), CARD_CHAR_SELECT);

        animTimer = new Timer(33, e -> {
            animTime += 0.033;
            repaint();
        });
        animTimer.start();
    }

    public void resetToTitle() {
        resetSelections();
        animTimer.start();
        cards.show(this, CARD_TITLE);
    }

    public void resetToModeSelect() {
        resetSelections();
        animTimer.start();
        cards.show(this, CARD_MODE);
    }

    public void stopAnimation() {
        animTimer.stop();
    }

    private void resetSelections() {
        p1Element = null;
        p2Element = null;
        pickingPlayerOne = true;
        p1CustomName = "";
        p2CustomName = "";
        if (nameField != null) {
            nameField.setText("");
        }
        updateCharacterSelectUI();
    }

    // =========================================================================
    // 1. TITLE SCREEN
    // =========================================================================

    private JPanel buildTitleScreen() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int w = getWidth();
                int h = getHeight();

                BenderRenderer.drawMenuLandscape(g2, w, h, animTime);

                // Warm golden arcade plaque behind the title
                int plaqueW = Math.min(640, w - 80);
                int plaqueH = 128;
                int px = (w - plaqueW) / 2;
                int py = 46;
                g2.setColor(new Color(0, 0, 0, 55));
                g2.fillRoundRect(px + 6, py + 8, plaqueW, plaqueH, 24, 24);
                g2.setPaint(new GradientPaint(px, py, new Color(254, 240, 138),
                        px, py + plaqueH, new Color(245, 158, 11)));
                g2.fillRoundRect(px, py, plaqueW, plaqueH, 24, 24);
                g2.setColor(BenderRenderer.OUTLINE_DARK);
                g2.setStroke(new BasicStroke(4f));
                g2.drawRoundRect(px, py, plaqueW, plaqueH, 24, 24);

                // Draw the 4 elemental fighters standing on the sunny meadow
                Element[] all = { Element.WATER, Element.EARTH, Element.FIRE, Element.AIR };
                int spacing = Math.min(185, w / 5);
                int startX = w / 2 - (spacing * 3) / 2;
                int groundY = (int) (h * 0.84);
                for (int i = 0; i < all.length; i++) {
                    BenderRenderer.drawBender(g2, all[i], startX + i * spacing, groundY,
                            1.05, i < 2, animTime + i * 0.6, false, 0, false);
                }
            }
        };

        JPanel centerBox = new JPanel();
        centerBox.setOpaque(false);
        centerBox.setLayout(new BoxLayout(centerBox, BoxLayout.Y_AXIS));
        centerBox.setBorder(BorderFactory.createEmptyBorder(60, 40, 45, 40));

        JLabel title = new JLabel("ELEMENTAL BENDERS", SwingConstants.CENTER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(new Font("SansSerif", Font.BOLD, 44));
        title.setForeground(new Color(120, 53, 15));

        JLabel subtitle = new JLabel("World of Four Kingdoms — Turn-Based Arena", SwingConstants.CENTER);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        subtitle.setForeground(new Color(146, 64, 14));

        JButton startBtn = createArcadeButton("START GAME", new Color(34, 197, 94), new Color(21, 128, 61));
        startBtn.setPreferredSize(new Dimension(250, 58));
        startBtn.setMaximumSize(new Dimension(250, 58));
        startBtn.setFont(new Font("SansSerif", Font.BOLD, 21));
        startBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        startBtn.addActionListener(e -> cards.show(this, CARD_MODE));

        JLabel tipLabel = new JLabel("Element Cycle (+25%):  Water > Fire > Air > Earth > Water  |  Attack Keys: [1] [2] [3]  Meditate: [4/M]",
                SwingConstants.CENTER);
        tipLabel.setOpaque(true);
        tipLabel.setBackground(new Color(255, 251, 235, 225));
        tipLabel.setForeground(BenderRenderer.OUTLINE_DARK);
        tipLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        tipLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BenderRenderer.OUTLINE_DARK, 2),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        tipLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerBox.add(title);
        centerBox.add(Box.createVerticalStrut(6));
        centerBox.add(subtitle);
        centerBox.add(Box.createVerticalStrut(42));
        centerBox.add(startBtn);
        centerBox.add(Box.createVerticalStrut(18));
        centerBox.add(tipLabel);
        centerBox.add(Box.createVerticalGlue());

        panel.add(centerBox, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // 2. MODE SELECT SCREEN
    // =========================================================================

    private JPanel buildModeScreen() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                BenderRenderer.drawMenuLandscape((Graphics2D) g, getWidth(), getHeight(), animTime);
            }
        };

        JPanel headerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headerWrap.setOpaque(false);
        headerWrap.setBorder(BorderFactory.createEmptyBorder(34, 20, 10, 20));
        JLabel header = createBannerLabel("SELECT GAME MODE", 30);
        headerWrap.add(header);
        panel.add(headerWrap, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(18, 60, 40, 60));

        JButton pvcBtn = createArcadeButton("Player vs Computer", new Color(37, 99, 235), new Color(29, 78, 216));
        pvcBtn.setMaximumSize(new Dimension(360, 72));
        pvcBtn.setPreferredSize(new Dimension(360, 72));
        pvcBtn.setFont(new Font("SansSerif", Font.BOLD, 22));
        pvcBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        pvcBtn.addActionListener(e -> {
            vsComputer = true;
            resetSelections();
            cards.show(this, CARD_CHAR_SELECT);
        });

        JLabel pvcHint = createPillHint("Challenge an AI opponent across the elemental kingdoms.");

        JButton pvpBtn = createArcadeButton("Player vs Player", new Color(249, 115, 22), new Color(194, 65, 12));
        pvpBtn.setMaximumSize(new Dimension(360, 72));
        pvpBtn.setPreferredSize(new Dimension(360, 72));
        pvpBtn.setFont(new Font("SansSerif", Font.BOLD, 22));
        pvpBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        pvpBtn.addActionListener(e -> {
            vsComputer = false;
            resetSelections();
            cards.show(this, CARD_CHAR_SELECT);
        });

        JLabel pvpHint = createPillHint("2-player duel on the same keyboard & screen.");

        JButton backBtn = createArcadeButton("Back", new Color(100, 116, 139), new Color(71, 85, 105));
        backBtn.setMaximumSize(new Dimension(170, 44));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> cards.show(this, CARD_TITLE));

        center.add(Box.createVerticalGlue());
        center.add(pvcBtn);
        center.add(Box.createVerticalStrut(8));
        center.add(pvcHint);
        center.add(Box.createVerticalStrut(28));
        center.add(pvpBtn);
        center.add(Box.createVerticalStrut(8));
        center.add(pvpHint);
        center.add(Box.createVerticalStrut(32));
        center.add(backBtn);
        center.add(Box.createVerticalGlue());

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // 3. CHARACTER SELECT SCREEN
    // =========================================================================

    private JPanel buildCharacterSelectScreen() {
        JPanel panel = new JPanel(new BorderLayout(12, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                BenderRenderer.drawMenuLandscape((Graphics2D) g, getWidth(), getHeight(), animTime);
            }
        };
        panel.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        selectHeaderLabel = createBannerLabel("Step 1: Choose Player 1's Bender", 24);
        selectHeaderLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel summaryRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 6));
        summaryRow.setOpaque(false);

        p1SummaryLabel = createPillHint("Player 1: (not selected)");
        p1SummaryLabel.setForeground(new Color(3, 105, 161));

        p2SummaryLabel = createPillHint("Player 2: (not selected)");
        p2SummaryLabel.setForeground(new Color(194, 65, 12));

        summaryRow.add(p1SummaryLabel);
        summaryRow.add(p2SummaryLabel);

        topPanel.add(selectHeaderLabel);
        topPanel.add(Box.createVerticalStrut(6));
        topPanel.add(summaryRow);
        panel.add(topPanel, BorderLayout.NORTH);

        // 4 Element Cards
        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 14));
        grid.setOpaque(false);
        Element[] elements = { Element.WATER, Element.EARTH, Element.FIRE, Element.AIR };
        for (int i = 0; i < elements.length; i++) {
            ElementCard card = new ElementCard(elements[i]);
            elementCards[i] = card;
            grid.add(card);
        }
        panel.add(grid, BorderLayout.CENTER);

        // Bottom control bar inside a warm cream plaque
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        bottomBar.setBackground(new Color(255, 251, 235, 235));
        bottomBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BenderRenderer.OUTLINE_DARK, 3),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        JLabel nameLbl = new JLabel("Name (optional):");
        nameLbl.setForeground(BenderRenderer.OUTLINE_DARK);
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 13));

        nameField = new JTextField(11);
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 14));

        randomCpuButton = createArcadeButton("Random Opponent", new Color(139, 92, 246), new Color(109, 40, 217));
        randomCpuButton.addActionListener(e -> {
            if (p1Element == null) {
                return;
            }
            Element[] vals = Element.values();
            p2Element = vals[new Random().nextInt(vals.length)];
            pickingPlayerOne = false;
            updateCharacterSelectUI();
        });

        JButton resetPicksBtn = createArcadeButton("Reset", new Color(100, 116, 139), new Color(71, 85, 105));
        resetPicksBtn.addActionListener(e -> resetSelections());

        JButton backBtn = createArcadeButton("Back", new Color(100, 116, 139), new Color(71, 85, 105));
        backBtn.addActionListener(e -> cards.show(this, CARD_MODE));

        startBattleButton = createArcadeButton("START BATTLE!", new Color(34, 197, 94), new Color(21, 128, 61));
        startBattleButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        startBattleButton.addActionListener(e -> launchBattle());

        bottomBar.add(backBtn);
        bottomBar.add(nameLbl);
        bottomBar.add(nameField);
        bottomBar.add(randomCpuButton);
        bottomBar.add(resetPicksBtn);
        bottomBar.add(startBattleButton);
        panel.add(bottomBar, BorderLayout.SOUTH);

        updateCharacterSelectUI();
        return panel;
    }

    private void onElementClicked(Element el) {
        if (pickingPlayerOne) {
            p1Element = el;
            p1CustomName = nameField.getText().trim();
            nameField.setText("");
            pickingPlayerOne = false;
        } else {
            p2Element = el;
            p2CustomName = nameField.getText().trim();
        }
        updateCharacterSelectUI();
    }

    private void updateCharacterSelectUI() {
        if (selectHeaderLabel == null) {
            return;
        }
        if (p1Element == null) {
            selectHeaderLabel.setText("Step 1: Choose Player 1's Bender");
            p1CustomName = "";
            p2CustomName = "";
        } else if (p2Element == null) {
            selectHeaderLabel.setText(vsComputer
                    ? "Step 2: Choose Computer's Bender (or Random Opponent)"
                    : "Step 2: Choose Player 2's Bender");
        } else {
            selectHeaderLabel.setText("Ready! Click START BATTLE! (or click any card to swap)");
        }

        String p1Text = (p1Element == null)
                ? "Player 1: (choose element)"
                : "Player 1: " + effectiveName(p1Element, p1CustomName) + " (" + p1Element + ")";
        String oppLabel = vsComputer ? "Computer" : "Player 2";
        String p2Text = (p2Element == null)
                ? oppLabel + ": (choose element)"
                : oppLabel + ": " + effectiveName(p2Element, p2CustomName) + " (" + p2Element + ")";

        p1SummaryLabel.setText(p1Text);
        p2SummaryLabel.setText(p2Text);

        randomCpuButton.setVisible(vsComputer);
        randomCpuButton.setEnabled(p1Element != null);
        startBattleButton.setEnabled(p1Element != null && p2Element != null);

        for (ElementCard card : elementCards) {
            if (card != null) {
                card.repaint();
            }
        }
    }

    private String effectiveName(Element el, String custom) {
        return (custom != null && !custom.isEmpty()) ? custom : BenderRenderer.getDefaultName(el);
    }

    private void launchBattle() {
        if (p1Element == null || p2Element == null) {
            return;
        }
        String currentField = nameField.getText().trim();
        if (!pickingPlayerOne && !currentField.isEmpty()) {
            p2CustomName = currentField;
        }

        String p1Name = effectiveName(p1Element, p1CustomName);
        String p2Name = (vsComputer && p2CustomName.isEmpty())
                ? BenderRenderer.getDefaultName(p2Element) + " (CPU)"
                : effectiveName(p2Element, p2CustomName);

        Bender b1 = BenderRenderer.createBender(p1Element, p1Name);
        Bender b2 = BenderRenderer.createBender(p2Element, p2Name);
        listener.onStartBattle(b1, b2, vsComputer);
    }

    // =========================================================================
    // HELPER: Bright Platformer Character Card
    // =========================================================================

    private class ElementCard extends JPanel {
        private final Element element;
        private final Bender sampleBender;
        private boolean hovered = false;

        ElementCard(Element element) {
            this.element = element;
            this.sampleBender = BenderRenderer.createBender(element, BenderRenderer.getDefaultName(element));
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    onElementClicked(element);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            BenderRenderer.enableAntialiasing(g2);

            int w = getWidth();
            int h = getHeight();
            Color primary = BenderRenderer.getPrimaryColor(element);

            boolean isP1 = (p1Element == element);
            boolean isP2 = (p2Element == element);

            // Drop shadow
            g2.setColor(new Color(0, 0, 0, 50));
            g2.fillRoundRect(9, 10, w - 12, h - 12, 20, 20);

            // Cream / bright card background
            g2.setPaint(new GradientPaint(0, 0, new Color(255, 253, 245),
                    0, h, new Color(241, 245, 249)));
            g2.fillRoundRect(4, 4, w - 12, h - 12, 20, 20);

            // Colored top banner inside card
            g2.setPaint(new GradientPaint(4, 4, primary.brighter(), w - 12, 82, primary));
            g2.fillRoundRect(4, 4, w - 12, 74, 18, 18);

            // Card border
            if (isP1 || isP2) {
                g2.setColor(isP1 ? new Color(2, 132, 199) : new Color(234, 88, 12));
                g2.setStroke(new BasicStroke(4f));
            } else if (hovered) {
                g2.setColor(new Color(234, 179, 8));
                g2.setStroke(new BasicStroke(3.5f));
            } else {
                g2.setColor(BenderRenderer.OUTLINE_DARK);
                g2.setStroke(new BasicStroke(2.5f));
            }
            g2.drawRoundRect(4, 4, w - 12, h - 12, 20, 20);

            // Selection pill at top
            if (isP1 || isP2) {
                String badge = (isP1 && isP2) ? "P1 & " + (vsComputer ? "CPU" : "P2")
                        : (isP1 ? "PLAYER 1" : (vsComputer ? "COMPUTER" : "PLAYER 2"));
                g2.setColor(new Color(254, 240, 138));
                g2.fillRoundRect(w / 2 - 48, 10, 92, 20, 10, 10);
                g2.setColor(BenderRenderer.OUTLINE_DARK);
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(w / 2 - 48, 10, 92, 20, 10, 10);
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                int bw = g2.getFontMetrics().stringWidth(badge);
                g2.drawString(badge, w / 2 - bw / 2, 24);
            }

            // Fighter name & element
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 20));
            String title = sampleBender.getName();
            g2.drawString(title, (w - 4) / 2 - g2.getFontMetrics().stringWidth(title) / 2, 52);

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            String elStr = element.name() + " BENDER";
            g2.drawString(elStr, (w - 4) / 2 - g2.getFontMetrics().stringWidth(elStr) / 2, 70);

            // Mini grass & brick platform under character preview
            int previewGroundY = Math.min(238, (int) (h * 0.56));
            g2.setColor(new Color(168, 84, 38));
            g2.fillRoundRect(26, previewGroundY - 2, w - 58, 18, 8, 8);
            g2.setColor(new Color(34, 197, 94));
            g2.fillRoundRect(24, previewGroundY - 6, w - 54, 9, 6, 6);
            g2.setColor(BenderRenderer.OUTLINE_DARK);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawRoundRect(24, previewGroundY - 6, w - 54, 22, 8, 8);

            BenderRenderer.drawBender(g2, element, (w - 4) / 2, previewGroundY - 4, 0.85, true,
                    animTime, false, 0, false);

            // Stats & techniques
            int y = previewGroundY + 34;
            g2.setColor(BenderRenderer.OUTLINE_DARK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            String stats = "HP " + sampleBender.getMaxHealth() + " | Chi " + sampleBender.getMaxChi()
                    + " | ATK " + sampleBender.getAttack() + " | DEF " + sampleBender.getDefense();
            g2.drawString(stats, (w - 4) / 2 - g2.getFontMetrics().stringWidth(stats) / 2, y);

            y += 22;
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.setColor(new Color(51, 65, 85));
            String[] moves = sampleBender.getTechniqueNames();
            for (String move : moves) {
                String line = "• " + move;
                if (g2.getFontMetrics().stringWidth(line) > w - 28) {
                    line = line.substring(0, Math.min(line.length(), 28)) + "...";
                }
                g2.drawString(line, 16, y);
                y += 18;
            }
        }
    }

    private JLabel createBannerLabel(String text, int fontSize) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setOpaque(true);
        lbl.setBackground(new Color(254, 240, 138));
        lbl.setForeground(new Color(120, 53, 15));
        lbl.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BenderRenderer.OUTLINE_DARK, 3),
                BorderFactory.createEmptyBorder(8, 24, 8, 24)));
        return lbl;
    }

    private JLabel createPillHint(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setOpaque(true);
        lbl.setBackground(new Color(255, 251, 235, 235));
        lbl.setForeground(BenderRenderer.OUTLINE_DARK);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BenderRenderer.OUTLINE_DARK, 2),
                BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        return lbl;
    }

    private JButton createArcadeButton(String text, Color top, Color bottom) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                BenderRenderer.enableAntialiasing(g2);
                int w = getWidth();
                int h = getHeight();
                Color c1 = isEnabled() ? top : new Color(148, 163, 184);
                Color c2 = isEnabled() ? bottom : new Color(100, 116, 139);

                // Bottom arcade lip shadow
                g2.setColor(BenderRenderer.OUTLINE_DARK);
                g2.fillRoundRect(0, 3, w, h - 3, 14, 14);

                g2.setPaint(new GradientPaint(0, 0, c1, 0, h - 4, c2));
                g2.fillRoundRect(0, 0, w, h - 4, 14, 14);
                g2.setColor(BenderRenderer.OUTLINE_DARK);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(1, 1, w - 3, h - 6, 14, 14);
                super.paintComponent(g);
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 11, 16));
        return btn;
    }
}
