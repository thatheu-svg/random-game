import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;
public class Bullet {
    static final int MAX_AGE = 480;

    double x;
    double y;
    int radius;
    int damage;
    int age;
    double angle;

    Bullet(double x, double y, int radius, int damage, int age, double angle) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.damage = damage;
        this.age = age;
        this.angle = angle;
    }

    public boolean isExpired() {
        return age >= MAX_AGE;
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
        } 
        else {
            AffineTransform oldTransform = g2.getTransform();
            g.setColor(new Color(60, 120, 255, 120));
            g2.rotate(angle, x, y);
            g.fillRect(left, top, diameter, diameter);
            g2.setTransform(oldTransform);
        }
    }
}
