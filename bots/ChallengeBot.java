package bots;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;
import java.awt.*;

public class ChallengeBot extends Bot {
    private Image[] loadedImgs = null;

    // Helper instance
    private static final BotHelper helper = new BotHelper();

    // Bot constants
    //private static final double BULLET_SPEED = BattleBotArena.BULLET_SPEED;
    private static final double THREAT_RANGE = 35.0;

    private final int shotCooldown = 10;
    private int shotCooldownCounter = 0;


    @Override
    public String getName() {
        return "Final Boss";
    }

    @Override
    public String getTeamName() {
        return "";
    }

    @Override
    public String[] imageNames() {
        return new String[]{"MatthewBot.png"};
    }

    @Override
    public void loadedImages(Image[] images) {
        this.loadedImgs = images;
    }

    @Override
    public void newRound() {
        shotCooldownCounter = 0;
    }

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        shotCooldownCounter--;
        
        // Handle null arrays (prevent bugging)
        if (liveBots == null) liveBots = new BotInfo[0];
        //if (deadBots == null) deadBots = new BotInfo[0];
        if (bullets == null) bullets = new Bullet[0];

        // Center coordinates
        double myCenterX = me.getX() + RADIUS;
        double myCenterY = me.getY() + RADIUS;

        int move = BattleBotArena.STAY;

        // Clean bullets array
        bullets = helper.cleanArray(bullets);
        // Bullet threat detection and evasion
        if (bullets != null) {
            for (Bullet b : bullets) {
                if (b == null) continue; 

                // Bullet variables
                double bx = b.getX();
                double by = b.getY();
                double vx = b.getXSpeed();
                double vy = b.getYSpeed();

                // Relative x, y distances
                double relX = bx - myCenterX; 
                double relY = by - myCenterY; 

                // Dodging in y-direction
                if (Math.abs(relY) <= RADIUS + 3 && Math.abs(relX) <= THREAT_RANGE && Math.abs(vx) > 0) {
                    boolean movingTowardX = (relX > 0 && vx < 0) || (relX < 0 && vx > 0);
                    if (movingTowardX) {
                        return (relY < 0) ? BattleBotArena.DOWN : BattleBotArena.UP;
                    }
                }

                // Dodging in the x-direction
                if (Math.abs(relX) <= RADIUS + 3 && Math.abs(relY) <= THREAT_RANGE && Math.abs(vy) > 0) {
                    boolean movingTowardY = (relY > 0 && vy < 0) || (relY < 0 && vy > 0);
                    if (movingTowardY) {
                        return (relX < 0) ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
                    
                    }
                }
            }
        }

        // Clean liveBots array
        // ArrayList<BotInfo> aliveList = new ArrayList<>();
        // for (BotInfo bot : liveBots) {
        //     if (bot != null && !bot.isDead() && bot != me) aliveList.add(bot);
        // }
        // liveBots = aliveList.toArray(new BotInfo[0]);

        double SAFETY_RANGE = liveBots.length <= 3 ? 40 : 75; 
        double FIRE_RANGE = SAFETY_RANGE + 40;

        // Targeting and movement towards nearest bot
        if (liveBots.length > 0) {
            BotInfo nearestBot = helper.findClosest(me, liveBots);
            
            double nx = nearestBot.getX() + RADIUS;
            double ny = nearestBot.getY() + RADIUS;
            double dist = Math.hypot(myCenterX - nx, myCenterY - ny);

            if (shotOK && dist < FIRE_RANGE && shotCooldownCounter <= 0) {
                shotCooldownCounter = shotCooldown;


                double dx = nx - myCenterX;
                double dy = ny - myCenterY;

                if (Math.abs(dx) > Math.abs(dy)) {
                    return dx > 0 ? BattleBotArena.FIRERIGHT : BattleBotArena.FIRELEFT;
                } else {
                    return dy > 0 ? BattleBotArena.FIREDOWN : BattleBotArena.FIREUP;
                }
            }

            int dx = (int)Math.round(nx - myCenterX);
            int dy = (int)Math.round(ny - myCenterY);

            if (dist < SAFETY_RANGE) {
                dx = -dx;
                dy = -dy;
            } 

            if (dx != 0 || dy != 0) {
                if (Math.abs(dx) > Math.abs(dy))
                    move = dx > 0 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
                else
                    move = dy > 0 ? BattleBotArena.DOWN : BattleBotArena.UP;
            }
        }
        // Dead-body avoidance
        // double deadThreshold = RADIUS * 2 + 15;
        
        // for (BotInfo d : deadBots) {
        //     if (d == null) continue;
        //     double dbCx = d.getX() + RADIUS;
        //     double dbCy = d.getY() + RADIUS;

        //     if ((dbCx - myCenterX) > 0 && move == BattleBotArena.RIGHT && Math.abs(dbCy - myCenterY) < deadThreshold && Math.abs(dbCx - myCenterX) < deadThreshold) {
        //         move = BattleBotArena.LEFT;
        //         break;
        //     }
        //     else if ((dbCx - myCenterX) < 0 && move == BattleBotArena.LEFT && Math.abs(dbCy - myCenterY) < deadThreshold && Math.abs(dbCx - myCenterX) < deadThreshold) {
        //         move = BattleBotArena.RIGHT;
        //         break;
        //     }
        //     else if ((dbCy - myCenterY) > 0 && move == BattleBotArena.DOWN && Math.abs(dbCy - myCenterY) < deadThreshold && Math.abs(dbCx - myCenterX) < deadThreshold) {
        //         move = BattleBotArena.UP;
        //         break;
        //     }
        //     else if ((dbCy - myCenterY) < 0 && move == BattleBotArena.UP && Math.abs(dbCy - myCenterY) < deadThreshold && Math.abs(dbCx - myCenterX) < deadThreshold) {
        //         move = BattleBotArena.DOWN;
        //         break;
        //     }
        // }
        return move;
    }

    @Override
    public void draw(Graphics g, int x, int y) {
       // g.drawImage(loadedImgs[0], x, y, RADIUS*2, RADIUS*2, null);
        g.setColor(Color.blue);
        g.fillOval(x, y, Bot.RADIUS*2, Bot.RADIUS*2);  
    }


    @Override
    public String outgoingMessage() {
        return null;
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
    }


}