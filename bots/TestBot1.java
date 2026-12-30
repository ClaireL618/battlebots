package bots;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;
import java.awt.*;

public class TestBot1 extends Bot {
    // Helper instance
    private static final BotHelper helper = new BotHelper();

    // Loaded images
    private Image[] loadedImgs = null;

    // Bot constants
    private static final double THREAT_RANGE = 35.0;

    // Bullet shooting cooldown variables
    private final int shotCooldown = 10;
    private int shotCooldownCounter = 0;

    private Boolean messageSend = false; 
    private String lastKilled = "";


    @Override
    public String getName() {
        return "Test";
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
    }

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        shotCooldownCounter = Math.max(0, shotCooldownCounter - 1);
        
        // Handle null arrays (prevent bugging)
        if (liveBots == null) liveBots = new BotInfo[0];
        //if (deadBots == null) deadBots = new BotInfo[0];
        if (bullets == null) bullets = new Bullet[0];

        // Center coordinates
        double myCenterX = me.getX() + RADIUS;
        double myCenterY = me.getY() + RADIUS;

        // Movement decision
        int move = BattleBotArena.STAY;

        // Clean bullets array
        bullets = helper.cleanArray(bullets);
        // Bullet threat detection and evasion
        if (bullets != null) {
            for (Bullet b : bullets) {
                // Skip null bullets
                if (b == null) continue; 

                // Bullet variables (x,y)
                double bx = b.getX();
                double by = b.getY();

                double vx = b.getXSpeed();
                double vy = b.getYSpeed();

                // Relative x, y distances
                double relX = bx - myCenterX; 
                double relY = by - myCenterY; 

                // Dodging in x-direction
                if (Math.abs(relY) <= RADIUS + 3 && Math.abs(relX) <= THREAT_RANGE && Math.abs(vx) > 0) {
                    boolean movingTowardX = (relX > 0 && vx < 0) || (relX < 0 && vx > 0);
                    if (movingTowardX) {
                        return (relY < 0) ? BattleBotArena.DOWN : BattleBotArena.UP;
                    }
                }

                // Dodging in the y-direction
                if (Math.abs(relX) <= RADIUS + 3 && Math.abs(relY) <= THREAT_RANGE && Math.abs(vy) > 0) {
                    boolean movingTowardY = (relY > 0 && vy < 0) || (relY < 0 && vy > 0);
                    if (movingTowardY) {
                        return (relX < 0) ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
                    
                    }
                }
            }
        }

        // Targeting and movement towards nearest bot
        if (liveBots.length > 0) {
            BotInfo nearestBot = helper.findClosest(me, liveBots);
            
            double nx = nearestBot.getX() + RADIUS;
            double ny = nearestBot.getY() + RADIUS;

            double relX = nx - myCenterX;
            double relY = ny - myCenterY;

            for (BotInfo b : liveBots) {
                if (shotOK && shotCooldownCounter == 0 && b != null) {
                    shotCooldownCounter = shotCooldown;
                    if (Math.abs(relX) < RADIUS + 7){
                        return (relY > 0) ? BattleBotArena.FIREDOWN : BattleBotArena.FIREUP;
                    }
                    if (Math.abs(relY) < RADIUS + 7){
                        return (relX > 0) ? BattleBotArena.FIRERIGHT : BattleBotArena.FIRELEFT;
                    }
                }
            }

            // Move towards nearest bot axially 
            if (Math.abs(relX) > Math.abs(relY)) {
                move = (relY > 0) ? BattleBotArena.DOWN : BattleBotArena.UP;
            } else {
                move =  (relX > 0) ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
            }
        }
        
        // Message sending logic
        if (messageSend) {
            messageSend = false;
            move = BattleBotArena.SEND_MESSAGE;
        }
        return move;
    }

    @Override
    public void draw(Graphics g, int x, int y) {
    g.setColor(Color.yellow);
    g.fillOval(x, y, Bot.RADIUS*2, Bot.RADIUS*2);  
    }

    @Override
    public String outgoingMessage() {
        int msgNum = (int)(Math.random()*10);
        switch (msgNum) {
            case 0 -> {return "wp " + lastKilled;}
            case 1 -> {return "ez " + lastKilled;}
            case 2 -> {return "u suk " + lastKilled;}
            case 3 -> {return "get rekt " + lastKilled;}
            case 4 -> {return "noob " + lastKilled;}
            case 5 -> {return "u r dum " + lastKilled;}
            case 6 -> {return "lmao " + lastKilled;}
            case 7 -> {return "u mad bro " + lastKilled;}
            case 8 -> {return "try harder " + lastKilled;}
            case 9 -> {return "better luck next time " + lastKilled;}
            default -> {return "gg, ur trash " + lastKilled;}
        }
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
        if (botNum == BattleBotArena.SYSTEM_MSG && msg.contains("destroyed by " + getName())) {
            lastKilled = msg.substring(0, msg.indexOf(" destroyed by ")).trim();
            messageSend = true;
        }
    }
}