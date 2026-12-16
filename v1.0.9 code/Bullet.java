import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class Bullet {
    private static final int GUNNER_BULLET_AGE = 300;

    double x;
    double y;
    double speed;
    int radius;
    int damage;
    int age;
    double angle;
    double launchAngle;
    Stats stats;
    int pierce;
    double aftershockMulti = 1;

    Map<Enemy, Integer> lastHitAge = new HashMap<>();

    Bullet(double x, double y, double speed, int radius, int damage, int age, double angle, Stats stats, int pierce) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.radius = radius;
        this.damage = damage;
        this.age = age;
        this.angle = angle;
        this.launchAngle = angle;
        this.stats = stats;
        this.pierce = pierce;
    }

    public boolean isExpired() {
        return age >= stats.maxAge;
    }

    public boolean isExpiredGunner() {
        return age >= GUNNER_BULLET_AGE;
    }

    public boolean isPierceCapped() {
        return lastHitAge.size() >= pierce;
    }

    public boolean canHit(Enemy enemy) {
        if (!lastHitAge.containsKey(enemy)) {
            return true;
        }
        int ageWhenHit = lastHitAge.get(enemy);
        if (age - ageWhenHit >= stats.framesPerHit) {
            return true;
        }
        return false;
    }

    public void moveAway() {
        double vx = Math.cos(angle) * speed;
        double vy = Math.sin(angle) * speed;

        x += vx;
        y += vy;
    }

    public void steerTowards(List<Enemy> enemies) {
        Enemy best = null;
        double closestDistance = Double.MAX_VALUE;
        for (Enemy enemy : enemies) {
            double dx = (enemy.getPosX() + enemy.getSize() / 2.0) - x;
            double dy = (enemy.getPosY() + enemy.getSize() / 2.0) - y;
            double targetAngle = Math.atan2(dy, dx);
            double distance = Math.hypot(dx, dy);
            double coneDiff = launchAngle - targetAngle;
            double fixedConeDiff = Math.atan2(Math.sin(coneDiff), Math.cos(coneDiff));
            if (Math.abs(fixedConeDiff) > Math.PI / 8) continue;
            if (distance < closestDistance) {
                best = enemy;
                closestDistance = distance;
            }
        }
            if (best == null) return;
            double dx = (best.getPosX() + best.getSize() / 2.0) - x;
            double dy = (best.getPosY() + best.getSize() / 2.0) - y;
            double bestAngle = Math.atan2(dy, dx);
            double diff = Math.atan2(Math.sin(angle - bestAngle), Math.cos(angle - bestAngle));

            angle -= Math.max(Math.min(diff, stats.bulletTurn), -stats.bulletTurn);
    }

    // // DEBUG: draws the homing cone. Remove or switch off when done.
    // public static boolean DEBUG_CONE = true;
    // // boilerplate vibecoded in just for debugging
    // public void drawCone(Graphics2D g2, double halfAngle, double range) {
    //     if (!DEBUG_CONE) return;

    //     // translucent wedge
    //     // fillArc uses degrees, counterclockwise, and screen y points down, so negate
    //     int startDeg = (int) Math.round(-Math.toDegrees(launchAngle + halfAngle));
    //     int sweepDeg = (int) Math.round(Math.toDegrees(halfAngle * 2));
    //     g2.setColor(new Color(255, 255, 0, 40));
    //     g2.fillArc((int) (x - range), (int) (y - range), (int) (range * 2), (int) (range * 2), startDeg, sweepDeg);

    //     // the two edges of the cone
    //     g2.setColor(new Color(255, 255, 0, 160));
    //     g2.drawLine((int) x, (int) y,
    //             (int) (x + Math.cos(launchAngle + halfAngle) * range),
    //             (int) (y + Math.sin(launchAngle + halfAngle) * range));
    //     g2.drawLine((int) x, (int) y,
    //             (int) (x + Math.cos(launchAngle - halfAngle) * range),
    //             (int) (y + Math.sin(launchAngle - halfAngle) * range));
    // }

    public boolean isTouchingPlayer(double playerX, double playerY, int playerSize) {
        double dx = x - (playerX + playerSize / 2.0);
        double dy = y - (playerY + playerSize / 2.0);
        return Math.hypot(dx, dy) <= radius / 2.0 + playerSize / 2.0;
    }

    public void draw(Graphics g, Graphics2D g2, BufferedImage sprite) {
        int left = (int) (x - radius);
        int top = (int) (y - radius);
        int diameter = radius * 2;

        if (sprite != null) {
            AffineTransform oldTransform = g2.getTransform();
            g2.rotate(angle, x, y);
            g.drawImage(sprite, left, top, diameter, diameter, null);
            g2.setTransform(oldTransform);
        } else {
            AffineTransform oldTransform = g2.getTransform();
            g.setColor(new Color(60, 120, 255, 120));
            g2.rotate(angle, x, y);
            g.fillRect(left, top, diameter, diameter);
            g2.setTransform(oldTransform);
        }
    }
}
