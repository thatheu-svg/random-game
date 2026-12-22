import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.PointerInfo;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.FontMetrics;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import javax.imageio.ImageIO;
import javax.swing.*;


// please don't forget to upload files to github alongside uploading the zip as a release
// also update readme every time

// Rome, haha get it? Cuz all roads lead to rome? and this is the main file?
// sorry.

public class Rome {

    // Program entry point: builds the window and puts the game panel inside it
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Berry Blast (man idk)");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setContentPane(new GamePanel());
            window.pack();
            window.setExtendedState(JFrame.MAXIMIZED_BOTH);

            // Center the window on the monitor the mouse is on
            PointerInfo pointer = MouseInfo.getPointerInfo();
            if (pointer != null) {
                Rectangle screen = pointer.getDevice().getDefaultConfiguration().getBounds();
                window.setLocation(screen.x + (screen.width - window.getWidth()) / 2,
                        screen.y + (screen.height - window.getHeight()) / 2);
            } else {
                window.setLocationRelativeTo(null);
            }
            window.setVisible(true);
        });
    }

    // The drawing surface inside the window. It also runs the whole game.
    private static class GamePanel extends JPanel {

        // Constants

        // Screen and timing (60 frames is 1 second)
        private static final int PANEL_WIDTH = 1920;
        private static final int PANEL_HEIGHT = 1040;
        private static final int FRAMES_PER_SECOND = 60;
        private static final double STEP_NANOS = 1_000_000_000.0 / FRAMES_PER_SECOND;
        private static final int TICK_CHECK_MS = 4;          // how often the timer checks the clock
        private static final int MAX_STEPS_PER_TICK = 5;     // most game steps run in one check
        private double scale = 1.0;    // how much the 1920x1040 game is shrunk or grown
        private double offsetX = 0;    // black bar width on the left
        private double offsetY = 0;    // black bar height on top
        private double toGameX(int windowX) { return (windowX - offsetX) / scale; }
        private double toGameY(int windowY) { return (windowY - offsetY) / scale; }
        Rectangle screen = new Rectangle(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        Rectangle playButton = new Rectangle(PANEL_WIDTH / 2 - 200, (int) (PANEL_HEIGHT * 0.75) - 75, 400, 125);
        private int whichScreen = 0;

        // Player
        private final Stats stats = new Stats();
        Map<Enemy, Integer> RamLastHitAge = new HashMap<>();
        private static final int PLAYER_SIZE = 48;
        private static final Color PLAYER_COLOR = new Color(128, 130, 177);  // used if the sprite fails to load
        private static final int HIT_COOLDOWN_FRAMES = 60;   // invincibility after being hit
        private static final int HEAL_COOLDOWN_FRAMES = 30;
        private double dx = 0;
        private double dy = 0;
        private int speedDuringSuper = stats.moveAmount;
        private static final int SUPER_CHARGED_START = 0;
        private int superCharged = SUPER_CHARGED_START;
        private static final int SUPER_MIN_TO_START = 200;    // charge needed before the super can start
        private static final int HIT_GAIN_COOLDOWN = 20; // 60 frames or one second
        private int hitGainCooldown = HIT_GAIN_COOLDOWN;
        private int hits = 0;
        private double superDistanceSincePuddle = 0;
        private boolean isUsingSuper = false;
        private static final double WASD_DURING_SUPER = 0.25; // 1.0 when not supering
        private int theta = 0;
        private static final int INCREASE_IN_THETA = 12;
        int ramAge;

        // Milestone wave + aura
        private static final int AURA_KILL_MILESTONE = 200;        // kills needed to trigger the wave and unlock the aura
        private static final int WAVE_SPAWN_PAUSE_FRAMES = 5 * FRAMES_PER_SECOND;   // no spawns for 5 seconds after the wave
        private final Wave wave = new Wave();
        private final Aura aura = new Aura();


        // Puddles
        private static final int MAX_DELAY_FRAMES = 60;
        private static final int MIN_DELAY_FRAMES = 10;
        private static final double SUPER_PUDDLE_DAMAGE_MULTI = 0.5;
        private static final double SUPER_PUDDLE_RADIUS_MULTI = 0.8;

        // Thistle adjacent
        Punch punch = new Punch(MAX_STEPS_PER_TICK, MAX_DELAY_FRAMES, speedDuringSuper, ALLBITS, ramAge, ramAge, ABORT, SUPER_MIN_TO_START, SUPER_CHARGED_START); // this is wrong but is set in mouselistener so its fine

        // Upgrades
        private static final int BASE_XP_TO_UPGRADE = 3;  // kills needed before the extra from moreKillsToNextUpgrade
        private boolean secondWindProcced = false;

        // Enemy
        private static final int MAX_ENEMIES = 30;
        private static final int START_SPAWN_GAP = 120;      // 2 seconds between spawns at the start
        private static final int FASTEST_SPAWN_GAP = FRAMES_PER_SECOND;  // 1 second at max difficulty
        private static final int FRAMES_TO_MAX_DIFFICULTY = 36000;       // 10 minutes
        private static final double BASIC_ENEMY_SPEED = 3;
        private static final double MAX_BASIC_ENEMY_SPEED = 7;
        private static final int KILL_COUNT_START = 0;
        private static final int BASIC_ENEMY_HP = 100;
        private static final int BASIC_ENEMY_SIZE = 50;
        private static final int BASIC_ENEMY_DAMAGE = 40;
        private static final Color BASIC_ENEMY_COLOR = (Color.WHITE);
        private static final Color BASIC_ENEMY_OUTLINE_COLOR = (Color.GRAY);

        // Minibosses
        private static final int FIRST_MINI_SPAWN = 50;
        private int minibossesAlive = 0;
        private int minibossLimit = 1;
        private int firstKillTime = 0;
        private boolean isFirstKill = true;

        // Things in the world
        private final List<Enemy> enemies = new ArrayList<>();
        private final List<DeadEnemy> deadEnemies = new ArrayList<>();
        private final List<Puddle> puddles = new ArrayList<>();
        private final List<Bullet> bullets = new ArrayList<>();
        private final List<Punch> punches = new ArrayList<>();
        private final List<Bullet> gunnerBullets = new ArrayList<>();
        private final List<Orb> orbs = new ArrayList<>();
        private final List<Upgrade> allUpgrades = new ArrayList<>();
        private final Set<Integer> pressedKeys = new HashSet<>();
        private final List<Tutorial> tutorialScreens = new ArrayList<>();
        private final Random random = new Random();

        // Images (null if the file couldn't be loaded)
        private static final BufferedImage berrySprite = loadSprite("images/berry.png");
        private static final BufferedImage nextSprite = loadSprite("images/rowan.png");
        private static final BufferedImage nextSuperSprite = loadSprite("images/rowansuper.png");
        private final BufferedImage puddleSprite = loadSprite("images/puddle.png");
        private static final BufferedImage bulletSprite = loadSprite("images/bullet.png");
        private static final BufferedImage punchSprite = loadSprite("images/punch.png");


        // The upgrade menu (draws its own cards and finds which one is clicked)
        private final UpgradeMenu menu = new UpgradeMenu();

        // Player state
        private double playerX = PANEL_WIDTH / 2;
        private double playerY = PANEL_HEIGHT / 2;
        private int playerHp = stats.playerMaxHp;
        private int killCount = KILL_COUNT_START;
        private enum GameState {
            PLAYING, PAUSED, UPGRADE_MENU, GAME_OVER, GAME_MENU, TUTORIAL
        }
        private GameState state = GameState.GAME_MENU;
        // Timers (all counted in frames)
        private int hitCooldown = HIT_COOLDOWN_FRAMES;  // counts UP to HIT_COOLDOWN_FRAMES
        private int placeCooldown = 0;                  // counts DOWN to 0
        private int healCooldown = HEAL_COOLDOWN_FRAMES;
        private int frameCount = 0;
        private long lastTickNanos = System.nanoTime();
        private double accumulatorNanos = 0;
        private int framesUntilSpawn = START_SPAWN_GAP;

        // Menu and upgrade state
        private double moreXpToNextUpgrade = 0;
        private int xpToUpgrade = BASE_XP_TO_UPGRADE + (int) moreXpToNextUpgrade;
        private int startingXpToUpgrade = xpToUpgrade;

        // Tutorial
        private static Rectangle selectBerry = new Rectangle(PANEL_WIDTH / 4, PANEL_HEIGHT / 4, 300, 400);
        private static Rectangle selectRowan = new Rectangle(PANEL_WIDTH * 3 / 4 - 300, PANEL_HEIGHT / 4, 300, 400);

        // SETUP

        GamePanel() {
            setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
            setBackground(Color.BLACK);

            // checks for keyboard controls
            for (int keyCode : new int[] {KeyEvent.VK_W, KeyEvent.VK_A, KeyEvent.VK_S, KeyEvent.VK_D, KeyEvent.VK_R, KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3, KeyEvent.VK_ENTER, KeyEvent.VK_P, KeyEvent.VK_SPACE, KeyEvent.VK_E}) {
                bindKey(keyCode, true);
                bindKey(keyCode, false);
            }

            tutorialScreens.add(GamePanel::drawTutorialOne);
            tutorialScreens.add(GamePanel::drawTutorialTwo);
            tutorialScreens.add(GamePanel::drawTutorialThree);
            tutorialScreens.add(GamePanel::drawTutorialFour);
            tutorialScreens.add(GamePanel::drawTutorialFive);

            // Left click places a puddle
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    if (state == GameState.UPGRADE_MENU) {
                        int card = menu.cardAt((int) toGameX(event.getX()), (int) toGameY(event.getY()), PANEL_WIDTH, PANEL_HEIGHT);
                        if (card >= 0) chooseUpgrade(card);
                        return;
                    }
                    double playerCenterX = playerX + PLAYER_SIZE / 2.0;
                    double playerCenterY = playerY + PLAYER_SIZE / 2.0;
                    double targetX = toGameX(event.getX());
                    double targetY = toGameY(event.getY());
                    double dxmouse = targetX - playerCenterX;
                    double dymouse = targetY - playerCenterY;
                    double distance = Math.hypot(dxmouse, dymouse);

                    double fraction = Math.min(distance, stats.maxRange) / stats.maxRange;
                    int delay = MIN_DELAY_FRAMES + (int) (fraction * (MAX_DELAY_FRAMES - MIN_DELAY_FRAMES));
                    if (state == GameState.GAME_MENU) {
                        boolean buttonPressed = playButton.contains((int) targetX, (int) targetY);
                        if (buttonPressed) {
                            state = GameState.TUTORIAL;
                            repaint();
                            return;
                        }
                    }
                    if (state == GameState.TUTORIAL) {
                        boolean clickAnywhere = screen.contains((int) targetX, (int) targetY);
                        boolean choseBerry = selectBerry.contains((int) targetX, (int) targetY);
                        boolean choseRowan = selectRowan.contains((int) targetX, (int) targetY);
                        int stop = tutorialScreens.size() - 1;
                        if (clickAnywhere && whichScreen < stop) {
                            whichScreen += 1;
                            repaint();
                            return;
                        } else if (choseBerry && whichScreen >= stop) {
                            stats.current = stats.berry;
                            stats.reset();
                            playerHp = stats.current.PLAYER_MAX_HP();
                            state = GameState.PLAYING;
                            return;
                        } else if (choseRowan && whichScreen >= stop) {
                            stats.current = stats.rowan;
                            stats.reset();
                            playerHp = stats.current.PLAYER_MAX_HP();
                            state = GameState.PLAYING;
                            return;
                        }
                    }
                    if (state != GameState.PLAYING) return;
                    if (isUsingSuper && stats.current == stats.berry) return;
                    if (placeCooldown > 0) return;
                    if (distance > stats.maxRange) {
                        targetX = playerCenterX + dxmouse * (stats.maxRange / distance);
                        targetY = playerCenterY + dymouse * (stats.maxRange / distance);
                    }
                    if (stats.current == stats.berry) {
                        Puddle puddle = new Puddle(
                            targetX, targetY, stats.radius, stats.damage, 0, delay, stats);
                        puddles.add(puddle);
                        placeCooldown = stats.placeCooldownFrames;
                    }
                    if (stats.current == stats.rowan) {
                        double playerXAtClick = playerCenterX;
                        double playerYAtClick = playerCenterY;
                        Bullet bullet = new Bullet(playerXAtClick, playerYAtClick, stats.bulletSpeed, stats.radius, stats.damage, 0, Math.atan2(dymouse, dxmouse), stats, stats.bulletPierce);
                        Bullet bulletspread1 = new Bullet(playerXAtClick, playerYAtClick, stats.bulletSpeed, (int) (stats.radius * 0.7), (int) (stats.damage * 0.5), 0, Math.atan2(dymouse, dxmouse) + (Math.PI / 8), stats, stats.bulletPierce);
                        Bullet bulletspread2 = new Bullet(playerXAtClick, playerYAtClick, stats.bulletSpeed, (int) (stats.radius * 0.7), (int) (stats.damage * 0.5), 0, Math.atan2(dymouse, dxmouse) - (Math.PI / 8), stats, stats.bulletPierce);
                        if (stats.tripleshotActive) {
                            bullets.add(bullet);
                            bullets.add(bulletspread1);
                            bullets.add(bulletspread2);
                        }
                        else {
                            bullets.add(bullet);
                        }
                        placeCooldown = stats.placeCooldownFrames;
                    }
                    if (stats.current == stats.thistle) { // make it change which side comes out first by comparing it against rome's dx and dy and mouse x and y
                        punch = new Punch(playerCenterX, playerCenterY, 10, 30, 40, 0, Math.atan2(dymouse, dxmouse) + (3 * Math.PI) / 18, playerCenterX, playerCenterY);
                        punches.add(punch);
                        punch.framesUntilSecondHit = punch.FRAMES_UNTIL_SECOND_HIT;
                    }
                }
            });

            // Hover highlight for the upgrade cards
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent event) {
                    if (state != GameState.UPGRADE_MENU) return;
                    if (menu.updateHover((int) toGameX(event.getX()), (int) toGameY(event.getY()), PANEL_WIDTH, PANEL_HEIGHT)) {
                        repaint();
                    }
                }
            });

            // Start the game loop
            buildUpgrades();
            new Timer(TICK_CHECK_MS, e -> tick()).start();
        }

        // Loads an image, or returns null (and prints the path) if it fails
        private static BufferedImage loadSprite(String path) {
            try (InputStream in = GamePanel.class.getResourceAsStream("/" + path)) {
                if (in != null) {
                    return ImageIO.read(in);
                }
                File file = new File(path);   // fallback for running from the editor
                if (file.exists()) {
                    return ImageIO.read(file);
                }
            } catch (IOException e) {
                // falls through to the message below
            }
            return null;
        }

        // controls

        // Connects one key (press or release) to setKeyPressed
        private void bindKey(int keyCode, boolean pressed) {
            String name = keyCode + (pressed ? "Press" : "Release");
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyCode, 0, !pressed), name);
            getActionMap().put(name, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    setKeyPressed(keyCode, pressed);
                }
            });
        }

        // Records which keys are held, and handles restart, pause, and the upgrade menu
        private void setKeyPressed(int keyCode, boolean pressed) {
            if (pressed) {
                pressedKeys.add(keyCode);
            } else {
                pressedKeys.remove(keyCode);
            }

            if (pressed && keyCode == KeyEvent.VK_R && isGameOver()) {
                restartGame();
            }

            // P pauses, but not while the upgrade menu is open or the game is over
            if (pressed && keyCode == KeyEvent.VK_P) {
                if (state == GameState.PLAYING) {
                    state = GameState.PAUSED;
                    repaint();
                } else if (state == GameState.PAUSED) {
                    state = GameState.PLAYING;
                    repaint();
                }
            }

            // E casts the aura once it has been unlocked
            if (pressed && keyCode == KeyEvent.VK_E && state == GameState.PLAYING) {
                aura.cast();
            }

            // Enter opens the upgrade menu once enough XP is collected
            if (pressed && keyCode == KeyEvent.VK_ENTER && state == GameState.PLAYING) {
                if (menu.open(allUpgrades, random)) {
                    state = GameState.UPGRADE_MENU;
                    repaint();
                }
            }

            // 1, 2, 3 pick an upgrade while the menu is open
            if (state == GameState.UPGRADE_MENU && pressed) {
                switch (keyCode) {
                    case KeyEvent.VK_1 -> chooseUpgrade(0);
                    case KeyEvent.VK_2 -> chooseUpgrade(1);
                    case KeyEvent.VK_3 -> chooseUpgrade(2);
                }
            }
        }

        private void updateSuper() {
            boolean held = pressedKeys.contains(KeyEvent.VK_SPACE);
            if (stats.current == stats.berry) {
                speedDuringSuper = stats.moveAmount * 2;
            }

            // starts when Space is held with enough charge, ends when released or empty
            if (!isUsingSuper && held && superCharged >= SUPER_MIN_TO_START) {
                isUsingSuper = true;
                superDistanceSincePuddle = 0;
            }

            if (isUsingSuper && (!held || superCharged <= 0)) {
                isUsingSuper = false;
            }

            if (stats.current != stats.berry) return;
            if (!isUsingSuper) return;

            Point mouse = getMousePosition();     // window coordinates, null if the cursor is outside
            if (mouse == null) return;

            double dxsuper = toGameX(mouse.x) - (playerX + PLAYER_SIZE / 2.0);
            double dysuper = toGameY(mouse.y) - (playerY + PLAYER_SIZE / 2.0);
            double distance = Math.hypot(dxsuper, dysuper);
            ramAge++;

            for (Enemy enemy : enemies) {
                if (enemy.isTouchingPlayer(playerX, playerY, PLAYER_SIZE) && stats.superRamActive && canRam(enemy)){
                    enemy.takeDamage(stats.damage + 25);
                    RamLastHitAge.put(enemy, ramAge);
                }
            }

            if (distance < 1) return;             // already on the cursor

            double step = Math.min(speedDuringSuper, distance);   // don't overshoot the cursor
            playerX += dxsuper / distance * step;
            playerY += dysuper / distance * step;
            playerX = Math.max(0, Math.min(playerX, PANEL_WIDTH - PLAYER_SIZE));
            playerY = Math.max(0, Math.min(playerY, PANEL_HEIGHT - PLAYER_SIZE));

            superCharged = Math.max(superCharged - stats.chargeDrainedPerFrame, 0);
        }
        // Applies the chosen upgrade, closes the menu, and sets the next kill requirement
        private void chooseUpgrade(int index) {
            Upgrade chosen = menu.get(index);
            if (chosen == null) return;
            chosen.apply();
            menu.clearHover();
            xpToUpgrade = BASE_XP_TO_UPGRADE + (int) moreXpToNextUpgrade;
            startingXpToUpgrade = BASE_XP_TO_UPGRADE + (int) moreXpToNextUpgrade;
            state = GameState.PLAYING;
            repaint();
        }

        public boolean canRam(Enemy enemy) {
        if (!RamLastHitAge.containsKey(enemy)) {
            return true;
        }
        int ageWhenHit = RamLastHitAge.get(enemy);
        if (ramAge - ageWhenHit >= stats.framesPerHit) {
            return true;
        }
        return false;
    }

        // GAME LOOP

        // Runs once per game step (60 per second): cooldowns, spawning, movement, damage, cleanup, redraw
        private void updateGame() {
            if (state != GameState.PLAYING) return;
        
            frameCount++;
            if (hitCooldown < HIT_COOLDOWN_FRAMES) hitCooldown++;
            if (placeCooldown > 0) placeCooldown--;
            if (healCooldown < HEAL_COOLDOWN_FRAMES) healCooldown++;
            if (hitGainCooldown > 0) hitGainCooldown--;
            if (punch.framesUntilSecondHit > 0) {
                punch.framesUntilSecondHit--;
                if (punch.framesUntilSecondHit <= 0) {
                    if (!punches.isEmpty()) {
                        Punch latest = punches.get(punches.size() - 1);
                        punches.add(new Punch(playerX + PLAYER_SIZE / 2.0, playerY + PLAYER_SIZE / 2.0, latest.speed, latest.radius, latest.damage, latest.age, latest.angle - 2 *(3 * Math.PI) / 18, playerX + PLAYER_SIZE / 2.0, playerY + PLAYER_SIZE / 2.0));
                    }
                }
            }
            if (isUsingSuper && stats.current == stats.berry) {
            theta = (theta + INCREASE_IN_THETA) % 360;
            } else {
                theta = 0;
            }
            for (DeadEnemy deadEnemy : deadEnemies) {
                deadEnemy.tickDuration();
            }
            handleSpawning();
            minibossLimitChanger();
            double startCx = playerX + PLAYER_SIZE / 2.0;
            double startCy = playerY + PLAYER_SIZE / 2.0;
            updateMovement();
            updateSuper();
            for (Bullet bullet : bullets) {
                bullet.moveAway();
                if (stats.homingBulletsActive) {
                    bullet.steerTowards(enemies);
                }
            }
            aura.updateTimers(stats.auraCooldownFrames);
            aura.affectEnemies(enemies, playerX, playerY, PLAYER_SIZE, frameCount, stats.auraSlowMultiplier);
            wave.update(PANEL_WIDTH, PANEL_HEIGHT);
            if (isUsingSuper && stats.current == stats.berry) {
                layTrail(startCx, startCy, playerX + PLAYER_SIZE / 2.0, playerY + PLAYER_SIZE / 2.0);
            }
            BulletSuperForm();
            // Enemies chase the player's center and hurt on contact
            double playerCenterX = playerX + PLAYER_SIZE / 2.0;
            double playerCenterY = playerY + PLAYER_SIZE / 2.0;
            for (Enemy enemy : enemies) {
                enemy.moveToward(playerCenterX, playerCenterY);
                if (enemy.isTouchingPlayer(playerX, playerY, PLAYER_SIZE) && hitCooldown >= HIT_COOLDOWN_FRAMES) {
                    if (stats.thornsActive) {
                        int roll = ThreadLocalRandom.current().nextInt(1,11);
                        enemy.takeDamage((int) (30 + (enemy.getHp() * 0.1)));
                        if (roll > 8) {
                            damagePlayer(0);
                        }
                        else if (roll < 9) {
                            damagePlayer(enemy.getDamage());
                        }
                    }
                    else {
                        damagePlayer(enemy.getDamage());
                    }
                }
                if (enemy.isInRangeOfPlayer(playerX, playerY, PLAYER_SIZE) && enemy instanceof GunnerEnemy) {
                    enemy.bulletHitCooldown++;
                    shootPlayer();
                }
            }

            for (Bullet bullet : gunnerBullets) {
                bullet.moveAway();
                bullet.age++;
                if (bullet.isTouchingPlayer(playerX, playerY, PLAYER_SIZE) && hitCooldown == HIT_COOLDOWN_FRAMES) {
                    int roll = ThreadLocalRandom.current().nextInt(1, 11);
                    if (roll > 8  && stats.thornsActive) {
                        healPlayer(10);
                    }
                    else {
                        damagePlayer(bullet.damage);
                    }
                }
            }

            for (Punch punch : punches) {
                punch.age++;
                punch.moveToMaxRange(playerCenterX, playerCenterY, dx, dy);
                punch.framesSinceLastHit++;
                if (punch.framesSinceLastHit >= stats.framesPerHit)
                    affectEnemiesStruckBy(punch);
            }

            for (Orb orb : orbs) {
                orb.moveToward(playerCenterX, playerCenterY, stats.orbPullRange);
                if (orb.isTouchingPlayer(playerCenterX, playerCenterY, PLAYER_SIZE)) {
                    collectOrb(orb);
                }
            }
            orbs.removeIf(orb -> orb.collected);
            // Puddles age, and pulse damage on a schedule
            for (Puddle puddle : puddles) {
                if (puddle.delay > 0) {
                    puddle.delay--;
                } else {
                    puddle.age++;
                    puddle.framesSinceLastHit++;
                    if (puddle.framesSinceLastHit >= stats.framesPerHit) {
                        affectEnemiesIn(puddle);
                    }
                }
                if (puddle.isTouchingPlayer(playerCenterX, playerCenterY, PLAYER_SIZE)
                        && healCooldown == HEAL_COOLDOWN_FRAMES
                        && puddle.delay == 0
                        && playerHp < stats.playerUpgradedMaxHp) {
                    healPlayer(stats.hpHealed);
                }
            }
            for (Bullet bullet : bullets) {
                bullet.age++;
                affectEnemiesHitBy(bullet);
            }
            // Remove dead enemies and expired puddles, also counts kills for now
            int enemiesBefore = enemies.size();
            for (Enemy enemy : enemies) {
                // checks to see if an enemy isn't in any puddle, then resets its speed to normal
                boolean notInAnyPuddle = puddles.stream().noneMatch(p -> enemy.isInPuddle(p.x, p.y, p.radius));
                if (notInAnyPuddle) {
                    enemy.outOfPuddle();
                }
                // makes the small effect object when an enemy dies. It's for death animation and to track minis
                if (enemy.isDead()) {
                    int deathX = enemy.getPosX();
                    int deathY = enemy.getPosY();
                    int duration = 0;

                    DeadEnemy deadEnemy = new DeadEnemy(deathX, deathY, enemy.getSize(), duration);
                    deadEnemies.add(deadEnemy);
                    if (enemy instanceof Boss) {
                        minibossesAlive--;
                        if (isFirstKill) {
                            firstKillTime = frameCount;
                            isFirstKill = false;
                        }
                    }
                for (int i = 1; i < 2; i++) {
                    Orb orb = new Orb(enemy.getPosX(), enemy.getPosY(), 30, 10, 1, false);
                    orbs.add(orb);
                    }
                }
            }
            enemies.removeIf(Enemy::isDead);
            int kills = enemiesBefore - enemies.size();
            killCount += kills;
            checkMilestoneWave();
            for (Puddle puddle : puddles) {
                if (stats.aftershockActive && !puddle.madeBySuper() && puddle.isExpired()) {
                    int aftershockDamage = puddle.damage;
                    int aftershockRadius = puddle.radius;
                    puddle.radius = (int) (puddle.radius * 1.5);
                    puddle.damage = (int) (puddle.damage * 0.5);
                    affectEnemiesIn(puddle);
                    puddle.radius = aftershockRadius;
                    puddle.damage = aftershockDamage;
                }
            
            for (Bullet bullet : bullets) {
                if (stats.aftershockActive && bullet.isExpired()) {
                    int aftershockDamage = bullet.damage;
                    int aftershockRadius = bullet.radius;
                    bullet.radius = (int) (bullet.radius * 1.5);
                    bullet.damage = (int) (bullet.damage * 0.5);
                    affectEnemiesHitBy(bullet);
                    bullet.radius = aftershockRadius;
                    bullet.damage = aftershockDamage;
                }
            }
            }
            puddles.removeIf(Puddle::isExpired);
            bullets.removeIf(Bullet::isExpired);
            bullets.removeIf(Bullet::isPierceCapped);
            punches.removeIf(Punch::isExpired);
            // punches.removeIf(Punch::fullyTraveled);
            gunnerBullets.removeIf(Bullet::isExpiredGunner);
            deadEnemies.removeIf(DeadEnemy::durationExpired);
            repaint();
        }

        // Called often by the timer; runs as many game steps as real time requires
        private void tick() {
            long now = System.nanoTime();
            accumulatorNanos += now - lastTickNanos;
            lastTickNanos = now;

            int steps = 0;
            while (accumulatorNanos >= STEP_NANOS && steps < MAX_STEPS_PER_TICK) {
                updateGame();
                accumulatorNanos -= STEP_NANOS;
                steps++;
            }
            if (steps == MAX_STEPS_PER_TICK) {
                accumulatorNanos = 0;   // too far behind: drop the backlog instead of racing to catch up
            }
        }

        private boolean isGameOver() {
            return state == GameState.GAME_OVER;
        }

        // PLAYER

        // Moves the player based on held keys, and keeps them on screen
        private void updateMovement() {
            if (state != GameState.PLAYING) return;

            dx = 0;
            dy = 0;
            if (pressedKeys.contains(KeyEvent.VK_W)) dy -= stats.moveAmount;
            if (pressedKeys.contains(KeyEvent.VK_S)) dy += stats.moveAmount;
            if (pressedKeys.contains(KeyEvent.VK_A)) dx -= stats.moveAmount;
            if (pressedKeys.contains(KeyEvent.VK_D)) dx += stats.moveAmount;

            if (dx != 0 && dy != 0) {
                dx *= Math.sqrt(0.5);
                dy *= Math.sqrt(0.5);
            }

            // if (stats.current == stats.thistle) {
            //     if (pressedKeys.contains(KeyEvent.VK_W)) dy -= stats.moveAmount;
            //     if (pressedKeys.contains(KeyEvent.VK_S)) dy += stats.moveAmount;
            //     if (pressedKeys.contains(KeyEvent.VK_A)) dx -= stats.moveAmount;
            //     if (pressedKeys.contains(KeyEvent.VK_D)) dx += stats.moveAmount;
            // }

            if (isUsingSuper && stats.current == stats.berry) {
            dx *= WASD_DURING_SUPER;
            dy *= WASD_DURING_SUPER;
            }

            playerX = Math.max(0, Math.min(playerX + dx, PANEL_WIDTH - PLAYER_SIZE));
            playerY = Math.max(0, Math.min(playerY + dy, PANEL_HEIGHT - PLAYER_SIZE));
        }
        // Collecting an orb gives XP (and healing, if the upgrade is owned)
        private void collectOrb(Orb orb) {
            orb.collected = true;
            xpToUpgrade -= orb.xp;
            moreXpToNextUpgrade += orb.xp / 2.0;
            playerHp = Math.min(playerHp + stats.orbHeal, stats.playerUpgradedMaxHp);
        }

        // Lowers the player's HP and starts the invincibility window
        private void damagePlayer(int amount) {
            playerHp = playerHp - (int) (amount * stats.damageReduction);
            hitCooldown = 0;
            if (playerHp <= 0 && stats.secondWindActive && !secondWindProcced) {
                playerHp = stats.playerMaxHp / 2;
                hitCooldown = -240;
                secondWindProcced = true;
            }
            if (playerHp <= 0) {
                state = GameState.GAME_OVER;
            }
        }

        private void healPlayer(int amount) {
            playerHp = playerHp + amount;
            playerHp = Math.min(playerHp, stats.playerUpgradedMaxHp);
            healCooldown = 0;
        }

        // At the kill milestone: a wave kills every enemy on screen, spawning pauses, and the aura unlocks
        private void checkMilestoneWave() {
            if (aura.isUnlocked() || killCount < AURA_KILL_MILESTONE) return;

            aura.unlock();
            for (Enemy enemy : enemies) {
                enemy.kill();   // they die and are cleaned up (orbs, kills) next frame
            }
            framesUntilSpawn = WAVE_SPAWN_PAUSE_FRAMES;
            wave.start(playerX + PLAYER_SIZE / 2.0, playerY + PLAYER_SIZE / 2.0);
        }

        private void buildUpgrades() {
            allUpgrades.clear();
            allUpgrades.add(new Upgrades.BiggerPuddles(stats));
            allUpgrades.add(new Upgrades.MoveFaster(stats));
            allUpgrades.add(new Upgrades.MoreDamage(stats));
            allUpgrades.add(new Upgrades.MorePlayerHp(stats));
            allUpgrades.add(new Upgrades.LessSuperChargeUsed(stats));
            allUpgrades.add(new Upgrades.RamSuper(stats));
            allUpgrades.add(new Upgrades.HealYourselfMore(stats));
            allUpgrades.add(new Upgrades.Aftershock(stats));
            allUpgrades.add(new Upgrades.Thorns(stats));
            allUpgrades.add(new Upgrades.SecondWind(stats));
            allUpgrades.add(new Upgrades.FasterThrows(stats));
            allUpgrades.add(new Upgrades.LongArm(stats));
            allUpgrades.add(new Upgrades.Magnet(stats));
            allUpgrades.add(new Upgrades.HealingOrbs(stats));
            allUpgrades.add(new Upgrades.AuraMoreOften(stats));
            allUpgrades.add(new Upgrades.AuraSlowsMore(stats));
            allUpgrades.add(new Upgrades.Overheal(stats));
            allUpgrades.add(new Upgrades.PuddleSlows(stats));
            allUpgrades.add(new Upgrades.HomingBullets(stats));
            allUpgrades.add(new Upgrades.TripleShot(stats));
            allUpgrades.add(new Upgrades.MoreBulletPierce(stats));
            allUpgrades.add(new Upgrades.GrowingPuddles(stats));
            allUpgrades.add(new Upgrades.BetterHoming(stats));
        }

        // Puts everything back to its starting values
        private void restartGame() {
            stats.reset();
            speedDuringSuper = stats.moveAmount * 2;
            playerHp = stats.playerMaxHp;
            playerX = PANEL_WIDTH / 2;
            playerY = PANEL_HEIGHT / 2;
            dx = 0;
            dy = 0;
            frameCount = 0;
            framesUntilSpawn = START_SPAWN_GAP;
            hitCooldown = HIT_COOLDOWN_FRAMES;
            placeCooldown = 0;
            healCooldown = HEAL_COOLDOWN_FRAMES;
            killCount = KILL_COUNT_START;
            moreXpToNextUpgrade = 0;
            xpToUpgrade = BASE_XP_TO_UPGRADE;
            startingXpToUpgrade = xpToUpgrade;
            state = GameState.PLAYING;
            superCharged = SUPER_CHARGED_START;
            hits = 0;
            hitGainCooldown = HIT_GAIN_COOLDOWN;
            isUsingSuper = false;
            superDistanceSincePuddle = 0;
            secondWindProcced = false;
            theta = 0;
            minibossesAlive = 0;
            minibossLimit = 1;
            firstKillTime = 0;
            isFirstKill = true;
            whichScreen = 0;
            wave.reset();
            aura.reset();
            buildUpgrades();
            enemies.clear();
            puddles.clear();
            bullets.clear();
            punches.clear();
            gunnerBullets.clear();
            deadEnemies.clear();
            orbs.clear();
            RamLastHitAge.clear();
            ramAge = 0;
            // keep adding stuff that needs to be reset when you die
        }

        // puddles

        // Damages every enemy currently inside the given puddle
        private void affectEnemiesIn(Puddle puddle) {
            for (Enemy enemy : enemies) {
                if (enemy.isInPuddle(puddle.x, puddle.y, puddle.radius)) {
                    enemy.takeDamage(puddle.damage);
                    puddle.framesSinceLastHit = 0;
                    puddle.radius = (int) Math.min(puddle.radius * stats.puddleHitGrowthMultiplier, 180);
                    enemy.setPuddleSpeedMultiplier(stats.puddleSlowMultiplier);
                    hits = hits + 1;
                    if (hitGainCooldown <= 0) {
                        superCharged = Math.min(stats.superChargeMax, superCharged + stats.superChargedPerHit);
                        hitGainCooldown = HIT_GAIN_COOLDOWN;
                    }
                }
            }
        }

        private void affectEnemiesHitBy(Bullet bullet) {
            for (Enemy enemy : enemies) {
                if (bullet.isPierceCapped()) break;
                if ((enemy.hitByBullet(bullet.x, bullet.y, bullet.radius * 2) || (bullet.isExpired() && stats.aftershockActive)) && bullet.canHit(enemy)) {
                    enemy.takeDamage(bullet.damage);
                    bullet.lastHitAge.put(enemy, bullet.age);
                    hits = hits + 1;
                    if (hitGainCooldown <= 0) {
                        superCharged = Math.min(stats.superChargeMax, superCharged + stats.superChargedPerHit);
                        hitGainCooldown = HIT_GAIN_COOLDOWN;
                    }
                }
            }
        }

        private void affectEnemiesStruckBy(Punch punch) {
            for (Enemy enemy : enemies) {
                if (enemy.hitByBullet(punch.x, punch.y, punch.radius)) {
                    enemy.takeDamage(punch.damage);
                    hits = hits + 1;
                    if (hitGainCooldown <= 0) {
                        superCharged = Math.min(stats.superChargeMax, superCharged + stats.superChargedPerHit);
                        hitGainCooldown = HIT_GAIN_COOLDOWN;
                    }
                    punch.framesSinceLastHit = 0;
                }
            }
        }
        // Drops puddles along the path from the old position to the new one, one radius apart
        // This is Berry's super
        private void layTrail(double oldCx, double oldCy, double newCx, double newCy) {
            double traveled = Math.hypot(newCx - oldCx, newCy - oldCy);
            if (traveled == 0) return;
            double dirX = (newCx - oldCx) / traveled;
            double dirY = (newCy - oldCy) / traveled;

            superDistanceSincePuddle += traveled;
            while (superDistanceSincePuddle >= stats.radius) {
                superDistanceSincePuddle -= stats.radius;
                double px = newCx - dirX * superDistanceSincePuddle;
                double py = newCy - dirY * superDistanceSincePuddle;

                Puddle trailPuddle = new Puddle(px, py,
                    (int) (stats.radius * SUPER_PUDDLE_RADIUS_MULTI),
                    (int) (stats.damage * SUPER_PUDDLE_DAMAGE_MULTI),
                    0, 1, stats);                      // delay 1 so the landing hit fires
                trailPuddle.madeBySuper = true;  // mark this puddle as coming from the super
                puddles.add(trailPuddle);
            }
        }

        private void BulletSuperForm() {
        // this is what happens when Next supers.
        // All these if statements are here to make sure the increase only happens once per super.
            if (isUsingSuper && stats.current == stats.rowan) {
                if (stats.moveAmount == (stats.current.MOVE_AMOUNT() + (stats.moveFastersBought * 2))) {
                    stats.moveAmount *= 1.5;
                }
                if (stats.bulletPierce == 3) {
                    stats.bulletPierce = 100 * MAX_ENEMIES;
                }
                if (stats.radius == (stats.current.RADIUS_FIRST() + (stats.biggerPuddlesBought * 10))) {
                    stats.radius *= 3;
                }
                if (stats.bulletSpeed == 12) {
                    stats.bulletSpeed *= 0.5;
                }
                if (stats.damageReduction == 1) {
                    stats.damageReduction = 0.7;
                }
                superCharged = Math.max(superCharged - stats.chargeDrainedPerFrame, 0);
            }
            if (!isUsingSuper && stats.current == stats.rowan) {
                stats.moveAmount = stats.current.MOVE_AMOUNT() + (stats.moveFastersBought * 2);
                stats.bulletPierce = stats.STARTING_BULLET_PIERCE;
                stats.radius = stats.current.RADIUS_FIRST() + (stats.biggerPuddlesBought * 10);
                stats.bulletSpeed = stats.STARTING_BULLET_SPEED;
                stats.damageReduction = stats.STARTING_DAMAGE_REDUCTION;
            }
        }

        public void shootPlayer() {
            for (Enemy enemy : enemies) {
                if (enemy.isInRangeOfPlayer(playerX, playerY, PLAYER_SIZE) && enemy.bulletHitCooldown == 60) {
                    double dx = (playerX + PLAYER_SIZE / 2.0) - (enemy.getPosX() + enemy.getSize() / 2.0);
                    double dy = (playerY + PLAYER_SIZE / 2.0) - (enemy.getPosY() + enemy.getSize() / 2.0);
                    double angle = Math.atan2(dy, dx);
                    Bullet bullet = new Bullet(enemy.getPosX() + enemy.getSize() / 2.0, enemy.getPosY() + enemy.getSize() / 2.0, 6, 20, 25, 0, angle, stats, 1);
                    gunnerBullets.add(bullet);
                    enemy.bulletHitCooldown = 0;
                }
            }
        }

        // enemy spawning

        // Counts down, then spawns a group scaled to the current difficulty
        private void handleSpawning() {
            framesUntilSpawn--;
            if (framesUntilSpawn > 0) return;

            // difficulty goes from 0.0 (start) to 1.0 (after FRAMES_TO_MAX_DIFFICULTY)
            double difficulty = Math.min(frameCount * 2/ (double) FRAMES_TO_MAX_DIFFICULTY, 2.0);
            double scaling = (1.0 + (frameCount / 3600) * 0.15);

            // next spawn comes sooner as difficulty rises
            framesUntilSpawn = (int) (START_SPAWN_GAP - difficulty * (START_SPAWN_GAP - FASTEST_SPAWN_GAP));

            // groups of 1 at first, up to 4 later
            int groupSize = 1 + random.nextInt(1 + (int) (difficulty * 3));

            // base speed rises with difficulty, plus a little randomness per enemy
            double baseSpeed = BASIC_ENEMY_SPEED + difficulty * (MAX_BASIC_ENEMY_SPEED - BASIC_ENEMY_SPEED);

            // a group clusters near one random spot on the edge
            double[] spot = randomEdgePoint();
            for (int i = 0; i < groupSize && enemies.size() < MAX_ENEMIES; i++) {
                double speed = baseSpeed + random.nextDouble();
                double x = spot[0] + random.nextInt(60) - 30;
                double y = spot[1] + random.nextInt(60) - 30;
                double roll = random.nextDouble();
                double gunnerChance = 0.1 + difficulty * 0.1;
                double tankChance = 0.1 + difficulty * 0.2;
                double fastChance = 0.2 + difficulty * 0.1;
                Enemy enemy;
                Boss miniboss;
                if (roll < gunnerChance) {
                    enemy = new GunnerEnemy(x, y, speed,  (int) (BASIC_ENEMY_HP * scaling), (int) (BASIC_ENEMY_DAMAGE * Math.max(scaling, 1)));
                }
                else if (roll < gunnerChance + tankChance) {
                    enemy = new TankEnemy(x, y, speed, (int) (BASIC_ENEMY_HP * scaling), (int) (BASIC_ENEMY_DAMAGE * Math.max(scaling / 1.2, 1)));
                } 
                else if (roll < gunnerChance + tankChance + fastChance) {
                    enemy = new FastEnemy(x, y, speed, (int) (BASIC_ENEMY_HP * Math.max(scaling / 1.2, 1)), (int) (BASIC_ENEMY_DAMAGE * Math.max(scaling, 1)));
                } 
                else {
                    enemy = new Enemy(x, y, speed, (int) (BASIC_ENEMY_HP * Math.max(scaling / 1.2, 1)),
                            BASIC_ENEMY_SIZE, (int) (BASIC_ENEMY_DAMAGE * scaling), BASIC_ENEMY_COLOR, BASIC_ENEMY_OUTLINE_COLOR);
                }
                enemies.add(enemy);
                if (killCount >= FIRST_MINI_SPAWN && minibossesAlive < minibossLimit) {
                    minibossesAlive++;
                    miniboss =  new Boss(x, y, speed, (int) (BASIC_ENEMY_HP * Math.max(scaling, 1)), (int) (BASIC_ENEMY_DAMAGE * Math.max(scaling * 1.1, 1)));
                    enemies.add(miniboss);
                }
            }
        }

        private void minibossLimitChanger() {
            if (!isFirstKill && (frameCount - firstKillTime) % (FRAMES_TO_MAX_DIFFICULTY / 3.0) == 0 && minibossLimit < 4) {
                minibossLimit++;
            }
        }

        // Returns {x, y} for a random point just outside one of the four edges
        private double[] randomEdgePoint() {
            int w = PANEL_WIDTH;
            int h = PANEL_HEIGHT;

            return switch (random.nextInt(4)) {
                case 0 -> new double[] {random.nextInt(w), -40};   // top
                case 1 -> new double[] {random.nextInt(w), h};     // bottom
                case 2 -> new double[] {-40, random.nextInt(h)};   // left
                default -> new double[] {w, random.nextInt(h)};    // right
            };
        }
        // DRAWING

        // Draws everything, back to front: puddles, player, enemies, UI

        private void updateScale() {
            scale = Math.min(getWidth() / (double) PANEL_WIDTH, getHeight() / (double) PANEL_HEIGHT);
            offsetX = (getWidth() - PANEL_WIDTH * scale) / 2.0;
            offsetY = (getHeight() - PANEL_HEIGHT * scale) / 2.0;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            updateScale();
            Graphics2D g2 = (Graphics2D) g;
            g2.translate(offsetX, offsetY);
            g2.scale(scale, scale);
            if (state == GameState.PLAYING) {
                drawPuddles(g);
                drawBullets(g);
                drawPunches(g);
                aura.draw(g, playerX, playerY, PLAYER_SIZE);
                drawOrb(g);
                drawPlayer(g);
                drawSuperRing(g);
                for (Enemy enemy : enemies) {
                    enemy.draw(g);
                }
                for (DeadEnemy deadEnemy : deadEnemies) {
                    deadEnemy.drawDeathAnimation(g);
                }
                drawPlayerHealthBar(g);
                drawXpBar(g);
                drawKillCount(g);
                drawHits(g);
                aura.drawStatus(g);
                wave.draw(g);
            }

            switch (state) {
                case PAUSED -> drawGamePaused(g);
                case UPGRADE_MENU -> menu.draw(g, PANEL_WIDTH, PANEL_HEIGHT);
                case GAME_OVER -> drawGameOver(g);
                case PLAYING -> { } // gameplay was already drawn above
                case GAME_MENU -> drawGameMenu(g);
                case TUTORIAL -> tutorialScreens.get(whichScreen).draw(g, PANEL_WIDTH, PANEL_HEIGHT);
            }
        }

        private void drawPuddles(Graphics g) {
            for (Puddle puddle : puddles) {
                puddle.draw(g, puddleSprite);
            }
        }

        private void drawBullets(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            for (Bullet bullet : bullets) {
                bullet.draw(g, g2, bulletSprite);
            }
            for (Bullet bullet : gunnerBullets) {
                bullet.draw(g, g2, bulletSprite);
            }
        }

        private void drawPunches(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            for (Punch punch : punches) {
                punch.draw(g2, punchSprite);
            }
        }

        private void drawPlayer(Graphics g) {
            BufferedImage playerSprite = loadSprite("images/" + stats.current.name() + ".png");
            if (berrySprite != null) {
                Graphics2D g2 = (Graphics2D) g;
                AffineTransform notSpinning = g2.getTransform();
                g2.rotate(Math.toRadians(theta), playerX + PLAYER_SIZE / 2.0, playerY + PLAYER_SIZE / 2.0);
                if (stats.current == stats.rowan && isUsingSuper) {
                    g.drawImage(nextSuperSprite, (int) playerX - 5, (int) playerY - 5, PLAYER_SIZE + 10, PLAYER_SIZE + 10, null);
                }
                else {
                    g.drawImage(playerSprite, (int) playerX, (int) playerY, PLAYER_SIZE, PLAYER_SIZE, null);
                }
                g2.setTransform(notSpinning);
            } else {
                g.setColor(PLAYER_COLOR);
                g.fillOval((int) playerX, (int) playerY, PLAYER_SIZE, PLAYER_SIZE);
            }
        }

        // private void drawBackground(Graphics g) {

        // }

        private void drawOrb(Graphics g) {
            for (Orb orb : orbs) {
                orb.draw(g);
            }
        }

        // Red bar for missing health, green bar on top for remaining health
        private void drawPlayerHealthBar(Graphics g) {
            int barWidth = PLAYER_SIZE + 20;
            int barLeft = (int) playerX - 10;

            g.setColor(Color.RED);
            g.fillRect(barLeft, (int) playerY - 10, barWidth, 5);

            g.setColor(new Color(60, 180, 75));
            g.fillRect(barLeft, (int) playerY - 10,
                (int) (barWidth * Math.max(playerHp, 0) / (double) stats.playerMaxHp), 5);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 10));
            g.drawString(" " + Math.max(playerHp, 0) + " / " + stats.playerMaxHp, barLeft + 9, (int) playerY - 11);
        }

        // Kill count, kills needed for the next upgrade, and the Enter prompt when one is ready
        private void drawKillCount(Graphics g) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("Kill Count:" + killCount, 6, 30);
            g.drawString("Xp to Upgrade:" + Math.max(xpToUpgrade, 0), 6, 54);

            if (xpToUpgrade <= 0 && state != GameState.UPGRADE_MENU) {
                g.setColor(Color.YELLOW);
                g.drawString("Upgrade ready: press Enter", 6, 78);
            }
        }

        private void drawXpBar(Graphics g) {
            g.setColor(Color.GRAY);
            g.fillRect((int) (PANEL_WIDTH / 2.0 - 250), PANEL_HEIGHT - 104, 500, 44);

            g.setColor(Color.WHITE);
            g.fillRect((int) (PANEL_WIDTH / 2.0 - 246), PANEL_HEIGHT - 99, 490, 33);

            double fraction = 1.0 - Math.max(xpToUpgrade, 0) / (double) startingXpToUpgrade;
            g.setColor(Color.YELLOW);
            g.fillRect((int) (PANEL_WIDTH / 2.0 - 246), PANEL_HEIGHT - 99, (int) (490 * fraction), 33);
        }

        private void drawHits(Graphics g) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("Hits:" + hits, PANEL_WIDTH/2, PANEL_HEIGHT/2 - 100);
        }

        private void drawSuperRing(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int pad = 6;
        int size = PLAYER_SIZE + pad * 2;
        int sweep = (int) (360.0 * superCharged / stats.superChargeMax);

        g2.setColor(Color.YELLOW);
        g2.setStroke(new BasicStroke(4));
        g2.drawArc((int) playerX - pad, (int) playerY - pad, size, size, 90, -sweep);   // clockwise from the top
        g2.setStroke(new BasicStroke(1));   // restore so later drawing isn't thick
        }

        private void drawGameMenu(Graphics g) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 100));
            FontMetrics metrics = g.getFontMetrics();
            int stringOffsetX = metrics.stringWidth("Berry Blast");
            g.drawString("Berry Blast", (PANEL_WIDTH - stringOffsetX)/2, PANEL_HEIGHT / 4);

            g.setColor(Color.GRAY);
            g.fillRect(playButton.x, playButton.y, playButton.width, playButton.height);

            g.setColor(Color.GRAY);
            g.drawRect(playButton.x, playButton.y, playButton.width, playButton.height);

            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 60));
            g.drawString("Play", PANEL_WIDTH / 2 - 40, (int) (PANEL_HEIGHT * 0.75));
        }

        private void drawMyRect(Graphics g, Rectangle rect) {
            g.setColor(Color.WHITE);
            g.fillRect(rect.x, rect.y, rect.width, rect.height); 
        }

        private void drawGamePaused(Graphics g) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            g.drawString("PAUSED", PANEL_WIDTH / 2 - 96, PANEL_HEIGHT / 2);
        }

        private void drawGameOver(Graphics g) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            g.drawString("It's genuinely so over...", PANEL_WIDTH / 2 - 200, PANEL_HEIGHT / 2);
        }

        static void drawTutorialOne(Graphics g, int panelWidth, int panelHeight) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            FontMetrics metrics = g.getFontMetrics();
            int offsetX = metrics.stringWidth("Hey, this is Berry Blast, a roguelike that hopefully is a unique twist on the status quo for the genre.");
            g.drawString("Hey, this is Berry Blast, a roguelike that hopefully is a unique twist on the status quo for the genre.", (panelWidth - offsetX)/2, panelHeight/2);
        }
        static void drawTutorialTwo(Graphics g, int panelWidth, int panelHeight) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            FontMetrics metrics = g.getFontMetrics();
            int offsetX = metrics.stringWidth("Long story short, WASD to move, space to dash towards your cursor when that yellow circle around you is charged, and click to place puddles/bullets.");
            g.drawString("Long story short, WASD to move, space to dash towards your cursor when that yellow circle around you is charged, and click to place puddles.", (panelWidth - offsetX)/2, panelHeight/2);
        }
        static void drawTutorialThree(Graphics g, int panelWidth, int panelHeight) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            FontMetrics metrics = g.getFontMetrics();
            int offsetX = metrics.stringWidth("XP drops from killing enemies. When you have enough, you can upgrade by clicking Enter and choosing an option. P to pause and R to restart if you die.");
            g.drawString("XP drops from killing enemies. When you have enough, you can upgrade by clicking Enter and choosing an option. P to pause and R to restart if you die.", (panelWidth - offsetX)/2, panelHeight/2);
        }
        static void drawTutorialFour(Graphics g, int panelWidth, int panelHeight) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            FontMetrics metrics = g.getFontMetrics();
            int offsetX = metrics.stringWidth("You can choose between 2 characters available on the next screen. Those are the basics, but how you'll actually play is up to you. Good luck and have fun!");
            g.drawString("You can choose between 2 characters available on the next screen. Those are the basics, but how you'll actually play is up to you. Good luck and have fun!", (panelWidth - offsetX)/2, panelHeight/2);
        }
        static void drawTutorialFive(Graphics g, int panelWidth, int panelHeight) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            FontMetrics metrics = g.getFontMetrics();
            int offsetX = metrics.stringWidth("Now, choose which character you want. The basic idea is that Berry is better for splash and Next for damage(rowan is much stronger right now, sorry).");
            g.drawString("Now, choose which character you want. The basic idea is that Berry is better for splash and Rowan for damage(rowan is much stronger right now, sorry).", (panelWidth - offsetX)/2, panelHeight*3/4);
            g.setColor(Color.GRAY);
            g.fillRect(selectBerry.x, selectBerry.y, selectBerry.width, selectBerry.height);
            g.drawImage(berrySprite, selectBerry.x, selectBerry.y + (selectBerry.height / 8), selectBerry.width, selectBerry.height* 3 / 4, null);
            g.fillRect(selectRowan.x, selectRowan.y, selectBerry.width, selectBerry.height);
            g.drawImage(nextSprite, selectRowan.x, selectRowan.y + (selectRowan.height / 8), selectBerry.width, selectBerry.height * 3 / 4, null);
        }
    }
}