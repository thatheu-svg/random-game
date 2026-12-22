import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;

public class Punch {
    private static final double DISTANCE_FROM_PLAYER = 150;
    private static final int TRAVEL_TIME = 20;
    static final int FRAMES_UNTIL_SECOND_HIT = 20;

    Stats stats = new Stats();
    double x;
    double y;
    double startX;
    double startY;
    double speed;
    int radius;
    int damage;
    int age;
    double angle;
    int framesSinceLastHit = stats.current.FRAMES_PER_HIT();
    int framesUntilSecondHit = FRAMES_UNTIL_SECOND_HIT;
    boolean doSecondHit;

    Punch(double x, double y, double speed, int radius, int damage, int age, double angle, double startX, double startY) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.radius = radius;
        this.damage = damage;
        this.age = age;
        this.angle = angle;
        this.startX = startX;
        this.startY = startY;
    }

    public boolean isExpired() {
        System.out.println(stats.maxAge);
        return age >= stats.maxAge;
    }

    // public boolean fullyTraveled() {
    //     return traveled;
    // }

    public void stayWithPlayer(double playerCenterX, double playerCenterY) {
        x = playerCenterX + Math.cos(angle) * DISTANCE_FROM_PLAYER;
        y = playerCenterY + Math.sin(angle) * DISTANCE_FROM_PLAYER;
    }

    public void moveToMaxRange(double playerCenterX, double playerCenterY, double playerdx, double playerdy) {
        double finalX = startX + Math.cos(angle) * DISTANCE_FROM_PLAYER;
        double finalY = startY + Math.sin(angle) * DISTANCE_FROM_PLAYER;
        double dx = finalX - x;
        double dy = finalY - y;

        x += playerdx + dx / TRAVEL_TIME;
        y += playerdy + dy / TRAVEL_TIME;

        // if (Math.hypot(dx, dy) <= Math.hypot());
    }

    public void draw(Graphics2D g2, BufferedImage sprite) {
        int left = (int) (x - radius);
        int top = (int) (y - radius);
        int diameter = radius * 2;

        if (sprite != null) {
            AffineTransform oldTransform = g2.getTransform();
            g2.rotate(angle, x, y);
            g2.drawImage(sprite, left, top, diameter, diameter, null);
            g2.setTransform(oldTransform);
        } else {
            AffineTransform oldTransform = g2.getTransform();
            g2.setColor(new Color(60, 120, 255, 120));
            g2.rotate(angle, x, y);
            g2.fillRect(left, top, diameter, diameter);
            g2.setTransform(oldTransform);
        }
    }
}
