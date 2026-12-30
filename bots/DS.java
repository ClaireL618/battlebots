package bots;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.util.Random;

/**
 * PhantomBot - A stealthy, unpredictable BattleBot that uses hit-and-run tactics,
 * psychological warfare, and adaptive behavior to confuse and eliminate opponents.
 * 
 * Strategy:
 * - Primary: Hit-and-run attacks with rapid repositioning
 * - Secondary: Psychological warfare through unpredictable movement
 * - Tertiary: Defensive clustering and opportunistic targeting
 * 
 * Key Features:
 * 1. Unpredictable zig-zag movement patterns
 * 2. Hit-and-run attack sequences
 * 3. Defensive clustering with dead bots for cover
 * 4. Message-based psychological warfare
 * 5. State-based behavior switching
 * 6. Efficient threat assessment with minimal CPU usage
 */
public class DS extends Bot {
    
    private Image[] images;
    private BotHelper helper;
    private Random random;
    private int behaviorState; // 0=Stealth, 1=Attack, 2=Evade, 3=Confuse
    private int stateTimer;
    private int lastDirection;
    private int messageCooldown;
    private String[] taunts = {
        "You can't hit what you can't predict!",
        "I'm everywhere and nowhere!",
        "Your patterns are predictable!",
        "Try harder!",
        "Ghost mode activated!",
        "You're seeing ghosts!"
    };
    
    public DS() {
        helper = new BotHelper();
        random = new Random();
        behaviorState = 0; // Start in stealth mode
        stateTimer = 0;
        lastDirection = BattleBotArena.STAY;
        messageCooldown = 0;
    }
    
    @Override
    public void newRound() {
        // Reset to stealth mode at round start
        behaviorState = 0;
        stateTimer = random.nextInt(50) + 30; // Random state duration
        messageCooldown = 0;
    }
    
    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        // Update state timer and possibly change behavior
        stateTimer--;
        if (stateTimer <= 0) {
            changeBehavior(me, liveBots, bullets);
        }
        
        messageCooldown = Math.max(0, messageCooldown - 1);
        
        // Clean arrays
        Bullet[] cleanBullets = helper.cleanArray(bullets);
        BotInfo[] cleanLiveBots = cleanBotArray(liveBots, me);
        
        // Execute behavior-based strategy
        switch (behaviorState) {
            case 0: // STEALTH - Avoid detection, gather information
                return stealthBehavior(me, cleanLiveBots, cleanBullets, deadBots, shotOK);
            case 1: // ATTACK - Hunt vulnerable targets
                return attackBehavior(me, cleanLiveBots, cleanBullets, shotOK);
            case 2: // EVADE - Emergency dodging and survival
                return evadeBehavior(me, cleanLiveBots, cleanBullets, deadBots);
            case 3: // CONFUSE - Unpredictable movement to break targeting
                return confuseBehavior(me, cleanLiveBots, cleanBullets, shotOK);
            default:
                return stealthBehavior(me, cleanLiveBots, cleanBullets, deadBots, shotOK);
        }
    }
    
    /**
     * STEALTH BEHAVIOR: Stay hidden, use cover, gather intelligence
     */
    private int stealthBehavior(BotInfo me, BotInfo[] liveBots, Bullet[] bullets, BotInfo[] deadBots, boolean shotOK) {
        // Priority 1: Avoid bullets at all costs
        if (bullets != null && bullets.length > 0) {
            int dodgeMove = advancedDodge(me, bullets);
            if (dodgeMove != BattleBotArena.STAY) {
                return dodgeMove;
            }
        }
        
        // Priority 2: Find and use cover (dead bots)
        if (deadBots != null && deadBots.length > 0) {
            int coverMove = moveToCover(me, deadBots, liveBots);
            if (coverMove != BattleBotArena.STAY) {
                return coverMove;
            }
        }
        
        // Priority 3: Stay in shadow zones (less traveled areas)
        int shadowMove = moveToShadowZone(me, liveBots);
        if (shadowMove != BattleBotArena.STAY) {
            return shadowMove;
        }
        
        // Priority 4: Occasional opportunistic shot if very safe
        if (shotOK && isPositionSafe(me) && liveBots != null && liveBots.length > 0) {
            BotInfo easiestTarget = findEasiestTarget(me, liveBots);
            if (easiestTarget != null && helper.calcDistance(me.getX(), me.getY(), 
                    easiestTarget.getX(), easiestTarget.getY()) < 150) {
                return getAimDirection(me, easiestTarget);
            }
        }
        
        // Default: Slow, unpredictable patrol
        return unpredictablePatrol(me);
    }
    
    /**
     * ATTACK BEHAVIOR: Hunt vulnerable targets with hit-and-run tactics
     */
    private int attackBehavior(BotInfo me, BotInfo[] liveBots, Bullet[] bullets, boolean shotOK) {
        // Priority 1: Quick dodge if under fire
        if (bullets != null && bullets.length > 2) {
            int dodgeMove = quickDodge(me, bullets);
            if (dodgeMove != BattleBotArena.STAY) {
                return dodgeMove;
            }
        }
        
        // Priority 2: Identify and engage vulnerable targets
        if (liveBots != null && liveBots.length > 0 && shotOK) {
            BotInfo target = findVulnerableTarget(me, liveBots);
            if (target != null) {
                // Hit-and-run: Fire then immediately move
                if (random.nextInt(100) < 70) { // 70% chance to shoot
                    return getAimDirection(me, target);
                } else {
                    // Move to better position
                    return flankTarget(me, target);
                }
            }
        }
        
        // Priority 3: Aggressive positioning
        if (liveBots != null && liveBots.length > 0) {
            BotInfo closest = helper.findClosest(me, liveBots);
            if (closest != null) {
                return approachTarget(me, closest);
            }
        }
        
        // Default: Search pattern
        return searchPattern(me);
    }
    
    /**
     * EVADE BEHAVIOR: Emergency survival mode
     */
    private int evadeBehavior(BotInfo me, BotInfo[] liveBots, Bullet[] bullets, BotInfo[] deadBots) {
        // Priority 1: Maximum priority dodging
        if (bullets != null) {
            int panicDodge = panicDodge(me, bullets);
            if (panicDodge != BattleBotArena.STAY) {
                return panicDodge;
            }
        }
        
        // Priority 2: Get to safest area
        int safeMove = moveToSafestZone(me, liveBots, deadBots);
        if (safeMove != BattleBotArena.STAY) {
            return safeMove;
        }
        
        // Priority 3: Use dead bots as shields
        if (deadBots != null && deadBots.length > 0) {
            int shieldMove = useAsShield(me, deadBots);
            if (shieldMove != BattleBotArena.STAY) {
                return shieldMove;
            }
        }
        
        // Last resort: Random evasive movement
        return randomEvasiveMove(me);
    }
    
    /**
     * CONFUSE BEHAVIOR: Unpredictable movements to break enemy targeting
     */
    private int confuseBehavior(BotInfo me, BotInfo[] liveBots, Bullet[] bullets, boolean shotOK) {
        // Priority 1: Zig-zag movement pattern
        int zigZagMove = zigZagMovement(me);
        if (zigZagMove != BattleBotArena.STAY) {
            return zigZagMove;
        }
        
        // Priority 2: Occasional random shot to pressure opponents
        if (shotOK && liveBots != null && liveBots.length > 0 && random.nextInt(100) < 20) {
            BotInfo randomTarget = liveBots[random.nextInt(liveBots.length)];
            if (randomTarget != null) {
                return getAimDirection(me, randomTarget);
            }
        }
        
        // Priority 3: Send taunting message occasionally
        if (messageCooldown == 0 && random.nextInt(100) < 5) {
            messageCooldown = 30;
            return BattleBotArena.SEND_MESSAGE;
        }
        
        return zigZagMove;
    }
    
    /**
     * Change behavior based on current situation
     */
    private void changeBehavior(BotInfo me, BotInfo[] liveBots, Bullet[] bullets) {
        int bulletCount = bullets != null ? bullets.length : 0;
        int botCount = liveBots != null ? liveBots.length : 0;
        
        // Calculate threat level
        double threatLevel = calculateThreatLevel(me, liveBots, bullets);
        
        if (threatLevel > 0.7) {
            behaviorState = 2; // EVADE - High threat
            stateTimer = random.nextInt(30) + 20;
        } else if (threatLevel < 0.3 && botCount > 0) {
            behaviorState = 1; // ATTACK - Low threat, targets available
            stateTimer = random.nextInt(40) + 30;
        } else if (random.nextInt(100) < 30) {
            behaviorState = 3; // CONFUSE - Random confusion
            stateTimer = random.nextInt(25) + 15;
        } else {
            behaviorState = 0; // STEALTH - Default
            stateTimer = random.nextInt(50) + 40;
        }
    }
    
    /**
     * Calculate current threat level (0-1)
     */
    private double calculateThreatLevel(BotInfo me, BotInfo[] liveBots, Bullet[] bullets) {
        double threat = 0;
        
        // Bullet proximity threat
        if (bullets != null) {
            for (Bullet bullet : bullets) {
                if (bullet != null) {
                    double dist = helper.calcDistance(me.getX(), me.getY(), bullet.getX(), bullet.getY());
                    if (dist < 100) threat += 0.3;
                    if (dist < 50) threat += 0.4;
                }
            }
        }
        
        // Bot proximity threat
        if (liveBots != null) {
            int closeBots = 0;
            for (BotInfo bot : liveBots) {
                if (bot != null) {
                    double dist = helper.calcDistance(me.getX(), me.getY(), bot.getX(), bot.getY());
                    if (dist < 80) closeBots++;
                }
            }
            threat += closeBots * 0.2;
        }
        
        return Math.min(1.0, threat);
    }
    
    /**
     * Advanced dodging with prediction
     */
    private int advancedDodge(BotInfo me, Bullet[] bullets) {
        for (Bullet bullet : bullets) {
            if (bullet != null && helper.calcDistance(me.getX(), me.getY(), bullet.getX(), bullet.getY()) < 80) {
                // Calculate dodge direction perpendicular to bullet path
                double bulletAngle = Math.atan2(bullet.getYSpeed(), bullet.getXSpeed());
                double dodgeAngle = bulletAngle + (random.nextBoolean() ? Math.PI/2 : -Math.PI/2);
                
                double newX = me.getX() + Math.cos(dodgeAngle) * BattleBotArena.BOT_SPEED * 2;
                double newY = me.getY() + Math.sin(dodgeAngle) * BattleBotArena.BOT_SPEED * 2;
                
                if (isPositionSafe(newX, newY)) {
                    return getMoveDirection(me.getX(), me.getY(), newX, newY);
                }
            }
        }
        return BattleBotArena.STAY;
    }
    
    /**
     * Quick emergency dodging
     */
    private int quickDodge(BotInfo me, Bullet[] bullets) {
        // Simple direction away from closest bullet
        Bullet closest = helper.findClosest(me, bullets);
        if (closest != null && helper.calcDistance(me.getX(), me.getY(), closest.getX(), closest.getY()) < 60) {
            double dx = me.getX() - closest.getX();
            double dy = me.getY() - closest.getY();
            
            if (Math.abs(dx) > Math.abs(dy)) {
                return dx > 0 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
            } else {
                return dy > 0 ? BattleBotArena.DOWN : BattleBotArena.UP;
            }
        }
        return BattleBotArena.STAY;
    }
    
    /**
     * Panic dodging - maximum evasion
     */
    private int panicDodge(BotInfo me, Bullet[] bullets) {
        // Move directly away from the center of bullet mass
        double avgX = 0, avgY = 0;
        int count = 0;
        
        for (Bullet bullet : bullets) {
            if (bullet != null && helper.calcDistance(me.getX(), me.getY(), bullet.getX(), bullet.getY()) < 120) {
                avgX += bullet.getX();
                avgY += bullet.getY();
                count++;
            }
        }
        
        if (count > 0) {
            avgX /= count;
            avgY /= count;
            return getMoveDirection(me.getX(), me.getY(), avgX, avgY, true); // Move away
        }
        
        return randomEvasiveMove(me);
    }
    
    /**
     * Find vulnerable targets (isolated, not moving much, etc.)
     */
    private BotInfo findVulnerableTarget(BotInfo me, BotInfo[] liveBots) {
        BotInfo bestTarget = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        
        for (BotInfo target : liveBots) {
            if (target != null) {
                double score = 0;
                
                // Isolation score (prefer isolated targets)
                int nearbyAllies = countNearbyBots(target, liveBots, 100);
                score -= nearbyAllies * 20;
                
                // Distance score (prefer medium range)
                double distance = helper.calcDistance(me.getX(), me.getY(), target.getX(), target.getY());
                if (distance > 60 && distance < 200) {
                    score += 50 - Math.abs(distance - 130); // Prefer ~130 distance
                }
                
                // Movement pattern (prefer predictable/slow targets)
                if (target.getLastMove() == BattleBotArena.STAY) {
                    score += 15;
                }
                
                if (score > bestScore) {
                    bestScore = score;
                    bestTarget = target;
                }
            }
        }
        
        return bestTarget;
    }
    
    /**
     * Find easiest target (closest, least threatening)
     */
    private BotInfo findEasiestTarget(BotInfo me, BotInfo[] liveBots) {
        BotInfo easiest = null;
        double bestEase = Double.NEGATIVE_INFINITY;
        
        for (BotInfo target : liveBots) {
            if (target != null) {
                double ease = 0;
                double distance = helper.calcDistance(me.getX(), me.getY(), target.getX(), target.getY());
                
                // Prefer farther targets (safer)
                ease += distance * 0.5;
                
                // Prefer targets with fewer kills (less experienced)
                ease -= target.getNumKills() * 10;
                
                // Prefer targets that aren't moving
                if (target.getLastMove() == BattleBotArena.STAY) {
                    ease += 20;
                }
                
                if (ease > bestEase) {
                    bestEase = ease;
                    easiest = target;
                }
            }
        }
        
        return easiest;
    }
    
    /**
     * Count bots near a position
     */
    private int countNearbyBots(BotInfo reference, BotInfo[] bots, double radius) {
        int count = 0;
        for (BotInfo bot : bots) {
            if (bot != null && bot != reference && 
                helper.calcDistance(reference.getX(), reference.getY(), bot.getX(), bot.getY()) < radius) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Movement methods for different behaviors
     */
    private int moveToCover(BotInfo me, BotInfo[] deadBots, BotInfo[] liveBots) {
        BotInfo bestCover = null;
        double bestCoverScore = Double.NEGATIVE_INFINITY;
        
        for (BotInfo cover : deadBots) {
            if (cover != null) {
                double score = 0;
                double distance = helper.calcDistance(me.getX(), me.getY(), cover.getX(), cover.getY());
                
                // Prefer closer cover
                score -= distance * 0.3;
                
                // Prefer cover that blocks line of sight to enemies
                if (liveBots != null) {
                    for (BotInfo enemy : liveBots) {
                        if (enemy != null) {
                            double coverAngle = Math.atan2(cover.getY() - me.getY(), cover.getX() - me.getX());
                            double enemyAngle = Math.atan2(enemy.getY() - me.getY(), enemy.getX() - me.getX());
                            double angleDiff = Math.abs(coverAngle - enemyAngle);
                            if (angleDiff < Math.PI/4) { // Cover is between me and enemy
                                score += 30;
                            }
                        }
                    }
                }
                
                if (score > bestCoverScore) {
                    bestCoverScore = score;
                    bestCover = cover;
                }
            }
        }
        
        if (bestCover != null && bestCoverScore > 10) {
            return getMoveDirection(me.getX(), me.getY(), bestCover.getX(), bestCover.getY());
        }
        
        return BattleBotArena.STAY;
    }
    
    private int moveToShadowZone(BotInfo me, BotInfo[] liveBots) {
        // Move to least populated quadrant
        int[] quadrantCount = new int[4];
        double centerX = BattleBotArena.RIGHT_EDGE / 2;
        double centerY = BattleBotArena.BOTTOM_EDGE / 2;
        
        if (liveBots != null) {
            for (BotInfo bot : liveBots) {
                if (bot != null) {
                    int quadrant = (bot.getX() < centerX ? 0 : 1) + (bot.getY() < centerY ? 0 : 2);
                    quadrantCount[quadrant]++;
                }
            }
        }
        
        int leastPopulated = 0;
        for (int i = 1; i < 4; i++) {
            if (quadrantCount[i] < quadrantCount[leastPopulated]) {
                leastPopulated = i;
            }
        }
        
        double targetX = leastPopulated % 2 == 0 ? centerX * 0.3 : centerX * 1.7;
        double targetY = leastPopulated < 2 ? centerY * 0.3 : centerY * 1.7;
        
        return getMoveDirection(me.getX(), me.getY(), targetX, targetY);
    }
    
    private int moveToSafestZone(BotInfo me, BotInfo[] liveBots, BotInfo[] deadBots) {
        // Simple: move toward center but avoid clusters
        double centerX = BattleBotArena.RIGHT_EDGE / 2;
        double centerY = BattleBotArena.BOTTOM_EDGE / 2;
        
        // Check if center is safe
        int centerBots = countNearbyBotsPosition(centerX, centerY, liveBots, 100);
        if (centerBots <= 1) {
            return getMoveDirection(me.getX(), me.getY(), centerX, centerY);
        }
        
        // Otherwise find safe corner
        double[] corners = {
            Bot.RADIUS * 2, Bot.RADIUS * 2,
            BattleBotArena.RIGHT_EDGE - Bot.RADIUS * 2, Bot.RADIUS * 2,
            Bot.RADIUS * 2, BattleBotArena.BOTTOM_EDGE - Bot.RADIUS * 2,
            BattleBotArena.RIGHT_EDGE - Bot.RADIUS * 2, BattleBotArena.BOTTOM_EDGE - Bot.RADIUS * 2
        };
        
        int safestCorner = 0;
        int minBots = Integer.MAX_VALUE;
        
        for (int i = 0; i < 4; i++) {
            int botsNear = countNearbyBotsPosition(corners[i*2], corners[i*2+1], liveBots, 120);
            if (botsNear < minBots) {
                minBots = botsNear;
                safestCorner = i;
            }
        }
        
        return getMoveDirection(me.getX(), me.getY(), corners[safestCorner*2], corners[safestCorner*2+1]);
    }
    
    private int unpredictablePatrol(BotInfo me) {
        // Random but biased toward edges and less traveled areas
        if (random.nextInt(100) < 30) {
            lastDirection = random.nextInt(4) + 1; // 1-4 for directions
        }
        
        // Occasionally change to completely random
        if (random.nextInt(100) < 10) {
            return random.nextInt(5) + 1; // Random direction including stay
        }
        
        return lastDirection;
    }
    
    private int zigZagMovement(BotInfo me) {
        // Pattern: 2 moves in one direction, then perpendicular
        if (stateTimer % 4 < 2) {
            return (lastDirection % 2 == 0) ? BattleBotArena.LEFT : BattleBotArena.RIGHT;
        } else {
            return (lastDirection % 2 == 0) ? BattleBotArena.UP : BattleBotArena.DOWN;
        }
    }
    
    private int randomEvasiveMove(BotInfo me) {
        int move;
        do {
            move = random.nextInt(4) + 1; // 1-4 for directions
        } while (!isMoveSafe(me, move));
        return move;
    }
    
    private int flankTarget(BotInfo me, BotInfo target) {
        // Move to side of target
        double flankX = target.getX() + (random.nextBoolean() ? 80 : -80);
        double flankY = target.getY() + (random.nextBoolean() ? 80 : -80);
        
        // Keep within bounds
        flankX = Math.max(Bot.RADIUS * 2, Math.min(BattleBotArena.RIGHT_EDGE - Bot.RADIUS * 2, flankX));
        flankY = Math.max(Bot.RADIUS * 2, Math.min(BattleBotArena.BOTTOM_EDGE - Bot.RADIUS * 2, flankY));
        
        return getMoveDirection(me.getX(), me.getY(), flankX, flankY);
    }
    
    private int approachTarget(BotInfo me, BotInfo target) {
        double distance = helper.calcDistance(me.getX(), me.getY(), target.getX(), target.getY());
        if (distance > 100) {
            return getMoveDirection(me.getX(), me.getY(), target.getX(), target.getY());
        }
        return BattleBotArena.STAY;
    }
    
    private int searchPattern(BotInfo me) {
        // Spiral search pattern from current position
        double angle = (stateTimer * 0.1) % (2 * Math.PI);
        double searchX = me.getX() + Math.cos(angle) * 50;
        double searchY = me.getY() + Math.sin(angle) * 50;
        
        // Keep within bounds
        searchX = Math.max(Bot.RADIUS * 2, Math.min(BattleBotArena.RIGHT_EDGE - Bot.RADIUS * 2, searchX));
        searchY = Math.max(Bot.RADIUS * 2, Math.min(BattleBotArena.BOTTOM_EDGE - Bot.RADIUS * 2, searchY));
        
        return getMoveDirection(me.getX(), me.getY(), searchX, searchY);
    }
    
    private int useAsShield(BotInfo me, BotInfo[] deadBots) {
        // Find closest dead bot and hide behind it relative to nearest live bot
        BotInfo closestDead = helper.findClosest(me, deadBots);
        if (closestDead != null) {
            return getMoveDirection(me.getX(), me.getY(), closestDead.getX(), closestDead.getY());
        }
        return BattleBotArena.STAY;
    }
    
    /**
     * Utility methods
     */
    private int getAimDirection(BotInfo me, BotInfo target) {
        double dx = target.getX() - me.getX();
        double dy = target.getY() - me.getY();
        
        if (Math.abs(dx) > Math.abs(dy)) {
            return dx > 0 ? BattleBotArena.FIRERIGHT : BattleBotArena.FIRELEFT;
        } else {
            return dy > 0 ? BattleBotArena.FIREDOWN : BattleBotArena.FIREUP;
        }
    }
    
    private int getMoveDirection(double fromX, double fromY, double toX, double toY) {
        return getMoveDirection(fromX, fromY, toX, toY, false);
    }
    
    private int getMoveDirection(double fromX, double fromY, double toX, double toY, boolean away) {
        double dx = toX - fromX;
        double dy = toY - fromY;
        
        if (away) {
            dx = -dx;
            dy = -dy;
        }
        
        double absDx = Math.abs(dx);
        double absDy = Math.abs(dy);
        
        if (absDx > absDy) {
            return dx > 0 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
        } else {
            return dy > 0 ? BattleBotArena.DOWN : BattleBotArena.UP;
        }
    }
    
    private boolean isPositionSafe(BotInfo me) {
        return isPositionSafe(me.getX(), me.getY());
    }
    
    private boolean isPositionSafe(double x, double y) {
        return x >= BattleBotArena.LEFT_EDGE && 
               x <= BattleBotArena.RIGHT_EDGE - Bot.RADIUS * 2 &&
               y >= BattleBotArena.TOP_EDGE && 
               y <= BattleBotArena.BOTTOM_EDGE - Bot.RADIUS * 2;
    }
    
    private boolean isMoveSafe(BotInfo me, int move) {
        double newX = me.getX();
        double newY = me.getY();
        
        switch (move) {
            case BattleBotArena.LEFT: newX -= BattleBotArena.BOT_SPEED; break;
            case BattleBotArena.RIGHT: newX += BattleBotArena.BOT_SPEED; break;
            case BattleBotArena.UP: newY -= BattleBotArena.BOT_SPEED; break;
            case BattleBotArena.DOWN: newY += BattleBotArena.BOT_SPEED; break;
        }
        
        return isPositionSafe(newX, newY);
    }
    
    private int countNearbyBotsPosition(double x, double y, BotInfo[] bots, double radius) {
        int count = 0;
        for (BotInfo bot : bots) {
            if (bot != null && helper.calcDistance(x, y, bot.getX(), bot.getY()) < radius) {
                count++;
            }
        }
        return count;
    }
    
    private BotInfo[] cleanBotArray(BotInfo[] bots, BotInfo me) {
        if (bots == null) return null;
        
        int count = 0;
        for (BotInfo bot : bots) {
            if (bot != null && bot != me) count++;
        }
        
        if (count == 0) return null;
        
        BotInfo[] clean = new BotInfo[count];
        int index = 0;
        for (BotInfo bot : bots) {
            if (bot != null && bot != me) {
                clean[index++] = bot;
            }
        }
        return clean;
    }
    
    @Override
    public void draw(Graphics g, int x, int y) {
        // Draw a ghost-like appearance that changes with behavior state
        Color baseColor;
        switch (behaviorState) {
            case 0: baseColor = new Color(100, 100, 200, 150); break; // Stealth - blue
            case 1: baseColor = new Color(200, 100, 100, 200); break; // Attack - red
            case 2: baseColor = new Color(200, 200, 100, 180); break; // Evade - yellow
            case 3: baseColor = new Color(150, 100, 200, 160); break; // Confuse - purple
            default: baseColor = new Color(100, 100, 200, 150); break;
        }
        
        g.setColor(baseColor);
        g.fillOval(x, y, Bot.RADIUS * 2, Bot.RADIUS * 2);
        
        // Eyes that follow movement
        g.setColor(Color.WHITE);
        g.fillOval(x + 4, y + 4, 6, 6);
        g.fillOval(x + Bot.RADIUS * 2 - 10, y + 4, 6, 6);
        
        g.setColor(Color.BLACK);
        g.fillOval(x + 5, y + 5, 4, 4);
        g.fillOval(x + Bot.RADIUS * 2 - 9, y + 5, 4, 4);
        
        // Wavy bottom for ghost effect
        int[] xPoints = {x, x + Bot.RADIUS, x + Bot.RADIUS * 2};
        int[] yPoints = {y + Bot.RADIUS, y + Bot.RADIUS * 2 - 2, y + Bot.RADIUS};
        g.fillPolygon(xPoints, yPoints, 3);
    }
    
    @Override
    public String getName() {
        return "PhantomBot";
    }
    
    @Override
    public String getTeamName() {
        return "Phantoms";
    }
    
    @Override
    public String outgoingMessage() {
        return taunts[random.nextInt(taunts.length)];
    }
    
    @Override
    public void incomingMessage(int botNum, String msg) {
        // Ignore most messages to save CPU, but track frequent senders
    }
    
    @Override
    public String[] imageNames() {
        return new String[] {"phantom.png"};
    }
    
    @Override
    public void loadedImages(Image[] images) {
        this.images = images;
    }
}