import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Helper class that draws all 2D art using Java2D (Graphics2D shapes and gradients).
 * Styled in a bright, colorful classic platformer aesthetic with layered landscapes,
 * puffy clouds, rolling hills, grass-and-brick terrain, and crisp dark-outlined characters.
 */
public class BenderRenderer {

    public static final Color OUTLINE_DARK = new Color(30, 41, 59);
    public static final Color SKY_TOP = new Color(56, 189, 248);
    public static final Color SKY_BOTTOM = new Color(186, 230, 253);

    // ----- Original fighter defaults (no external show characters) -----

    public static String getDefaultName(Element element) {
        switch (element) {
            case AIR:   return "Zephyra";
            case WATER: return "Nerida";
            case EARTH: return "Targan";
            case FIRE:  return "Ignatius";
            default:    return "Bender";
        }
    }

    public static Bender createBender(Element element, String name) {
        String finalName = (name == null || name.trim().isEmpty())
                ? getDefaultName(element)
                : name.trim();
        switch (element) {
            case WATER: return new WaterBender(finalName);
            case EARTH: return new EarthBender(finalName);
            case FIRE:  return new FireBender(finalName);
            case AIR:
            default:    return new AirBender(finalName);
        }
    }

    // ----- Bright platformer color palettes per element -----

    public static Color getPrimaryColor(Element element) {
        switch (element) {
            case AIR:   return new Color(96, 195, 255);  // bright sky blue
            case WATER: return new Color(29, 120, 232);  // vivid ocean blue
            case EARTH: return new Color(141, 90, 56);   // warm brick brown
            case FIRE:  return new Color(239, 54, 42);   // vibrant Mario-red
            default:    return Color.GRAY;
        }
    }

    public static Color getSecondaryColor(Element element) {
        switch (element) {
            case AIR:   return new Color(248, 252, 255); // fluffy cloud white
            case WATER: return new Color(56, 211, 248);  // bright aqua wave
            case EARTH: return new Color(64, 178, 72);   // lush moss green
            case FIRE:  return new Color(255, 162, 24);  // bright flame orange
            default:    return Color.LIGHT_GRAY;
        }
    }

    public static Color getAccentColor(Element element) {
        switch (element) {
            case AIR:   return new Color(186, 230, 253); // pale breeze cyan
            case WATER: return new Color(224, 247, 250); // seafoam white
            case EARTH: return new Color(217, 176, 122); // sandstone gold
            case FIRE:  return new Color(255, 224, 71);  // coin gold
            default:    return Color.WHITE;
        }
    }

    public static void enableAntialiasing(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    // =========================================================================
    // BRIGHT SUPER-MARIO STYLE LANDSCAPE BACKGROUND
    // =========================================================================

    /**
     * Draws a cheerful daytime platformer landscape with blue sky, sun, drifting clouds,
     * distant mountains/waterfalls/hills, and grass-topped brick terrain.
     */
    public static void drawArenaBackground(Graphics2D g2, int width, int height,
                                           Element leftEl, Element rightEl, double time) {
        enableAntialiasing(g2);

        // 1. Bright daytime sky gradient
        g2.setPaint(new GradientPaint(0, 0, SKY_TOP, 0, height * 0.72f, SKY_BOTTOM));
        g2.fillRect(0, 0, width, height);

        // 2. Cheerful glowing sun in upper center-left
        int sunX = (int) (width * 0.16);
        int sunY = (int) (height * 0.14);
        g2.setPaint(new RadialGradientPaint(sunX, sunY, 72,
                new float[] { 0f, 0.45f, 1f },
                new Color[] { new Color(255, 248, 175), new Color(253, 224, 71, 210), new Color(253, 224, 71, 0) }));
        g2.fillOval(sunX - 72, sunY - 72, 144, 144);
        g2.setColor(new Color(250, 204, 21));
        g2.fillOval(sunX - 28, sunY - 28, 56, 56);

        // 3. Drifting puffy platformer clouds
        drawMarioCloud(g2, (int) ((width * 0.25 + time * 14) % (width + 180)) - 90, (int) (height * 0.16), 1.0);
        drawMarioCloud(g2, (int) ((width * 0.62 + time * 10) % (width + 180)) - 90, (int) (height * 0.11), 1.2);
        drawMarioCloud(g2, (int) ((width * 0.85 + time * 18) % (width + 180)) - 90, (int) (height * 0.23), 0.8);

        int groundY = (int) (height * 0.76);

        // 4. Distant landscape silhouettes themed by both combatants' elements
        drawDistantLandmark(g2, leftEl, (int) (width * 0.14), groundY, true, time);
        drawDistantLandmark(g2, rightEl, (int) (width * 0.86), groundY, false, time);

        // 5. Rolling green Mario-style background hills
        drawMarioHill(g2, (int) (width * 0.08), groundY, 210, 125, new Color(74, 222, 128), new Color(34, 197, 94));
        drawMarioHill(g2, (int) (width * 0.50), groundY, 280, 155, new Color(52, 211, 153), new Color(22, 163, 74));
        drawMarioHill(g2, (int) (width * 0.88), groundY, 230, 115, new Color(74, 222, 128), new Color(34, 197, 94));

        // 6. Floating brick/stone & question-style decorative blocks high in background
        drawDecorativeBlocks(g2, width / 2 - 54, (int) (height * 0.31), time);

        // 7. Distant sparkling lake strip at horizon
        g2.setColor(new Color(56, 189, 248, 170));
        g2.fillRect(0, groundY - 12, width, 14);
        g2.setColor(new Color(224, 242, 254, 180));
        for (int x = 15; x < width; x += 64) {
            int offset = (int) (Math.sin(time * 2 + x) * 4);
            g2.fillRoundRect(x + offset, groundY - 8, 28, 4, 4, 4);
        }

        // 8. Grass-topped classic platformer brick ground
        drawGrassBrickGround(g2, width, height, groundY);
    }

    /** Draws a classic rounded platformer landscape background for Menu & Victory screens. */
    public static void drawMenuLandscape(Graphics2D g2, int width, int height, double time) {
        enableAntialiasing(g2);
        g2.setPaint(new GradientPaint(0, 0, SKY_TOP, 0, height * 0.78f, SKY_BOTTOM));
        g2.fillRect(0, 0, width, height);

        // Sun
        int sunX = (int) (width * 0.12);
        int sunY = (int) (height * 0.13);
        g2.setColor(new Color(253, 224, 71));
        g2.fillOval(sunX - 30, sunY - 30, 60, 60);
        g2.setColor(new Color(254, 240, 138, 120));
        g2.fillOval(sunX - 42, sunY - 42, 84, 84);

        // Clouds
        drawMarioCloud(g2, (int) ((width * 0.22 + time * 12) % (width + 180)) - 90, (int) (height * 0.14), 1.0);
        drawMarioCloud(g2, (int) ((width * 0.58 + time * 9) % (width + 180)) - 90, (int) (height * 0.10), 1.15);
        drawMarioCloud(g2, (int) ((width * 0.85 + time * 15) % (width + 180)) - 90, (int) (height * 0.21), 0.85);

        int groundY = (int) (height * 0.84);
        drawMarioHill(g2, (int) (width * 0.15), groundY, 240, 120, new Color(74, 222, 128), new Color(34, 197, 94));
        drawMarioHill(g2, (int) (width * 0.52), groundY, 310, 145, new Color(52, 211, 153), new Color(22, 163, 74));
        drawMarioHill(g2, (int) (width * 0.86), groundY, 250, 110, new Color(74, 222, 128), new Color(34, 197, 94));

        drawGrassBrickGround(g2, width, height, groundY);
    }

    private static void drawMarioCloud(Graphics2D g2, int x, int y, double scale) {
        int w = (int) (96 * scale);
        int h = (int) (40 * scale);
        // Soft shadow underneath
        g2.setColor(new Color(186, 230, 253));
        g2.fillRoundRect(x + 4, y + 6, w, h, h, h);

        // White puffy body
        g2.setColor(Color.WHITE);
        g2.fillOval(x, y + (int) (10 * scale), (int) (42 * scale), (int) (32 * scale));
        g2.fillOval(x + (int) (22 * scale), y, (int) (50 * scale), (int) (42 * scale));
        g2.fillOval(x + (int) (52 * scale), y + (int) (10 * scale), (int) (42 * scale), (int) (32 * scale));
        g2.fillRoundRect(x + (int) (12 * scale), y + (int) (18 * scale), (int) (72 * scale), (int) (24 * scale), 18, 18);

        // Crisp sky-blue outline & cute eyes
        g2.setColor(new Color(125, 211, 252));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x + (int) (8 * scale), y + (int) (16 * scale), (int) (80 * scale), (int) (26 * scale), 20, 20);
        g2.setColor(new Color(51, 65, 85));
        g2.fillOval(x + (int) (38 * scale), y + (int) (17 * scale), (int) (4 * scale), (int) (8 * scale));
        g2.fillOval(x + (int) (50 * scale), y + (int) (17 * scale), (int) (4 * scale), (int) (8 * scale));
    }

    private static void drawMarioHill(Graphics2D g2, int cx, int groundY, int w, int h,
                                      Color topColor, Color botColor) {
        g2.setPaint(new GradientPaint(cx, groundY - h, topColor, cx, groundY, botColor));
        g2.fillArc(cx - w / 2, groundY - h, w, h * 2, 0, 180);

        // Classic rounded platformer highlight spots on the hill
        g2.setColor(new Color(134, 239, 172, 130));
        g2.fillOval(cx - w / 5, groundY - (int) (h * 0.62), 18, 28);
        g2.fillOval(cx + w / 8, groundY - (int) (h * 0.42), 14, 22);

        g2.setColor(new Color(21, 128, 61));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawArc(cx - w / 2, groundY - h, w, h * 2, 0, 180);
    }

    private static void drawDistantLandmark(Graphics2D g2, Element el, int cx, int groundY,
                                            boolean isLeft, double time) {
        switch (el) {
            case FIRE:
                // Distant volcano peak with warm lava glow
                Polygon volcano = new Polygon(
                        new int[] { cx - 95, cx - 22, cx + 22, cx + 95 },
                        new int[] { groundY, groundY - 145, groundY - 145, groundY },
                        4);
                g2.setPaint(new GradientPaint(cx, groundY - 145, new Color(120, 53, 15),
                        cx, groundY, new Color(69, 26, 3)));
                g2.fill(volcano);
                g2.setColor(new Color(249, 115, 22));
                g2.fillOval(cx - 20, groundY - 150, 40, 12);
                // Puffing smoke ring
                int puffY = groundY - 170 - (int) ((time * 18) % 28);
                g2.setColor(new Color(255, 255, 255, 140));
                g2.fillOval(cx - 12, puffY, 24, 14);
                break;

            case WATER:
                // Sparkling mountain waterfall
                Polygon peak = new Polygon(
                        new int[] { cx - 90, cx, cx + 90 },
                        new int[] { groundY, groundY - 140, groundY },
                        3);
                g2.setColor(new Color(71, 85, 105));
                g2.fill(peak);
                g2.setPaint(new GradientPaint(cx, groundY - 120, new Color(186, 230, 253),
                        cx, groundY, new Color(14, 165, 233)));
                g2.fillRect(cx - 14, groundY - 105, 28, 105);
                g2.setColor(Color.WHITE);
                g2.fillOval(cx - 22, groundY - 12, 44, 14);
                break;

            case EARTH:
                // Stacked blocky stone mesa & emerald pines
                g2.setColor(new Color(146, 64, 14));
                g2.fillRoundRect(cx - 65, groundY - 120, 130, 120, 16, 16);
                g2.setColor(new Color(34, 197, 94));
                g2.fillRoundRect(cx - 72, groundY - 130, 144, 22, 12, 12);
                g2.setColor(OUTLINE_DARK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(cx - 65, groundY - 120, 130, 120, 16, 16);
                break;

            case AIR:
                // Floating sky temple island with breezy swirls
                int hover = (int) (Math.sin(time * 1.8) * 6);
                int iy = groundY - 150 + hover;
                Polygon islandBottom = new Polygon(
                        new int[] { cx - 58, cx + 58, cx },
                        new int[] { iy, iy, iy + 52 },
                        3);
                g2.setColor(new Color(180, 130, 85));
                g2.fill(islandBottom);
                g2.setColor(new Color(74, 222, 128));
                g2.fillRoundRect(cx - 64, iy - 12, 128, 18, 12, 12);
                // Pagoda silhouette
                g2.setColor(new Color(224, 242, 254));
                g2.fillRect(cx - 18, iy - 42, 36, 30);
                g2.setColor(new Color(56, 189, 248));
                g2.fillPolygon(new int[] { cx - 28, cx, cx + 28 }, new int[] { iy - 42, iy - 64, iy - 42 }, 3);
                break;
        }
    }

    private static void drawDecorativeBlocks(Graphics2D g2, int x, int y, double time) {
        int size = 34;
        for (int i = 0; i < 3; i++) {
            int bx = x + i * (size + 4);
            int by = y + (i == 1 ? (int) (Math.sin(time * 3) * 3) : 0);
            if (i == 1) {
                // Golden mystery-style star block
                g2.setPaint(new GradientPaint(bx, by, new Color(253, 224, 71),
                        bx, by + size, new Color(234, 179, 8)));
                g2.fillRoundRect(bx, by, size, size, 8, 8);
                g2.setColor(OUTLINE_DARK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(bx, by, size, size, 8, 8);
                g2.setFont(new Font("SansSerif", Font.BOLD, 18));
                g2.setColor(new Color(146, 64, 14));
                g2.drawString("★", bx + 9, by + 24);
            } else {
                // Brick block
                g2.setColor(new Color(194, 91, 44));
                g2.fillRoundRect(bx, by, size, size, 6, 6);
                g2.setColor(OUTLINE_DARK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(bx, by, size, size, 6, 6);
                g2.drawLine(bx, by + size / 2, bx + size, by + size / 2);
                g2.drawLine(bx + size / 2, by, bx + size / 2, by + size / 2);
            }
        }
    }

    public static void drawGrassBrickGround(Graphics2D g2, int width, int height, int groundY) {
        // Brick earth base
        int brickH = 28;
        int brickW = 48;
        g2.setColor(new Color(168, 84, 38));
        g2.fillRect(0, groundY, width, height - groundY);

        g2.setColor(new Color(113, 52, 22));
        g2.setStroke(new BasicStroke(2f));
        for (int row = 0; groundY + row * brickH < height; row++) {
            int y = groundY + row * brickH;
            g2.drawLine(0, y, width, y);
            int offset = (row % 2) * (brickW / 2);
            for (int x = -offset; x < width; x += brickW) {
                g2.drawLine(x, y, x, Math.min(height, y + brickH));
            }
        }

        // Lush Mario-style grass top border
        int grassH = 22;
        g2.setPaint(new GradientPaint(0, groundY - 4, new Color(74, 222, 128),
                0, groundY + grassH, new Color(22, 163, 74)));
        g2.fillRect(0, groundY - 4, width, grassH);

        // Scalloped grass overhang
        for (int x = 0; x < width; x += 28) {
            g2.fillOval(x, groundY + grassH - 12, 30, 14);
        }

        // Crisp top highlight & dark border
        g2.setColor(new Color(187, 247, 208));
        g2.fillRect(0, groundY - 4, width, 4);
        g2.setColor(OUTLINE_DARK);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawLine(0, groundY - 4, width, groundY - 4);
    }

    // =========================================================================
    // ELEMENT EMBLEMS
    // =========================================================================

    public static void drawElementEmblem(Graphics2D g2, Element element, int cx, int cy, int radius, double time) {
        enableAntialiasing(g2);
        Color primary = getPrimaryColor(element);
        Color secondary = getSecondaryColor(element);
        Color accent = getAccentColor(element);

        // Crisp badge coin backdrop
        g2.setPaint(new GradientPaint(cx, cy - radius, secondary, cx, cy + radius, primary));
        g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
        g2.setColor(OUTLINE_DARK);
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);

        int innerR = (int) (radius * 0.72);
        g2.setColor(new Color(255, 255, 255, 225));
        g2.fillOval(cx - innerR, cy - innerR, innerR * 2, innerR * 2);

        g2.setStroke(new BasicStroke(Math.max(2.5f, radius * 0.09f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (element) {
            case AIR:
                g2.setColor(primary);
                double spin = time * 1.4;
                for (int i = 0; i < 3; i++) {
                    double angle = Math.toDegrees(spin) + i * 120;
                    int r = (int) (innerR * 0.65);
                    g2.draw(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2, angle, 90, Arc2D.OPEN));
                }
                break;

            case WATER:
                g2.setColor(primary);
                for (int i = -1; i <= 1; i++) {
                    int wy = cy + i * (innerR / 3);
                    Path2D wave = new Path2D.Double();
                    wave.moveTo(cx - innerR * 0.6, wy);
                    wave.curveTo(cx - innerR * 0.2, wy - innerR * 0.3,
                                 cx + innerR * 0.2, wy + innerR * 0.3,
                                 cx + innerR * 0.6, wy);
                    g2.draw(wave);
                }
                break;

            case EARTH:
                int s = (int) (innerR * 0.56);
                Polygon rock = new Polygon(
                        new int[] { cx, cx + s, cx + (int) (s * 0.7), cx - (int) (s * 0.7), cx - s },
                        new int[] { cy - s, cy - (int) (s * 0.15), cy + s, cy + s, cy - (int) (s * 0.15) },
                        5);
                g2.setPaint(new GradientPaint(cx, cy - s, secondary, cx, cy + s, primary));
                g2.fill(rock);
                g2.setColor(OUTLINE_DARK);
                g2.draw(rock);
                break;

            case FIRE:
                Path2D flame = new Path2D.Double();
                flame.moveTo(cx, cy - innerR * 0.7);
                flame.curveTo(cx + innerR * 0.55, cy - innerR * 0.1,
                              cx + innerR * 0.65, cy + innerR * 0.65,
                              cx, cy + innerR * 0.7);
                flame.curveTo(cx - innerR * 0.65, cy + innerR * 0.65,
                              cx - innerR * 0.55, cy - innerR * 0.1,
                              cx, cy - innerR * 0.7);
                g2.setPaint(new GradientPaint(cx, cy - innerR * 0.7f, accent, cx, cy + innerR * 0.7f, primary));
                g2.fill(flame);
                g2.setColor(OUTLINE_DARK);
                g2.draw(flame);
                break;
        }
    }

    // =========================================================================
    // CHUNKY PLATFORMER 2D FIGHTER CHARACTERS (Dark Outlined & Expressive)
    // =========================================================================

    public static void drawBender(Graphics2D g2, Element element, int centerX, int groundY,
                                  double scale, boolean facingRight, double time,
                                  boolean stunned, int guardPercent, boolean hitFlash) {
        enableAntialiasing(g2);

        Color primary = getPrimaryColor(element);
        Color secondary = getSecondaryColor(element);
        Color accent = getAccentColor(element);

        // Ground shadow
        int shadowW = (int) (78 * scale);
        int shadowH = (int) (16 * scale);
        g2.setColor(new Color(0, 0, 0, 75));
        g2.fillOval(centerX - shadowW / 2, groundY - shadowH / 2, shadowW, shadowH);

        AffineTransform oldTx = g2.getTransform();

        // Bouncy platformer idle bob
        double bobY = -Math.abs(Math.sin(time * 3.8)) * 5.0 * scale;
        g2.translate(centerX, groundY + bobY);
        g2.scale(facingRight ? scale : -scale, scale);
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // ---- Floating back elemental aura / scarf ----
        drawBackAura(g2, element, time, primary, secondary, accent);

        // ---- Sturdy legs & chunky Mario-style boots ----
        g2.setColor(new Color(30, 58, 138));
        g2.fillRoundRect(-20, -44, 15, 32, 7, 7);
        g2.fillRoundRect(5, -44, 15, 32, 7, 7);
        g2.setColor(OUTLINE_DARK);
        g2.drawRoundRect(-20, -44, 15, 32, 7, 7);
        g2.drawRoundRect(5, -44, 15, 32, 7, 7);

        // Chunky rounded boots
        Color bootColor = (element == Element.AIR) ? new Color(241, 245, 249) : new Color(146, 64, 14);
        g2.setColor(bootColor);
        g2.fillRoundRect(-24, -18, 22, 18, 9, 9);
        g2.fillRoundRect(3, -18, 25, 18, 9, 9);
        g2.setColor(OUTLINE_DARK);
        g2.drawRoundRect(-24, -18, 22, 18, 9, 9);
        g2.drawRoundRect(3, -18, 25, 18, 9, 9);

        // ---- Chunky Torso / Tunic ----
        g2.setPaint(new GradientPaint(-24, -96, primary.brighter(), 24, -38, primary));
        g2.fillRoundRect(-25, -96, 50, 58, 16, 16);
        g2.setColor(OUTLINE_DARK);
        g2.drawRoundRect(-25, -96, 50, 58, 16, 16);

        // Vibrant belt / tunic emblem
        g2.setColor(secondary);
        g2.fillRoundRect(-25, -56, 50, 12, 6, 6);
        g2.setColor(OUTLINE_DARK);
        g2.drawRoundRect(-25, -56, 50, 12, 6, 6);
        g2.setColor(new Color(250, 204, 21));
        g2.fillOval(-7, -57, 14, 14);
        g2.setColor(OUTLINE_DARK);
        g2.drawOval(-7, -57, 14, 14);

        // ---- Back arm ----
        g2.setColor(primary.darker());
        g2.fillRoundRect(-35, -90, 14, 30, 8, 8);
        g2.setColor(OUTLINE_DARK);
        g2.drawRoundRect(-35, -90, 14, 30, 8, 8);

        // ---- Big Expressive Head (classic platformer proportions) ----
        g2.setColor(new Color(253, 218, 186));
        g2.fillOval(-23, -144, 46, 46);
        g2.setColor(OUTLINE_DARK);
        g2.drawOval(-23, -144, 46, 46);

        // Bright expressive eyes
        g2.setColor(Color.WHITE);
        g2.fillOval(0, -129, 10, 12);
        g2.fillOval(12, -129, 9, 12);
        g2.setColor(OUTLINE_DARK);
        g2.fillOval(4, -127, 6, 9);
        g2.fillOval(14, -127, 5, 9);
        g2.setColor(Color.WHITE);
        g2.fillOval(6, -125, 2, 3);
        g2.fillOval(16, -125, 2, 3);

        // Headgear / hair per element
        drawPlatformerHeadgear(g2, element, time, primary, secondary, accent);

        // ---- Front arm + crisp white Mario-style glove + chi spark ----
        g2.setColor(primary);
        g2.fillRoundRect(16, -90, 24, 14, 7, 7);
        g2.setColor(OUTLINE_DARK);
        g2.drawRoundRect(16, -90, 24, 14, 7, 7);

        // White battle glove
        g2.setColor(Color.WHITE);
        g2.fillOval(36, -93, 18, 18);
        g2.setColor(OUTLINE_DARK);
        g2.drawOval(36, -93, 18, 18);

        drawHandOrb(g2, element, 50, -84, time, secondary, accent);

        // ---- Guard Shield Bubble ----
        if (guardPercent > 0) {
            drawGuardAura(g2, element, secondary);
        }

        // ---- Hit Flash ----
        if (hitFlash) {
            g2.setColor(new Color(255, 255, 255, 170));
            g2.fillRoundRect(-36, -150, 86, 155, 24, 24);
        }

        g2.setTransform(oldTx);

        if (stunned) {
            drawStunStars(g2, centerX, (int) (groundY - 165 * scale + bobY), scale, time);
        }
    }

    private static void drawBackAura(Graphics2D g2, Element element, double time,
                                     Color primary, Color secondary, Color accent) {
        switch (element) {
            case AIR:
                // Billowing sky-nomad scarf
                g2.setColor(secondary);
                Path2D scarf = new Path2D.Double();
                scarf.moveTo(-18, -94);
                scarf.quadTo(-48, -90 + Math.sin(time * 5) * 8, -56, -66);
                scarf.lineTo(-40, -64);
                scarf.quadTo(-30, -80, -14, -84);
                scarf.closePath();
                g2.fill(scarf);
                g2.setColor(OUTLINE_DARK);
                g2.draw(scarf);
                break;
            case WATER:
                // Orbiting glossy water droplets
                for (int i = 0; i < 3; i++) {
                    double a = time * 2.5 + i * 2.1;
                    int dx = (int) (Math.cos(a) * 42);
                    int dy = -78 + (int) (Math.sin(a) * 24);
                    g2.setColor(secondary);
                    g2.fillOval(dx - 6, dy - 6, 12, 12);
                    g2.setColor(OUTLINE_DARK);
                    g2.drawOval(dx - 6, dy - 6, 12, 12);
                }
                break;
            case EARTH:
                // Hovering green/brown rock chunks
                for (int i = 0; i < 2; i++) {
                    int rx = -46 + i * 76;
                    int ry = -96 + (int) (Math.sin(time * 3 + i) * 6);
                    g2.setColor(i == 0 ? secondary : accent);
                    g2.fillRoundRect(rx, ry, 14, 14, 4, 4);
                    g2.setColor(OUTLINE_DARK);
                    g2.drawRoundRect(rx, ry, 14, 14, 4, 4);
                }
                break;
            case FIRE:
                // Cheerful floating fireball sparks
                for (int i = -1; i <= 1; i += 2) {
                    int fx = i * 36;
                    int fy = -82 + (int) (Math.sin(time * 6 + i) * 7);
                    g2.setColor(secondary);
                    g2.fillOval(fx - 7, fy - 7, 14, 14);
                    g2.setColor(accent);
                    g2.fillOval(fx - 3, fy - 3, 6, 6);
                }
                break;
        }
    }

    private static void drawHandOrb(Graphics2D g2, Element element, int cx, int cy, double time,
                                    Color secondary, Color accent) {
        int r = 9 + (int) (Math.sin(time * 7) * 2);
        g2.setPaint(new RadialGradientPaint(cx, cy, r,
                new float[] { 0f, 0.7f, 1f },
                new Color[] { Color.WHITE, secondary, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0) }));
        g2.fillOval(cx - r, cy - r, r * 2, r * 2);
    }

    private static void drawPlatformerHeadgear(Graphics2D g2, Element element, double time,
                                               Color primary, Color secondary, Color accent) {
        switch (element) {
            case AIR:
                // Bright sky-blue beret/cap with white wind-wing badge
                g2.setColor(primary);
                g2.fillArc(-25, -155, 50, 32, 0, 180);
                g2.fillRoundRect(-23, -140, 50, 9, 5, 5);
                g2.setColor(OUTLINE_DARK);
                g2.drawArc(-25, -155, 50, 32, 0, 180);
                g2.drawRoundRect(-23, -140, 50, 9, 5, 5);
                g2.setColor(secondary);
                g2.fillOval(-2, -152, 12, 12);
                break;
            case WATER:
                // Deep-blue hair + bright aqua wave visor cap
                g2.setColor(new Color(30, 58, 138));
                g2.fillArc(-24, -150, 48, 28, 0, 180);
                g2.setColor(secondary);
                g2.fillRoundRect(-22, -140, 48, 9, 5, 5);
                g2.setColor(OUTLINE_DARK);
                g2.drawArc(-24, -150, 48, 28, 0, 180);
                g2.drawRoundRect(-22, -140, 48, 9, 5, 5);
                break;
            case EARTH:
                // Chunky moss-green explorer cap with golden stone gem
                g2.setColor(secondary);
                g2.fillArc(-25, -154, 50, 32, 0, 180);
                g2.fillRoundRect(-23, -140, 52, 10, 5, 5);
                g2.setColor(OUTLINE_DARK);
                g2.drawArc(-25, -154, 50, 32, 0, 180);
                g2.drawRoundRect(-23, -140, 52, 10, 5, 5);
                g2.setColor(accent);
                g2.fillRect(-3, -151, 10, 10);
                g2.setColor(OUTLINE_DARK);
                g2.drawRect(-3, -151, 10, 10);
                break;
            case FIRE:
                // Crimson flame-crested cap with golden star emblem
                g2.setColor(primary);
                g2.fillArc(-25, -155, 50, 34, 0, 180);
                g2.fillRoundRect(-22, -140, 52, 10, 5, 5);
                g2.setColor(OUTLINE_DARK);
                g2.drawArc(-25, -155, 50, 34, 0, 180);
                g2.drawRoundRect(-22, -140, 52, 10, 5, 5);
                g2.setColor(accent);
                g2.fillOval(-4, -152, 13, 13);
                g2.setColor(OUTLINE_DARK);
                g2.drawOval(-4, -152, 13, 13);
                break;
        }
    }

    private static void drawGuardAura(Graphics2D g2, Element element, Color secondary) {
        Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.36f));
        g2.setColor(secondary);
        g2.fillOval(-44, -156, 88, 160);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
        g2.setStroke(new BasicStroke(3f));
        g2.setColor(element == Element.EARTH ? new Color(180, 130, 85) : secondary);
        g2.drawOval(-44, -156, 88, 160);
        g2.setComposite(old);
    }

    private static void drawStunStars(Graphics2D g2, int cx, int cy, double scale, double time) {
        for (int i = 0; i < 3; i++) {
            double angle = time * 5.0 + i * (Math.PI * 2 / 3);
            int sx = cx + (int) (Math.cos(angle) * 28 * scale);
            int sy = cy + (int) (Math.sin(angle) * 8 * scale);
            g2.setColor(new Color(250, 204, 21));
            g2.fillOval(sx - 6, sy - 6, 12, 12);
            g2.setColor(OUTLINE_DARK);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawOval(sx - 6, sy - 6, 12, 12);
        }
    }

    // =========================================================================
    // TECHNIQUE ANIMATIONS (javax.swing.Timer progress 0.0 -> 1.0)
    // =========================================================================

    public static void drawTechniqueEffect(Graphics2D g2, Element element, int choice, boolean isMeditate,
                                           int startX, int startY, int endX, int endY, double progress) {
        enableAntialiasing(g2);

        if (isMeditate) {
            drawMeditateEffect(g2, element, startX, startY, progress);
            return;
        }

        switch (element) {
            case AIR:
                drawAirTechnique(g2, choice, startX, startY, endX, endY, progress);
                break;
            case WATER:
                drawWaterTechnique(g2, choice, startX, startY, endX, endY, progress);
                break;
            case EARTH:
                drawEarthTechnique(g2, choice, startX, startY, endX, endY, progress);
                break;
            case FIRE:
                drawFireTechnique(g2, choice, startX, startY, endX, endY, progress);
                break;
        }
    }

    private static void drawMeditateEffect(Graphics2D g2, Element el, int cx, int cy, double p) {
        Color c = getSecondaryColor(el);
        Composite old = g2.getComposite();
        float alpha = (float) Math.max(0.1, Math.sin(p * Math.PI));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        int ringR = (int) (30 + p * 44);
        g2.setColor(new Color(250, 204, 21));
        g2.setStroke(new BasicStroke(4f));
        g2.drawOval(cx - ringR, cy - ringR / 2 + 20, ringR * 2, ringR);

        for (int i = 0; i < 6; i++) {
            double ang = i * (Math.PI / 3) + p * 4;
            int px = cx + (int) (Math.cos(ang) * 34);
            int py = cy + 35 - (int) (p * 110) - (i % 2) * 16;
            g2.setColor(c);
            g2.fillOval(px - 6, py - 6, 12, 12);
            g2.setColor(OUTLINE_DARK);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(px - 6, py - 6, 12, 12);
        }
        g2.setComposite(old);
    }

    private static void drawAirTechnique(Graphics2D g2, int choice,
                                         int sx, int sy, int ex, int ey, double p) {
        Color lightBlue = getPrimaryColor(Element.AIR);
        Color white = getSecondaryColor(Element.AIR);

        if (choice == 1) {
            int x = (int) lerp(sx, ex, p);
            int y = (int) lerp(sy, ey, p);
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(lightBlue);
            g2.draw(new Arc2D.Double(x - 28, y - 28, 56, 56, p * 540, 210, Arc2D.OPEN));
            g2.setColor(white);
            g2.draw(new Arc2D.Double(x - 18, y - 18, 36, 36, p * 540 + 40, 180, Arc2D.OPEN));
        } else if (choice == 2) {
            int r = (int) (25 + p * 68);
            g2.setStroke(new BasicStroke(5f));
            g2.setColor(white);
            g2.drawOval(sx - r, sy - r, r * 2, r * 2);
            g2.setColor(lightBlue);
            g2.draw(new Arc2D.Double(sx - r - 8, sy - r - 8, (r + 8) * 2, (r + 8) * 2, p * 360, 220, Arc2D.OPEN));
        } else {
            int x = (int) lerp(sx, ex, Math.min(1.0, p * 1.15));
            int y = ey + 45;
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int ring = 0; ring < 5; ring++) {
                int w = 22 + ring * 16;
                int ry = y - ring * 22;
                int wobble = (int) (Math.sin(p * 24 + ring) * 10);
                g2.setColor(ring % 2 == 0 ? white : lightBlue);
                g2.drawOval(x - w / 2 + wobble, ry - 8, w, 16);
            }
        }
    }

    private static void drawWaterTechnique(Graphics2D g2, int choice,
                                           int sx, int sy, int ex, int ey, double p) {
        Color deepBlue = getPrimaryColor(Element.WATER);
        Color aqua = getSecondaryColor(Element.WATER);
        Color foam = getAccentColor(Element.WATER);

        if (choice == 1) {
            Path2D whip = new Path2D.Double();
            whip.moveTo(sx, sy);
            int curX = (int) lerp(sx, ex, Math.min(1.0, p * 1.2));
            for (int i = 1; i <= 12; i++) {
                double t = i / 12.0;
                double px = lerp(sx, curX, t);
                double py = lerp(sy, ey, t) + Math.sin(t * 10 - p * 18) * 18 * (1 - t * 0.3);
                whip.lineTo(px, py);
            }
            g2.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(deepBlue);
            g2.draw(whip);
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(aqua);
            g2.draw(whip);
        } else if (choice == 2) {
            int x = (int) lerp(sx, ex, Math.min(1.0, p * 1.3));
            g2.setPaint(new GradientPaint(x - 30, ey, aqua, x + 30, ey + 50, deepBlue));
            g2.fillOval(x - 24, ey - 14, 48, 28);
            if (p > 0.45) {
                double iceP = (p - 0.45) / 0.55;
                int h = (int) (65 * iceP);
                for (int i = -1; i <= 1; i++) {
                    int bx = ex + i * 22;
                    Polygon spike = new Polygon(
                            new int[] { bx - 10, bx, bx + 10 },
                            new int[] { ey + 52, ey + 52 - h, ey + 52 },
                            3);
                    g2.setColor(foam);
                    g2.fill(spike);
                    g2.setColor(OUTLINE_DARK);
                    g2.setStroke(new BasicStroke(2f));
                    g2.draw(spike);
                }
            }
        } else {
            for (int i = 0; i < 3; i++) {
                int r = 28 + i * 16 + (int) (p * 18);
                g2.setColor(i == 0 ? foam : aqua);
                g2.setStroke(new BasicStroke(4.5f));
                g2.draw(new Arc2D.Double(sx - r, sy - r / 2 + 10, r * 2, r, 0, 180, Arc2D.OPEN));
            }
        }
    }

    private static void drawEarthTechnique(Graphics2D g2, int choice,
                                           int sx, int sy, int ex, int ey, double p) {
        Color brown = getPrimaryColor(Element.EARTH);
        Color moss = getSecondaryColor(Element.EARTH);
        Color tan = getAccentColor(Element.EARTH);

        if (choice == 1) {
            int x = (int) lerp(sx, ex, p);
            int y = (int) lerp(sy, ey, p) - (int) (Math.sin(p * Math.PI) * 32);
            Polygon rock = new Polygon(
                    new int[] { x - 22, x - 8, x + 22, x + 16, x - 14 },
                    new int[] { y - 14, y - 24, y - 10, y + 18, y + 16 },
                    5);
            g2.setPaint(new GradientPaint(x - 20, y - 20, tan, x + 20, y + 20, brown));
            g2.fill(rock);
            g2.setColor(OUTLINE_DARK);
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(rock);
        } else if (choice == 2) {
            for (int i = 0; i < 4; i++) {
                double a = p * Math.PI * 2 + i * (Math.PI / 2);
                int rx = sx + (int) (Math.cos(a) * 44);
                int ry = sy + (int) (Math.sin(a) * 32);
                g2.setColor(i % 2 == 0 ? brown : moss);
                g2.fillRoundRect(rx - 12, ry - 14, 24, 28, 6, 6);
                g2.setColor(OUTLINE_DARK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(rx - 12, ry - 14, 24, 28, 6, 6);
            }
        } else {
            int waveX = (int) lerp(sx, ex, Math.min(1.0, p * 1.4));
            g2.setColor(tan);
            g2.setStroke(new BasicStroke(5f));
            g2.drawLine(sx, sy + 52, waveX, ey + 52);

            if (p > 0.35) {
                double rise = Math.sin(((p - 0.35) / 0.65) * Math.PI);
                for (int i = -1; i <= 1; i++) {
                    int px = ex + i * 26;
                    int ph = (int) ((75 - Math.abs(i) * 18) * rise);
                    Polygon pillar = new Polygon(
                            new int[] { px - 14, px - 4, px + 8, px + 14 },
                            new int[] { ey + 56, ey + 56 - ph, ey + 56 - ph + 6, ey + 56 },
                            4);
                    g2.setPaint(new GradientPaint(px, ey + 56 - ph, moss, px, ey + 56, brown));
                    g2.fill(pillar);
                    g2.setColor(OUTLINE_DARK);
                    g2.setStroke(new BasicStroke(2f));
                    g2.draw(pillar);
                }
            }
        }
    }

    private static void drawFireTechnique(Graphics2D g2, int choice,
                                          int sx, int sy, int ex, int ey, double p) {
        Color red = getPrimaryColor(Element.FIRE);
        Color orange = getSecondaryColor(Element.FIRE);
        Color gold = getAccentColor(Element.FIRE);

        if (choice == 1) {
            // Classic platformer bouncing fireball!
            int x = (int) lerp(sx, ex, p);
            double bounce = Math.abs(Math.sin(p * Math.PI * 3.0)) * 42.0;
            int y = (int) lerp(sy + 12, ey + 18, p) - (int) bounce;
            g2.setPaint(new RadialGradientPaint(x, y, 20,
                    new float[] { 0f, 0.55f, 1f },
                    new Color[] { gold, orange, red }));
            g2.fillOval(x - 18, y - 18, 36, 36);
            g2.setColor(OUTLINE_DARK);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(x - 18, y - 18, 36, 36);
        } else if (choice == 2) {
            int x = (int) lerp(sx, ex, p);
            int y = (int) lerp(sy, ey, p);
            int dir = ex >= sx ? 1 : -1;
            g2.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(red);
            g2.draw(new QuadCurve2D.Double(x - dir * 10, y - 48, x + dir * 28, y, x - dir * 10, y + 48));
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(gold);
            g2.draw(new QuadCurve2D.Double(x - dir * 6, y - 40, x + dir * 24, y, x - dir * 6, y + 40));
        } else {
            int x = (int) lerp(sx, ex, Math.min(1.0, p * 1.4));
            double flare = Math.sin(p * Math.PI);
            int radius = (int) (26 + flare * 56);
            g2.setPaint(new RadialGradientPaint(x, ey, Math.max(10, radius),
                    new float[] { 0f, 0.5f, 1f },
                    new Color[] { gold, orange, new Color(red.getRed(), red.getGreen(), red.getBlue(), 40) }));
            g2.fillOval(x - radius, ey - radius, radius * 2, radius * 2);

            for (int i = -2; i <= 2; i++) {
                int fx = x + i * 16;
                int fh = (int) ((72 - Math.abs(i) * 14) * flare);
                Polygon tongue = new Polygon(
                        new int[] { fx - 10, fx, fx + 10 },
                        new int[] { ey + 35, ey + 35 - fh, ey + 35 },
                        3);
                g2.setColor(i % 2 == 0 ? orange : red);
                g2.fill(tongue);
            }
        }
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    /** Draws a crisp, dark-outlined status bar with a bright gradient fill. */
    public static void drawGradientBar(Graphics2D g2, int x, int y, int w, int h,
                                       double ratio, Color leftColor, Color rightColor) {
        enableAntialiasing(g2);
        double clamped = Math.max(0.0, Math.min(1.0, ratio));

        g2.setColor(new Color(226, 232, 240));
        g2.fill(new RoundRectangle2D.Double(x, y, w, h, 10, 10));

        int fillW = (int) Math.round(w * clamped);
        if (fillW > 0) {
            Shape oldClip = g2.getClip();
            g2.clip(new RoundRectangle2D.Double(x, y, fillW, h, 10, 10));
            g2.setPaint(new GradientPaint(x, y, leftColor, x + w, y, rightColor));
            g2.fill(new RoundRectangle2D.Double(x, y, w, h, 10, 10));
            g2.setClip(oldClip);
        }

        g2.setColor(OUTLINE_DARK);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Double(x, y, w, h, 10, 10));
    }
}
