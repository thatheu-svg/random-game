public class Stats {
    private static final int FRAMES_PER_SECOND = 60;
    int radius;
    int moveAmount;
    int damage;
    int playerMaxHp;
    int playerUpgradedMaxHp;
    private static final int CHARGE_DRAINED_PER_FRAME = 20;
    int chargeDrainedPerFrame;
    private static final int SUPER_CHARGE_NEEDED_START = 1600;
    int superChargeNeeded;
    private static final int HP_HEALED = 10;
    int hpHealed;
    boolean aftershockActive;
    boolean thornsActive;
    boolean secondWindActive;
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
    Hero berry = new Hero("Berry", 100, 8, 20, 60, 300);
    Hero next = new Hero("Next", 120, 10, 50, 10, 30);
    Hero current = berry;
    // work on new character next time, make it accessible, make a menu between game menu and tutorial that lets you choose which character you want to play,
    //  do some balancing, make upgrades unique to next as well
    public Stats() { reset(); }

    public void reset() {
        radius = current.RADIUS_FIRST();
        moveAmount = current.MOVE_AMOUNT();
        damage = current.DAMAGE_FIRST();
        playerMaxHp = current.PLAYER_MAX_HP();
        playerUpgradedMaxHp = current.PLAYER_MAX_HP();
        chargeDrainedPerFrame = CHARGE_DRAINED_PER_FRAME;
        superChargeNeeded = SUPER_CHARGE_NEEDED_START;
        hpHealed = HP_HEALED;
        aftershockActive = false;
        thornsActive = false;
        secondWindActive = false;
        placeCooldownFrames = PLACE_COOLDOWN_FRAMES;
        maxRange = MAX_RANGE;
        orbPullRange = ORB_PULL_RANGE;
        orbHeal = ORB_HEAL_START;
        auraCooldownFrames = AURA_COOLDOWN_FRAMES;
        auraSlowMultiplier = AURA_SLOW_MULTIPLIER;
        puddleSlowMultiplier = PUDDLE_SLOW_MULTIPLIER;
    }
}
