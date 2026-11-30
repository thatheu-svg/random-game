import java.awt.Graphics;
import java.awt.Color;
import java.awt.image.BufferedImage;

public class DeadEnemy {
    public static final int MAX_DURATION = 30;

    private double x;
    private double y;
    private int size;
    int duration;
    private BufferedImage deathAnimationOne;
    private BufferedImage deathAnimationTwo;
    private BufferedImage deathAnimationThree;

    public DeadEnemy(double deathX, double deathY, int size, int duration) {
        this.x = deathX;
        this.y = deathY;
        this.size = size;
        this.duration = duration;
        this.deathAnimationOne = Enemy.loadImages("images/smoke1.png");
        this.deathAnimationTwo = Enemy.loadImages("images/smoke2.png");
        this.deathAnimationThree = Enemy.loadImages("images/smoke3.png");
    }

    public boolean durationExpired() {
        return duration >= 30;
    }

    public void tickDuration() {
        duration++;
    }

    public void drawDeathAnimation(Graphics graphics) {
        double box = size;
        int width = 0;
        int height = 0;
        if (deathAnimationOne != null) {
            double scale = Math.min(box / deathAnimationOne.getWidth(), box / deathAnimationOne.getHeight());
            width = (int) (deathAnimationOne.getWidth() * scale);
            height = (int) (deathAnimationOne.getHeight() * scale);
        }
        int left = (int) (x + size / 2.0 - width / 2.0);
        int top = (int) (y + size / 2.0 - height / 2.0);
        int nullwidth = 40;
        int nullheight = 40;
        
        
        if (duration >= 20) {
            if (deathAnimationThree != null) {
                graphics.drawImage(deathAnimationThree, left, top, width, height, null);
            }
            else {
            graphics.setColor(new Color(128, 128, 128));
            graphics.fillOval(left, top, nullwidth, nullheight);
            }
        }

        else if (duration >= 10) {
            if (deathAnimationTwo != null) {
                graphics.drawImage(deathAnimationTwo, left, top, width, height, null);
            }
            else {
            graphics.setColor(new Color(128, 128, 128));
            graphics.fillOval(left + (nullwidth / 4), top + (nullheight / 4), nullwidth / 2, nullheight / 2);
            }
        }

        else if (duration >= 0) {
            if (deathAnimationOne != null) {
                graphics.drawImage(deathAnimationOne, left, top, width, height, null);
            }
            else {
            graphics.setColor(new Color(128, 128, 128));
            graphics.fillOval(left + (nullwidth / 2), top + (nullheight / 2), nullwidth / 4, nullheight / 4);
            }
        }
    }
}