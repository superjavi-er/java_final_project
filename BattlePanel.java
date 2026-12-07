import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * BattlePanel displays the 2D landscape arena, HP/chi bars above each fighter,
 * turn indicator, technique buttons + keyboard bindings ([1] [2] [3] [4/M]),
 * scrolling battle log, and javax.swing.Timer animations.
 */
public class BattlePanel extends JPanel {

    /** Callback interface so GameWindow handles screen transitions. */
    public interface BattleEndListener {
        void onBattleFinished(Battle battle, Bender winner);
        void onReturnToMenu();
    }

    private final BattleEndListener listener;
    private Battle battle;

    // Top HUD & Bottom Controls
    private final JLabel turnBannerLabel;
    private final JButton[] techniqueButtons = new JButton[3];
    private final JButton meditateButton;
    private final JTextArea battleLogArea;
    private final ArenaCanvas arenaCanvas;

    // Animation loop (~60 FPS) and one-shot delay timers
    private final Timer frameTimer;
    private Timer pendingDelayTimer;
    private double idleTime = 0.0;

    // Active technique animation state
    private boolean animatingMove = false;
    private double moveProgress = 0.0;
    private Element animElement = Element.AIR;
    private int animChoice = 1;
    private boolean animIsMeditate = false;
    private boolean animCasterIsP1 = true;
    private boolean impactTriggered = false;

    // Pending outcome calculated when a move runs, applied visually at impact
    private int p1DamageTaken = 0;
    private int p2DamageTaken = 0;
    private int p1Healed = 0;
    private int p2Healed = 0;
    private boolean p1JustStunned = false;
    private boolean p2JustStunned = false;

    // Hit shake & flash state for each fighter
    private double p1ShakeTimer = 0.0;
    private double p2ShakeTimer = 0.0;

    // Floating combat numbers ("-18", "+25 HP", "STUNNED!")
    private final List<FloatingText> floatingTexts = new ArrayList<>();

    public BattlePanel(BattleEndListener listener) {
        this.listener = listener;
        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(146, 64, 14));

        // ----- Top Arcade Scoreboard Bar -----
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setBackground(new Color(254, 240, 138));
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, BenderRenderer.OUTLINE_DARK),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));

        JLabel keyHintLabel = new JLabel("Keys: [1] [2] [3] Attack  |  [4 / M] Meditate");
        keyHintLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        keyHintLabel.setForeground(new Color(120, 53, 15));

        turnBannerLabel = new JLabel("Battle Starting...", SwingConstants.CENTER);
        turnBannerLabel.setFont(new Font("SansSerif", Font.BOLD, 19));
        turnBannerLabel.setForeground(BenderRenderer.OUTLINE_DARK);

        JButton menuBtn = createActionButton("Main Menu", new Color(100, 116, 139));
        menuBtn.setPreferredSize(new Dimension(115, 34));
        menuBtn.addActionListener(e -> {
            stopTimers();
            Bender.setLogListener(null);
            listener.onReturnToMenu();
        });

        topBar.add(keyHintLabel, BorderLayout.WEST);
        topBar.add(turnBannerLabel, BorderLayout.CENTER);
        topBar.add(menuBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ----- Center 2D Arena Canvas -----
        arenaCanvas = new ArenaCanvas();
        add(arenaCanvas, BorderLayout.CENTER);

        // ----- Bottom Brick/Wood Control Bar: 3 Techniques + Meditate | Scrolling Log -----
        JPanel bottomPanel = new JPanel(new BorderLayout(14, 0));
        bottomPanel.setBackground(new Color(120, 53, 15));
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, BenderRenderer.OUTLINE_DARK),
                BorderFactory.createEmptyBorder(10, 16, 12, 16)));
        bottomPanel.setPreferredSize(new Dimension(0, 152));

        JPanel movesGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        movesGrid.setOpaque(false);
        movesGrid.setPreferredSize(new Dimension(540, 126));

        for (int i = 0; i < 3; i++) {
            final int choice = i + 1;
            techniqueButtons[i] = createActionButton("[" + choice + "] Technique " + choice, new Color(37, 99, 235));
            techniqueButtons[i].addActionListener(e -> onHumanPickTechnique(choice));
            movesGrid.add(techniqueButtons[i]);
        }

        meditateButton = createActionButton("[4/M] Meditate (+" + Bender.MEDITATE_CHI + " chi)", new Color(22, 163, 74));
        meditateButton.addActionListener(e -> onHumanPickMeditate());
        movesGrid.add(meditateButton);

        battleLogArea = new JTextArea();
        battleLogArea.setEditable(false);
        battleLogArea.setLineWrap(true);
        battleLogArea.setWrapStyleWord(true);
        battleLogArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        battleLogArea.setBackground(new Color(255, 251, 235));
        battleLogArea.setForeground(BenderRenderer.OUTLINE_DARK);
        battleLogArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JScrollPane logScroll = new JScrollPane(battleLogArea);
        logScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BenderRenderer.OUTLINE_DARK, 2),
                "Battle Log",
                0, 0,
                new Font("SansSerif", Font.BOLD, 12),
                new Color(254, 240, 138)));
        logScroll.getViewport().setBackground(new Color(255, 251, 235));

        bottomPanel.add(movesGrid, BorderLayout.WEST);
        bottomPanel.add(logScroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Bind keyboard keys [1], [2], [3], [4], [M] across the focused window
        setupKeyboardBindings();

        frameTimer = new Timer(16, e -> onAnimationTick());
    }

    /**
     * Registers Swing KeyBindings (WHEN_IN_FOCUSED_WINDOW) so keys 1, 2, 3, and 4/M
     * trigger attacks and meditate regardless of which button currently has focus.
     */
    private void setupKeyboardBindings() {
        InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();

        bindKey(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_1, 0), "tech1", () -> onHumanPickTechnique(1));
        bindKey(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD1, 0), "tech1", () -> onHumanPickTechnique(1));

        bindKey(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_2, 0), "tech2", () -> onHumanPickTechnique(2));
        bindKey(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0), "tech2", () -> onHumanPickTechnique(2));

        bindKey(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_3, 0), "tech3", () -> onHumanPickTechnique(3));
        bindKey(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD3, 0), "tech3", () -> onHumanPickTechnique(3));

        bindKey(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_4, 0), "meditate", this::onHumanPickMeditate);
        bindKey(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD4, 0), "meditate", this::onHumanPickMeditate);
        bindKey(inputMap, actionMap, KeyStroke.getKeyStroke(KeyEvent.VK_M, 0), "meditate", this::onHumanPickMeditate);
    }

    private void bindKey(InputMap im, ActionMap am, KeyStroke key, String actionKey, Runnable runnable) {
        im.put(key, actionKey);
        am.put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isShowing()) {
                    runnable.run();
                }
            }
        });
    }

    /** Starts a fresh battle and kicks off Turn 1. */
    public void startBattle(Battle newBattle) {
        stopTimers();
        this.battle = newBattle;
        this.animatingMove = false;
        this.p1ShakeTimer = 0.0;
        this.p2ShakeTimer = 0.0;
        this.floatingTexts.clear();

        battleLogArea.setText("");
        Bender.setLogListener(this::appendLogLine);

        Bender p1 = battle.getPlayer1();
        Bender p2 = battle.getPlayer2();
        appendLogLine("=== " + p1.getName() + " (" + p1.getElement() + ") vs "
                + p2.getName() + " (" + p2.getElement() + ") ===");

        frameTimer.start();
        beginCurrentTurn();
    }

    public void stopTimers() {
        frameTimer.stop();
        if (pendingDelayTimer != null) {
            pendingDelayTimer.stop();
            pendingDelayTimer = null;
        }
    }

    private void appendLogLine(String line) {
        battleLogArea.append(line + "\n");
        battleLogArea.setCaretPosition(battleLogArea.getDocument().getLength());
    }

    // =========================================================================
    // TURN FLOW
    // =========================================================================

    private void beginCurrentTurn() {
        if (battle == null || battle.isBattleOver()) {
            finishBattle();
            return;
        }

        boolean canAct = battle.beginTurn();
        Bender active = battle.getAttacker();
        updateMoveButtons();

        if (!canAct) {
            setButtonsEnabled(false);
            turnBannerLabel.setText("Round " + battle.getRound() + " — " + active.getName() + " is STUNNED! (Turn skipped)");
            spawnFloatingText(active == battle.getPlayer1(), "STUN SKIP!", new Color(234, 179, 8));

            scheduleDelay(950, () -> {
                battle.endTurn();
                beginCurrentTurn();
            });
            return;
        }

        if (battle.isComputerTurn()) {
            setButtonsEnabled(false);
            turnBannerLabel.setText("Round " + battle.getRound() + " — " + active.getName() + " is thinking...");
            scheduleDelay(850, this::executeComputerMove);
        } else {
            String side = (active == battle.getPlayer1()) ? "Player 1" : "Player 2";
            turnBannerLabel.setText("Round " + battle.getRound() + " — " + active.getName() + "'s Turn (" + side + ")");
            updateMoveButtons();
        }
    }

    private void onHumanPickTechnique(int choice) {
        if (animatingMove || battle == null || battle.isBattleOver() || battle.isComputerTurn()) {
            return;
        }
        // Respect chi affordability for both mouse clicks and keyboard keys [1]-[3]
        if (!techniqueButtons[choice - 1].isEnabled()) {
            return;
        }
        executeMoveAndAnimate(choice, false);
    }

    private void onHumanPickMeditate() {
        if (animatingMove || battle == null || battle.isBattleOver() || battle.isComputerTurn()) {
            return;
        }
        if (!meditateButton.isEnabled()) {
            return;
        }
        executeMoveAndAnimate(0, true);
    }

    private void executeComputerMove() {
        if (battle == null || battle.isBattleOver()) {
            finishBattle();
            return;
        }
        int move = battle.chooseComputerMove();
        if (move == 0) {
            executeMoveAndAnimate(0, true);
        } else {
            executeMoveAndAnimate(move, false);
        }
    }

    private void executeMoveAndAnimate(int choice, boolean isMeditate) {
        Bender p1 = battle.getPlayer1();
        Bender p2 = battle.getPlayer2();
        Bender active = battle.getAttacker();

        int p1HpBefore = p1.getHealth();
        int p2HpBefore = p2.getHealth();
        boolean p1StunBefore = p1.isStunned();
        boolean p2StunBefore = p2.isStunned();

        if (isMeditate) {
            battle.performMeditate();
        } else {
            boolean ok = battle.performTechnique(choice);
            if (!ok) {
                updateMoveButtons();
                return;
            }
        }

        p1DamageTaken = Math.max(0, p1HpBefore - p1.getHealth());
        p2DamageTaken = Math.max(0, p2HpBefore - p2.getHealth());
        p1Healed = Math.max(0, p1.getHealth() - p1HpBefore);
        p2Healed = Math.max(0, p2.getHealth() - p2HpBefore);
        p1JustStunned = !p1StunBefore && p1.isStunned();
        p2JustStunned = !p2StunBefore && p2.isStunned();

        setButtonsEnabled(false);

        animElement = active.getElement();
        animChoice = choice;
        animIsMeditate = isMeditate;
        animCasterIsP1 = (active == p1);
        animatingMove = true;
        moveProgress = 0.0;
        impactTriggered = false;
    }

    private void onAnimationTick() {
        double dt = 0.016;
        idleTime += dt;

        if (p1ShakeTimer > 0) {
            p1ShakeTimer = Math.max(0.0, p1ShakeTimer - dt);
        }
        if (p2ShakeTimer > 0) {
            p2ShakeTimer = Math.max(0.0, p2ShakeTimer - dt);
        }

        Iterator<FloatingText> it = floatingTexts.iterator();
        while (it.hasNext()) {
            FloatingText ft = it.next();
            ft.age += dt;
            ft.y -= 36 * dt;
            if (ft.age >= ft.lifetime) {
                it.remove();
            }
        }

        if (animatingMove) {
            moveProgress += dt / 0.68;

            if (!impactTriggered && moveProgress >= 0.72) {
                impactTriggered = true;
                triggerImpactEffects();
            }

            if (moveProgress >= 1.0) {
                moveProgress = 1.0;
                animatingMove = false;

                if (battle.isBattleOver()) {
                    turnBannerLabel.setText(battle.getWinner().getName() + " wins the battle!");
                    scheduleDelay(750, this::finishBattle);
                } else {
                    battle.endTurn();
                    beginCurrentTurn();
                }
            }
        }

        arenaCanvas.repaint();
    }

    private void triggerImpactEffects() {
        if (p1DamageTaken > 0) {
            p1ShakeTimer = 0.36;
            spawnFloatingText(true, "-" + p1DamageTaken, new Color(220, 38, 38));
        }
        if (p2DamageTaken > 0) {
            p2ShakeTimer = 0.36;
            spawnFloatingText(false, "-" + p2DamageTaken, new Color(220, 38, 38));
        }
        if (p1Healed > 0) {
            spawnFloatingText(true, "+" + p1Healed + " HP", new Color(22, 163, 74));
        }
        if (p2Healed > 0) {
            spawnFloatingText(false, "+" + p2Healed + " HP", new Color(22, 163, 74));
        }
        if (p1JustStunned) {
            spawnFloatingText(true, "STUNNED!", new Color(234, 179, 8));
        }
        if (p2JustStunned) {
            spawnFloatingText(false, "STUNNED!", new Color(234, 179, 8));
        }
        if (animIsMeditate) {
            spawnFloatingText(animCasterIsP1, "+" + Bender.MEDITATE_CHI + " CHI", new Color(2, 132, 199));
        }
    }

    private void spawnFloatingText(boolean onPlayerOne, String text, Color color) {
        int w = Math.max(800, arenaCanvas.getWidth());
        int h = Math.max(400, arenaCanvas.getHeight());
        int x = onPlayerOne ? (int) (w * 0.24) : (int) (w * 0.76);
        int y = (int) (h * 0.42) - floatingTexts.size() * 18;
        floatingTexts.add(new FloatingText(text, x, y, color));
    }

    private void finishBattle() {
        stopTimers();
        Bender.setLogListener(null);
        if (battle != null && battle.getWinner() != null) {
            listener.onBattleFinished(battle, battle.getWinner());
        }
    }

    private void scheduleDelay(int delayMs, Runnable action) {
        if (pendingDelayTimer != null) {
            pendingDelayTimer.stop();
        }
        pendingDelayTimer = new Timer(delayMs, e -> {
            pendingDelayTimer = null;
            action.run();
        });
        pendingDelayTimer.setRepeats(false);
        pendingDelayTimer.start();
    }

    // =========================================================================
    // BUTTON STATE UPDATES
    // =========================================================================

    private void updateMoveButtons() {
        if (battle == null) {
            return;
        }
        Bender active = battle.getAttacker();
        String[] names = active.getTechniqueNames();
        int[] costs = active.getTechniqueCosts();
        boolean humanCanClick = !battle.isComputerTurn() && !animatingMove && !battle.isBattleOver();

        Color baseColor = BenderRenderer.getPrimaryColor(active.getElement());
        for (int i = 0; i < 3; i++) {
            JButton btn = techniqueButtons[i];
            btn.setText("[" + (i + 1) + "] " + names[i]);
            btn.putClientProperty("baseColor", baseColor);
            boolean affordable = active.getChi() >= costs[i];
            btn.setEnabled(humanCanClick && affordable);
            btn.repaint();
        }
        meditateButton.setEnabled(humanCanClick);
        meditateButton.repaint();
    }

    private void setButtonsEnabled(boolean enabled) {
        for (JButton btn : techniqueButtons) {
            btn.setEnabled(enabled);
        }
        meditateButton.setEnabled(enabled);
    }

    // =========================================================================
    // 2D ARENA CANVAS (Graphics2D rendering)
    // =========================================================================

    private class ArenaCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (battle == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g;
            BenderRenderer.enableAntialiasing(g2);

            int w = getWidth();
            int h = getHeight();
            Bender p1 = battle.getPlayer1();
            Bender p2 = battle.getPlayer2();

            // 1. Bright landscape arena background
            BenderRenderer.drawArenaBackground(g2, w, h, p1.getElement(), p2.getElement(), idleTime);

            int groundY = (int) (h * 0.76) - 4;
            int p1BaseX = (int) (w * 0.24);
            int p2BaseX = (int) (w * 0.76);

            int p1Lunge = (animatingMove && animCasterIsP1 && !animIsMeditate)
                    ? (int) (Math.sin(moveProgress * Math.PI) * 34) : 0;
            int p2Lunge = (animatingMove && !animCasterIsP1 && !animIsMeditate)
                    ? -(int) (Math.sin(moveProgress * Math.PI) * 34) : 0;

            int p1ShakeX = (p1ShakeTimer > 0) ? (int) (Math.sin(p1ShakeTimer * 55) * 10 * (p1ShakeTimer / 0.36)) : 0;
            int p2ShakeX = (p2ShakeTimer > 0) ? (int) (Math.sin(p2ShakeTimer * 55) * 10 * (p2ShakeTimer / 0.36)) : 0;

            double scale = Math.max(0.85, Math.min(1.25, h / 430.0));

            // 2. Fighters standing on the grassy platform facing each other
            BenderRenderer.drawBender(g2, p1.getElement(), p1BaseX + p1Lunge + p1ShakeX, groundY,
                    scale, true, idleTime, p1.isStunned(), p1.getGuardPercent(), p1ShakeTimer > 0.22);

            BenderRenderer.drawBender(g2, p2.getElement(), p2BaseX + p2Lunge + p2ShakeX, groundY,
                    scale, false, idleTime + 1.0, p2.isStunned(), p2.getGuardPercent(), p2ShakeTimer > 0.22);

            // 3. Crisp cream/white HUD plaques with HP & Chi bars above each fighter
            int barCenterY = groundY - (int) (220 * scale);
            drawFighterOverheadHud(g2, p1, p1BaseX, Math.max(26, barCenterY));
            drawFighterOverheadHud(g2, p2, p2BaseX, Math.max(26, barCenterY));

            // 4. Technique animation
            if (animatingMove) {
                int handY = groundY - (int) (86 * scale);
                int sx = animCasterIsP1 ? (p1BaseX + p1Lunge + 45) : (p2BaseX + p2Lunge - 45);
                int ex = animCasterIsP1 ? p2BaseX : p1BaseX;
                BenderRenderer.drawTechniqueEffect(g2, animElement, animChoice, animIsMeditate,
                        sx, handY, ex, handY, moveProgress);
            }

            // 5. Floating combat text with crisp dark outline shadow
            for (FloatingText ft : floatingTexts) {
                float alpha = (float) Math.max(0.0, 1.0 - (ft.age / ft.lifetime));
                int a = Math.round(alpha * 255);
                g2.setFont(new Font("SansSerif", Font.BOLD, 25));
                int tw = g2.getFontMetrics().stringWidth(ft.text);
                g2.setColor(new Color(30, 41, 59, a));
                g2.drawString(ft.text, ft.x - tw / 2 + 2, (int) ft.y + 2);
                g2.setColor(new Color(ft.color.getRed(), ft.color.getGreen(), ft.color.getBlue(), a));
                g2.drawString(ft.text, ft.x - tw / 2, (int) ft.y);
            }
        }

        private void drawFighterOverheadHud(Graphics2D g2, Bender bender, int centerX, int topY) {
            int cardW = 228;
            int cardH = 74;
            int cx = centerX - cardW / 2;

            // Active turn star/arrow indicator
            boolean isActive = (battle.getAttacker() == bender) && !battle.isBattleOver();
            if (isActive) {
                g2.setColor(new Color(250, 204, 21));
                int[] ax = { centerX - 10, centerX + 10, centerX };
                int[] ay = { topY - 18, topY - 18, topY - 6 };
                g2.fillPolygon(ax, ay, 3);
                g2.setColor(BenderRenderer.OUTLINE_DARK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawPolygon(ax, ay, 3);
            }

            // Cream nameplate backing
            g2.setColor(new Color(255, 251, 235, 235));
            g2.fillRoundRect(cx, topY - 4, cardW, cardH, 14, 14);
            g2.setColor(isActive ? new Color(234, 179, 8) : BenderRenderer.OUTLINE_DARK);
            g2.setStroke(new BasicStroke(isActive ? 3f : 2.2f));
            g2.drawRoundRect(cx, topY - 4, cardW, cardH, 14, 14);

            // Name + Element header
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.setColor(BenderRenderer.OUTLINE_DARK);
            String header = bender.getName() + " (" + bender.getElement() + ")";
            int hw = g2.getFontMetrics().stringWidth(header);
            g2.drawString(header, centerX - hw / 2, topY + 14);

            // Guard / Stunned tag above card
            if (bender.getGuardPercent() > 0 || bender.isStunned()) {
                String tag = bender.isStunned() ? "STUNNED!" : ("GUARD " + bender.getGuardPercent() + "%");
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                g2.setColor(bender.isStunned() ? new Color(217, 119, 6) : new Color(2, 132, 199));
                int tw = g2.getFontMetrics().stringWidth(tag);
                g2.drawString(tag, centerX - tw / 2, topY - 22);
            }

            int barW = cardW - 20;
            int bx = cx + 10;

            // HP Bar
            double hpRatio = bender.getHealth() / (double) bender.getMaxHealth();
            Color hpLeft = hpRatio > 0.5 ? new Color(34, 197, 94)
                    : (hpRatio > 0.25 ? new Color(234, 179, 8) : new Color(220, 38, 38));
            Color hpRight = hpRatio > 0.5 ? new Color(74, 222, 128)
                    : (hpRatio > 0.25 ? new Color(250, 204, 21) : new Color(248, 113, 113));
            BenderRenderer.drawGradientBar(g2, bx, topY + 21, barW, 19, hpRatio, hpLeft, hpRight);

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(BenderRenderer.OUTLINE_DARK);
            String hpText = "HP: " + bender.getHealth() + " / " + bender.getMaxHealth();
            g2.drawString(hpText, bx + 8, topY + 34);

            // Chi Bar
            double chiRatio = bender.getChi() / (double) bender.getMaxChi();
            BenderRenderer.drawGradientBar(g2, bx, topY + 44, barW, 16, chiRatio,
                    new Color(14, 165, 233), new Color(56, 189, 248));

            g2.setColor(BenderRenderer.OUTLINE_DARK);
            String chiText = "Chi: " + bender.getChi() + " / " + bender.getMaxChi();
            g2.drawString(chiText, bx + 8, topY + 56);
        }
    }

    private static class FloatingText {
        final String text;
        final int x;
        double y;
        final Color color;
        double age = 0.0;
        final double lifetime = 1.05;

        FloatingText(String text, int x, double y, Color color) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
        }
    }

    private JButton createActionButton(String text, Color defaultColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                BenderRenderer.enableAntialiasing(g2);
                int w = getWidth();
                int h = getHeight();
                Object prop = getClientProperty("baseColor");
                Color c = (prop instanceof Color) ? (Color) prop : defaultColor;
                if (!isEnabled()) {
                    c = new Color(148, 163, 184);
                }
                g2.setColor(BenderRenderer.OUTLINE_DARK);
                g2.fillRoundRect(0, 3, w, h - 3, 12, 12);

                g2.setPaint(new GradientPaint(0, 0, c.brighter(), 0, h - 4, c.darker()));
                g2.fillRoundRect(0, 0, w, h - 4, 12, 12);
                g2.setColor(BenderRenderer.OUTLINE_DARK);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRoundRect(1, 1, w - 3, h - 6, 12, 12);
                super.paintComponent(g);
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
