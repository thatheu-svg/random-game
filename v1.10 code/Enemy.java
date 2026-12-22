import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

public class Enemy {

    private static final long FLASH_MS = 120;
    private static final double ICON_FRACTION = 0.6;   // icon size as a fraction of the circle's inner diameter

    // Each icon file is loaded once and shared by every enemy that uses it
    private static final Map<String, BufferedImage> imageCache = new HashMap<>();

    private double x;
    private double y;
    private double speed;
    private int hp;
    private final int maxHp;
    private final int size;
    final int damage;
    private final Color color;
    private final Color outlineColor;
    private BufferedImage icon;          // null means no icon
    private long lastHitTime = 0;
    private double auraSpeedMultiplier = 1.0;   // 1.0 is normal; the aura lowers it
    private double puddleSpeedMultiplier = 1.0;
    private int auraHits = 0;                // how many times the aura has hit this enemy in a row
    int bulletHitCooldown = 0;

    public Enemy(double x, double y, double speed, int startingHp, int size, int damage, Color color, Color outlineColor) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.hp = startingHp;
        this.maxHp = startingHp;
        this.size = size;
        this.damage = damage;
        this.color = color;
        this.outlineColor = outlineColor;
    }

    // Subclasses call this from their constructor to pick an icon
    protected final void setImages(String path) {
        this.icon = loadImages(path);
    }

    public static BufferedImage loadImages(String path) {
        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }
        BufferedImage image = null;
        try (InputStream in = Enemy.class.getResourceAsStream("/" + path)) {
            if (in != null) {
                image = ImageIO.read(in);
            } else if (new File(path).exists()) {
                image = ImageIO.read(new File(path));
            }
        } catch (IOException e) {
            // falls through to the message below
        }
        if (image == null) {
            System.err.println("Could not load icon: " + path);
        }
        imageCache.put(path, image);
        return image;
    }

    public void kill() {
        hp = 0;
    }

    public int getDamage() {
        return damage;
    }

    public int getPosX() {
        return (int) x;
    }

    public int getPosY() {
        return (int) y;
    }

    public double getSpeed() {
        return speed;
    }

    public int getHp() {
        return hp;
    }

    public int getSize() {
        return size;
    }

    public void setAuraSpeedMultiplier(double speedMultiplier) {
        this.auraSpeedMultiplier = speedMultiplier;
    }

    public int getAuraHits() {
        return auraHits;
    }

    public void addAuraHit() {
        auraHits++;
    }

    public void resetAuraHits() {
        auraHits = 0;
    }

    public double getPuddleSpeedMultiplier() {
        return puddleSpeedMultiplier;
    }
    
    public double getAuraSpeedMultiplier() {
        return auraSpeedMultiplier;
    }

    public void outOfPuddle() {
        puddleSpeedMultiplier = 1.0;
    }

    public void setPuddleSpeedMultiplier(double speedMultiplier) {
        this.puddleSpeedMultiplier = speedMultiplier;
    }

    public void moveToward(double targetX, double targetY) {
        double dx = targetX - (x + size / 2.0);
        double dy = targetY - (y + size / 2.0);
        double distance = Math.hypot(dx, dy);
        double speedMultiplier = auraSpeedMultiplier * puddleSpeedMultiplier;

        if (distance < 1) return;

        x += dx / distance * speed * speedMultiplier;
        y += dy / distance * speed * speedMultiplier;
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public boolean isInPuddle(double puddleX, double puddleY, double puddleradius) {
        // adds to x and y to get to the center of enemy
        double dx = (x + size / 2.0) - puddleX;
        double dy = (y + size / 2.0) - puddleY;
        return Math.hypot(dx, dy) <= puddleradius;
    }

    public boolean hitByBullet(double bulletX, double bulletY, double bulletradius) {
        double dx = (x + size / 2.0) - bulletX;
        double dy = (y + size / 2.0) - bulletY;
        return Math.hypot(dx, dy) <= bulletradius;
    }

    public boolean isTouchingPlayer(double playerX, double playerY, double playerSize) {
        // adds to x and y to get to the center of enemy
        double dx = (x + size / 2.0) - (playerX + playerSize / 2.0);
        double dy = (y + size / 2.0) - (playerY + playerSize / 2.0);
        return Math.hypot(dx, dy) <= size / 2.0 + playerSize / 2.0;
    }

    public boolean isInRangeOfPlayer(double playerX, double playerY, double playerSize) { // will be used by ranged enemies to shoot projectiles
        double dx = (x + size / 2.0) - (playerX + playerSize / 2.0);
        double dy = (y + size / 2.0) - (playerY + playerSize / 2.0);
        return Math.hypot(dx, dy) <= size / 2.0 + playerSize / 2.0 + 500;
    } 



    public void takeDamage(int damage) {
        hp = hp - damage;
        lastHitTime = System.currentTimeMillis();
    }

    // True if any part of this enemy overlaps the aura circle.
    // playerX/playerY are the player's top-left, like in isTouchingPlayer.
    public boolean isInAura(double playerX, double playerY, double playerSize, double auraRadius) {
        double dx = (x + size / 2.0) - (playerX + playerSize / 2.0);
        double dy = (y + size / 2.0) - (playerY + playerSize / 2.0);
        return Math.hypot(dx, dy) <= auraRadius + size / 2.0;
    }

    public void draw(Graphics graphics) {
        if (System.currentTimeMillis() - lastHitTime < FLASH_MS) {
            graphics.setColor(Color.RED);
            graphics.fillOval((int) x, (int) y, size, size);
        } else {
            graphics.setColor(outlineColor);
            graphics.fillOval((int) x, (int) y, size, size);

            graphics.setColor(color);
            graphics.fillOval((int) (x + 2.5), (int) (y + 2.5), size - 5, size - 5);
        }
        drawIcon(graphics);
        drawHealthBar(graphics);
    }

    // Draws the icon centered in the circle, scaled to fit without changing its proportions
    private void drawIcon(Graphics graphics) {
        if (icon == null) return;

        double box = (size - 5) * ICON_FRACTION;
        double scale = Math.min(box / icon.getWidth(), box / icon.getHeight());
        int width = (int) (icon.getWidth() * scale);
        int height = (int) (icon.getHeight() * scale);
        int left = (int) (x + size / 2.0 - width / 2.0);
        int top = (int) (y + size / 2.0 - height / 2.0);

        graphics.drawImage(icon, left, top, width, height, null);
    }

    // Red bar for missing health, green bar on top for remaining health, with the numbers above
    private void drawHealthBar(Graphics graphics) {
        int barWidth = size + 20;
        int barLeft = (int) x - 10;

        graphics.setColor(Color.RED);
        graphics.fillRect(barLeft, (int) y - 10, barWidth, 5);

        graphics.setColor(new Color(60, 180, 75));
        graphics.fillRect(barLeft, (int) y - 10, (int) (barWidth * Math.max(hp, 0) / (double) maxHp), 5);

        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("Arial", Font.BOLD, 10));
        graphics.drawString(" " + Math.max(hp, 0) + " / " + maxHp, barLeft + 8, (int) y - 11);
    }
}