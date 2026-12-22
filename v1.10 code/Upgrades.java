import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
public final class Upgrades {
    private static final Map<String, BufferedImage> imageCache = new HashMap<>();

    public static BufferedImage biggerpuddles = loadImages("images/biggerpuddles.png");
    public static BufferedImage movefaster = loadImages("images/movefaster.png");
    public static BufferedImage moredamage = loadImages("images/moredamage.png");
    public static BufferedImage tougherberry = loadImages("images/tougherberry.png");
    public static BufferedImage holdmoresuper = loadImages("images/holdmoresuper.png");
    public static BufferedImage aftershock = loadImages("images/aftershock.png"); //
    public static BufferedImage fasterthrows = loadImages("images/fasterthrows.png");
    public static BufferedImage healyourselfmore = loadImages("images/healyourselfmore.png");
    public static BufferedImage lesssuperchargeused = loadImages("images/lesssuperchargeused.png");
    public static BufferedImage longarm = loadImages("images/longarm.png");
    public static BufferedImage magnet = loadImages("images/magnet.png");
    public static BufferedImage overheal = loadImages("images/overheal.png");
    public static BufferedImage puddleslows = loadImages("images/puddleslows.png");
    public static BufferedImage secondwind = loadImages("images/secondwind.png");
    public static BufferedImage thorns = loadImages("images/thorns.png");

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
    public static class BiggerPuddles implements Upgrade {

        private static final int MAX_BUYS = 2;
        private int bought = 0;
        private final Stats stats;

        public BiggerPuddles(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Bigger Weapons";
        }

        @Override
        public String getDescription() {
            return "Weapons get +10 radius. Can be bought twice.";
        }

        @Override
        public void apply() {
            stats.radius += 10;
            stats.biggerPuddlesBought++;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS;
        }

        @Override
        public BufferedImage getImage() {
            return biggerpuddles;
        }
    }

    public static class MoveFaster implements Upgrade {
        private static final int MAX_BUYS = 3;
        private int bought = 0;
        private final Stats stats;

        public MoveFaster(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Fleet Feet";
        }

        @Override
        public String getDescription() {
            return "+3 movement speed. Can be bought 3 times.";
        }

        @Override
        public void apply() {
            stats.moveAmount += 3;
            stats.moveFastersBought++;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS;
        }

        public BufferedImage getImage() {
            return movefaster;
        }
    }

    public static class MoreDamage implements Upgrade {
        private int moreDamageNextTime = 0;
        private final Stats stats;

        public MoreDamage(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "More damage";
        }

        @Override
        public String getDescription() {
            if (stats.current != stats.rowan) {
                return "Weapons deal +5 damage. Each purchase adds +5 more than the last.";
            }
            else {
                return "Weapons deal +10 damage. Each purchase adds +5 more than the last.";
            }
        }

        @Override
        public void apply() {
            if (stats.current != stats.rowan) {
                stats.damage += 5 + moreDamageNextTime;
            }
            else {
                stats.damage += 10 + moreDamageNextTime;
            }
            moreDamageNextTime += 5;
        }

        public BufferedImage getImage() {
            return moredamage;
        }
    }

    public static class MorePlayerHp implements Upgrade {
        private int moreHpNextTime = 0;
        private final Stats stats;

        public MorePlayerHp(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Tougher Hero";
        }

        @Override
        public String getDescription() {
            return "+20 max HP. Each purchase adds +10 more than the last.";
        }

        @Override
        public void apply() {
            stats.playerMaxHp += 20 + moreHpNextTime;
            moreHpNextTime += 10;
        }

        public BufferedImage getImage() {
            return tougherberry;
        }
    }

    public static class LessSuperChargeUsed implements Upgrade {
        private final Stats stats;

        public LessSuperChargeUsed(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Efficient Super";
        }

        @Override
        public String getDescription() {
            return "Your super drains 20% less charge.";
        }

        @Override
        public void apply() {
            stats.chargeDrainedPerFrame *= 0.8;
        }

        public BufferedImage getImage() {
            return lesssuperchargeused;
        }
    }

    public static class RamSuper implements Upgrade {
        private final Stats stats;
        private static final int MAX_BUYS = 1;
        private int bought = 0;

        public RamSuper(Stats stats) {
            this.stats = stats;
        }

        @Override
        public String getName() {
            return "Super Ram";
        }

        @Override
        public String getDescription() {
            return "While supering, enemies you run into take (puddle damage + 25) contact damage.";
        }

        @Override
        public void apply() {
            stats.superRamActive = true;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS && stats.current == stats.berry;
        }
    }

    public static class HealYourselfMore implements Upgrade {
        private final Stats stats;

        public HealYourselfMore(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Puddle Healing";
        }

        @Override
        public String getDescription() {
            return "Standing in puddles heals 20% more.";
        }

        @Override
        public boolean isAvailable() {
            return stats.current == stats.berry;
        }

        @Override
        public void apply() {
            stats.hpHealed *= 1.2;
        }

        public BufferedImage getImage() {
            return healyourselfmore;
        }
    }

    public static class MoreBulletPierce implements Upgrade {
        private final Stats stats;

        public MoreBulletPierce(Stats stats) {
            this.stats = stats;
        }

        @Override 
        public String getName() {
            return "More Pierce";
        }
        
        @Override
        public String getDescription() {
            return "Bullets gain +2 pierce, from their base of 5";
        }

        @Override
        public boolean isAvailable() {
            return stats.current == stats.rowan;
        }

        @Override
        public void apply() {
            stats.bulletPierce += 2;
            stats.bulletPiercesBought++;
        }
    }

    public static class Aftershock implements Upgrade {
        private static final int MAX_BUYS = 1;
        private int bought = 0;
        private final Stats stats;

        public Aftershock(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Aftershock";
        }

        @Override
        public String getDescription() {
            return "Weapons explode when they expire, dealing half damage in a wider area.";
        }

        @Override
        public void apply() {
            stats.aftershockActive = true;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS;
        }

        public BufferedImage getImage() {
            return aftershock;
        }
    }

    public static class Thorns implements Upgrade {
        private static final int MAX_BUYS = 1;
        private int bought = 0;
        private final Stats stats;

        public Thorns(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Thorns";
        }

        @Override
        public String getDescription() {
            return "Enemies that hit you take 50 damage and you gain a 20% chance to not take damage";
        }

        @Override
        public void apply() {
            stats.thornsActive = true;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS;
        }

        public BufferedImage getImage() {
            return thorns;
        }
    }
    public static class SecondWind implements Upgrade {
        private static final int MAX_BUYS = 1;
        private int bought = 0;
        private final Stats stats;

        public SecondWind(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Second Wind";
        }

        @Override
        public String getDescription() {
            return "Once per run, survive a lethal hit, go back to half HP and become immune for 5 seconds.";
        }

        @Override
        public void apply() {
            stats.secondWindActive = true;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS;
        }

        public BufferedImage getImage() {
            return secondwind;
        }
    }

    public static class TripleShot implements Upgrade {
        private static final int MAX_BUYS = 1;
        private int bought = 0;
        private final Stats stats;

        public TripleShot(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Tripleshot";
        }

        @Override
        public String getDescription() {
            return "Next now shoots 3 bullets with some spread, side ones are weaker";
        }

        @Override
        public void apply() {
            stats.tripleshotActive = true;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS && stats.current == stats.rowan;
        }
    }

    public static class HomingBullets implements Upgrade {
        private static final int MAX_BUYS = 1;
        private int bought = 0;
        private final Stats stats;

        public HomingBullets(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Homing Bullets";
        }

        @Override
        public String getDescription() {
            return "Bullets now home to the nearest target";
        }

        @Override
        public void apply() {
            stats.homingBulletsActive = true;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS && stats.current == stats.rowan;
        }
    }

    public static class BetterHoming implements Upgrade {
        private final Stats stats;

        public BetterHoming(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Better Homing";
        }

        @Override
        public String getDescription() {
            return "Bullets home more powerfully (0.05 + 0.05 per upgrade)";
        }

        @Override
        public void apply() {
            stats.bulletTurn += 0.05;
        }

        @Override
        public boolean isAvailable() {
            return stats.homingBulletsActive && stats.current == stats.rowan;
        }
    }

    public static class GrowingPuddles implements Upgrade {
        private static final int MAX_BUYS = 1;
        private int bought = 0;
        private final Stats stats;

        public GrowingPuddles(Stats stats) {
            this.stats = stats;
        }

        @Override
        public String getName() {
            return "Growing Puddles";
        }

        @Override 
        public String getDescription() {
            return "Puddles grow each time they hit an enemy";
        }

        @Override
        public void apply() {
            stats.puddleHitGrowthMultiplier = 1.1;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS && stats.current == stats.berry;
        }
    }

    public static class FasterThrows implements Upgrade {
        private static final int MAX_BUYS = 3;
        private int bought = 0;
        private final Stats stats;

        public FasterThrows(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Faster Throws";
        }

        @Override
        public String getDescription() {
            return "Puddles can be placed 20% faster. Can be bought 3 times.";
        }

        @Override
        public void apply() {
            stats.placeCooldownFrames = Math.max(8, (int) (stats.placeCooldownFrames * 0.8));
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS && stats.current == stats.berry;
        }

        public BufferedImage getImage() {
            return fasterthrows;
        }
    }

    public static class LongArm implements Upgrade {
        private static final int MAX_BUYS = 1;
        private int bought = 0;
        private final Stats stats;

        public LongArm(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Long Arm";
        }

        @Override
        public String getDescription() {
            return "Puddles can be placed as far as you need.";
        }

        @Override
        public void apply() {
            stats.maxRange += 1920;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS && stats.current == stats.berry;
        }

        public BufferedImage getImage() {
            return longarm;
        }
    }

    public static class Magnet implements Upgrade {
        private static final int MAX_BUYS = 3;
        private int bought = 0;
        private final Stats stats;

        public Magnet(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Magnet";
        }

        @Override
        public String getDescription() {
            return "XP orbs are pulled toward you from +200 pixels farther away. Can be bought 3 times.";
        }

        @Override
        public void apply() {
            stats.orbPullRange += 200;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS;
        }

        public BufferedImage getImage() {
            return magnet;
        }
    }

    public static class HealingOrbs implements Upgrade {
        private static final int MAX_BUYS = 3;
        private int bought = 0;
        private final Stats stats;

        public HealingOrbs(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Healing Orbs";
        }

        @Override
        public String getDescription() {
            return "Collecting an XP orb heals +5 HP. Can be bought 3 times.";
        }

        @Override
        public void apply() {
            stats.orbHeal += 5;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS;
        }
    }

    public static class AuraMoreOften implements Upgrade {
        private static final int MAX_BUYS = 5;
        private int bought = 0;
        private final Stats stats;

        public AuraMoreOften(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Shorter Aura Cooldown";
        }

        @Override
        public String getDescription() {
            return "Aura comes off cooldown 3 seconds faster";
        }

        @Override
        public void apply() {
            stats.auraCooldownFrames -= 180;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS;
        }
    }

    public static class AuraSlowsMore implements Upgrade {
        private static final int MAX_BUYS = 2;
        private int bought = 0;
        private final Stats stats;

        public AuraSlowsMore(Stats stats) {
            this.stats = stats;
        }

        @Override
        public String getName() {
            return "Aura Slows More";
        }

        @Override
        public String getDescription() {
            return "Aura slows enemies 20% more";
        }

        @Override
        public void apply() {
            stats.auraSlowMultiplier *= 0.8;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS;
        }
    }

    public static class Overheal implements Upgrade {
        private final Stats stats;

        public Overheal(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Overheal";
        }

        @Override
        public String getDescription() {
            return "Puddles can now heal you past max hp. Your overhealed max hp is the original * 1.2(Number of times this is bought).";
        }

        @Override
        public void apply() {
            stats.playerUpgradedMaxHp *= 1.2;
        }

        @Override
        public boolean isAvailable() {
            return stats.current == stats.berry;
        }

        public BufferedImage getImage() {
            return overheal;
        }
    }

    public static class PuddleSlows implements Upgrade {
        private static final int MAX_BUYS = 2;
        private int bought = 0;
        private final Stats stats;

        public PuddleSlows(Stats stats) {
            this.stats = stats;
        }
        @Override
        public String getName() {
            return "Puddle slows";
        }

        @Override
        public String getDescription() {
            return "The amount puddles slow enemies down by is increased by 0.2x (from 0.75x speed to 0.55)";
        }

        @Override
        public void apply() {
            stats.puddleSlowMultiplier -= 0.2;
            bought++;
        }

        @Override
        public boolean isAvailable() {
            return bought < MAX_BUYS && stats.current == stats.berry;
        }

        public BufferedImage getImage() {
            return puddleslows;
        }
    }
}