public class Stats {
    private static final int FRAMES_PER_SECOND = 60;
    int radius;
    int moveAmount;
    int damage;
    int playerMaxHp;
    int playerUpgradedMaxHp;
    int chargeDrainedPerFrame;
    private static final int SUPER_CHARGE_MAX_START = 1600;
    int superChargeMax;
    private static final int HP_HEALED = 10;
    int hpHealed;
    boolean aftershockActive;
    boolean thornsActive;
    boolean secondWindActive;
    boolean tripleshotActive;
    boolean homingBulletsActive;
    boolean superRamActive;
    private static final int PLACE_COOLDOWN_FRAMES = 30;
    int placeCooldownFrames;
    private static final int MAX_RANGE = 500;
    int maxRange;
    private static final int ORB_PULL_RANGE = 400;
    int orbPullRange;
    private static final int ORB_HEAL_START = 5;
    int orbHeal;
    private static final int AURA_COOLDOWN_FRAMES = 25 * FRAMES_PER_SECOND;
    int auraCooldownFrames;
    private static final double AURA_SLOW_MULTIPLIER = 0.75;
    double auraSlowMultiplier;
    private static final double PUDDLE_SLOW_MULTIPLIER = 0.75;
    double puddleSlowMultiplier;
    private static final double PUDDLE_HIT_GROWTH_MULTIPLIER = 1;
    double puddleHitGrowthMultiplier;
    static final double STARTING_BULLET_SPEED = 14;
    double bulletSpeed;
    int maxAge;
    int framesPerHit;
    static final int STARTING_BULLET_PIERCE = 3;
    int bulletPierce;
    int superChargedPerHit;
    private static final double STARTING_BULLET_TURN = 0.05; // radians
    double bulletTurn;
    private static final double SUPER_BULLET_SPEED_MULTIPLIER = 1;
    double superBulletSpeedMultiplier;
    

    // More unique stats that aren't just changed by an upgrade or sm
    static final int STARTING_DAMAGE_REDUCTION = 1;
    double damageReduction;
    int moveFastersBought;  
    int biggerPuddlesBought;
    int bulletPiercesBought;
    Hero berry = new Hero("berry", 100, 8, 25, 60, 300, 30, 100, 20);
    Hero rowan = new Hero("rowan", 80, 10, 50, 30, 120, 20, 150, 25);
    Hero thistle = new Hero("thistle", 120, 12, 40, 40, 30, 60, 100, 20);
    Hero current = berry;

    // private static final int HIT_GAIN_COOLDOWN = 20; // 60 frames or one second   // Just gonna leave this in here cuz I'm prob gonna use this soon
    // private int hitGainCooldown = HIT_GAIN_COOLDOWN;

    public Stats() { reset(); }

    public void reset() {
        radius = current.RADIUS_FIRST();
        moveAmount = current.MOVE_AMOUNT();
        damage = current.DAMAGE_FIRST();
        playerMaxHp = current.PLAYER_MAX_HP();
        playerUpgradedMaxHp = current.PLAYER_MAX_HP();
        maxAge = current.DURATION();
        System.out.println(maxAge);
        framesPerHit = current.FRAMES_PER_HIT();
        chargeDrainedPerFrame = current.SUPER_DRAINED_PER_FRAME();
        superChargedPerHit = current.SUPER_CHARGED_PER_HIT();
        superChargeMax = SUPER_CHARGE_MAX_START;
        hpHealed = HP_HEALED;
        aftershockActive = false;
        thornsActive = false;
        secondWindActive = false;
        tripleshotActive = false;
        homingBulletsActive = false;
        superRamActive = false;
        placeCooldownFrames = PLACE_COOLDOWN_FRAMES;
        maxRange = MAX_RANGE;
        orbPullRange = ORB_PULL_RANGE;
        orbHeal = ORB_HEAL_START;
        auraCooldownFrames = AURA_COOLDOWN_FRAMES;
        auraSlowMultiplier = AURA_SLOW_MULTIPLIER;
        puddleSlowMultiplier = PUDDLE_SLOW_MULTIPLIER;
        puddleHitGrowthMultiplier = PUDDLE_HIT_GROWTH_MULTIPLIER;
        bulletSpeed = STARTING_BULLET_SPEED;
        bulletPierce = STARTING_BULLET_PIERCE;
        damageReduction = STARTING_DAMAGE_REDUCTION;
        moveFastersBought = 0;
        biggerPuddlesBought = 0;
        bulletPiercesBought = 0;
        bulletTurn = STARTING_BULLET_TURN;
        superBulletSpeedMultiplier = SUPER_BULLET_SPEED_MULTIPLIER;
    }
}
