import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;
import java.util.HashMap;
import java.util.Map;
public class Bullet {

    double x;
    double y;
    double speed;
    int radius;
    int damage;
    int age;
    double angle;
    Stats stats;
    int framesSinceLastHit;
    int pierce;

    Map<Enemy, Integer> lastHitAge = new HashMap<>();

    Bullet(double x, double y, double speed, int radius, int damage, int age, double angle, Stats stats, int pierce) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.radius = radius;
        this.damage = damage;
        this.age = age;
        this.angle = angle;
        this.stats = stats;
        framesSinceLastHit = stats.framesPerHit;
        this.pierce = pierce;
    }

    public boolean isExpired() {
        return age >= stats.maxAge;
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
