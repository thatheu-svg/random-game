import java.awt.Color;

public class GunnerEnemy extends Enemy {
    private static final int STOP_DISTANCE = 500;
    public GunnerEnemy(double x, double y, double speed, int hp, int damage) {
        super(x, y, speed, (int) (hp * 0.5), 35, damage, new Color(255, 36, 0), new Color(255, 255, 255));
        setImages("images/");
    
    }
    @Override
    public void moveToward(double targetX, double targetY) {
        double dx = targetX - (getPosX() + getSize() / 2.0);
        double dy = targetY - (getPosY() + getSize() / 2.0);
        double distance = Math.hypot(dx, dy);

        if (distance < STOP_DISTANCE) return;

        super.moveToward(targetX, targetY);
    }
}