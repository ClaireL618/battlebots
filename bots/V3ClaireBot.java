package bots;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.util.ArrayList;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;



/**
 * The is an empty template for a bot
 */
public class V3ClaireBot extends Bot {

    @Override
    public void newRound() {
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method 'newRound'");
    }
    boolean borderLeft = false; 
    boolean borderRight = false; 
    boolean borderBottom = false; 
    boolean borderTop = false; 
    int moveDist = 30; 
    int moveDistbullet = 30;  
    String direction = "none"; 
    String bulletDirection = "none"; 
    BotHelper helperBot = new BotHelper(); //creates a new bothelper class 
    int D1 = 1; 
    int D2 = 2; 
    int D3 = 3; 
    int D4 = 4; 
    int D9 = 5 ; 
    
    int B1 = 6; 
    int B2 = 7; 
    int B3 = 8; 
    int B4 = 9; 
    int B9 = 10; 

    int A5 = 11; 
    int A6 = 12; 
    int A7 = 13; 
    int A8 = 14; 

private BotInfo[] botDistanceArray; 

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        int nextMove = modeMain(me, shotOK, bullets, liveBots, deadBots); 

        switch (nextMove) { 
        
        // --- Dodging (D) ---
        case 1:  // D1 = UP
            return BattleBotArena.UP;
        case 2:  // D2 = DOWN
            return BattleBotArena.DOWN;
        case 3:  // D3 = LEFT
            return BattleBotArena.LEFT;
        case 4:  // D4 = RIGHT
            return BattleBotArena.RIGHT;
        case 5:  // D9 = STAY
            return BattleBotArena.STAY;

        // --- Bot movement (B) ---
        case 6: // B1 = UP
            return BattleBotArena.UP;
        case 7: // B2 = DOWN
            return BattleBotArena.DOWN;
        case 8: // B3 = LEFT
            return BattleBotArena.LEFT;
        case 9: // B4 = RIGHT
            return BattleBotArena.RIGHT;
        case 10: // B9 = STAY
            return BattleBotArena.STAY;

        // --- Attacking (A) ---
        case 11: // A5 = FIREUP
            return BattleBotArena.FIREUP;
        case 12: // A6 = FIREDOWN
            return BattleBotArena.FIREDOWN;
        case 13: // A7 = FIRELEFT
            return BattleBotArena.FIRELEFT;
        case 14: // A8 = FIRERIGHT
            return BattleBotArena.FIRERIGHT; 
        
        // --- Default --- 
        default:  {       
            outgoingMessage(); 
            return BattleBotArena.SEND_MESSAGE;  
        }
       }
    } 

    public int modeMain(BotInfo me, boolean shotOK, Bullet[] bullets, BotInfo[] liveBots, BotInfo[] deadBots) { //rrrrrrecursion?????????? 
        BotInfo closestbot = helperBot.findClosest(me, liveBots); //finds the closest bot
        double dist2Closebot = helperBot.calcDistance(me.getX(), me.getY(), closestbot.getX(), closestbot.getY()); //finds the distance to the closest bot

        //1. BULLET DETECTION AND DODGING (D) --------------------------------------------------
        smartDodge(me, bullets); 
        // Bullet closestBullet = null;

        // if (bullets != null && bullets.length > 0) {
        //     closestBullet = helperBot.findClosest(me, bullets);
        // }

        // if (closestBullet != null) {
        //     double dist2Closebullet = helperBot.calcDistance(me.getX(), me.getY(), closestBullet.getX(), closestBullet.getY());
        //     //System.out.println (closestBullet.getX() + "     " + closestBullet.getY() + "    " + me.getX() + "   " + me.getY() + "   " + dist2Closebullet); 
            
        //     if (Math.abs(me.getY() - closestBullet.getY()) < 50) {
        //         if (me.getY() > closestbot.getY()){ 
        //             return D2; 
        //         }
        //         else {
        //             return D1; 
        //         }
        //     } 
        //     else if (Math.abs(me.getX() - closestBullet.getX()) < 50) {
        //         if (me.getX() > closestbot.getX()){ 
        //             return D4; 
        //         }
        //         else {
        //             return D3; 
        //         }
        //     } 

        //     //define borders 
        //     if (me.getX() < 50) { 
        //         borderLeft = true; 
        //     } 
        //     else {
        //         borderLeft = false; 
        //     }
                
        //     if (me.getX() > 850) { 
        //         borderRight = true; 
        //     } 
        //     else {
        //         borderRight = false; 
        //     }
            
        //     if (me.getY() > 650) { 
        //         borderBottom = true; 
        //     } 
        //     else {
        //         borderBottom = false; 
        //     }
        //     if (me.getY() < 50) { 
        //         borderTop = true; 
        //     } 
        //     else {
        //         borderTop = false; 
        //     }

        //    // Check if bot is near border and bullet is detected 
        // if ((borderLeft == true || borderRight == true) && (Math.abs(me.getX() - dist2Closebullet) < 100 || dist2Closebullet < 70)){ 
        //     System.out.println ("right border activated"); 
        //     if (me.getY() > 350){ 
        //      System.out.println ("right border move up"); 
        //         return D1; 
        //     }
        //     else { 
        //         return D2; 
        //     }
        // } 
        // // else if (borderLeft == true) {
        // //         return D4; 
        // // } 
        // // else if (borderRight == true){ 
        // //     return D3; 
        // // }


        // if ((borderBottom == true|| borderTop == true) && (Math.abs(me.getY() - dist2Closebullet) < 100 || dist2Closebullet < 70)){ 
        //     if (me.getX() > 500){ 
        //         return D3; 
        //     }
        //     else { 
        //         return D4; 
        //     }
        // } 
        // //  else if (borderBottom == true){ 
        // //     return D1; 
        // // }
        // // else if (borderTop == true){ 
        // //     return D2; 
        // // }
        
        // } 
 // 3. ATTACK/SHOOTING (A) --------------------------------------------------------------- 

        if (shotOK == true){ 
            if (me.getLastMove() == 1 || me.getLastMove() == 2){ 
                if (closestbot.getX() < me.getX()){ 
                    return A7; 
                }
                else {
                    return A8; 
                }
            } 
            else if (me.getLastMove() == 3 || me.getLastMove() == 4 || me.getLastMove() == 9){ 
                if (closestbot.getY() < me.getY()){ 
                    return A5; 
                }
                else {
                    return A6; 
                }
            } 
            else {                     
                return 0; 
            }
        }
        else if ((me.getLastMove() == 1 || me.getLastMove() == 2) && closestbot.getY() < me.getY()){ 
            return D1; 
        }
        else if ((me.getLastMove() == 1 || me.getLastMove() == 2) && closestbot.getY() > me.getY()){ 
            return D2; 
        } 
        else if ((me.getLastMove() == 3 || me.getLastMove() == 4 || me.getLastMove() == 9) && closestbot.getX() > me.getX()){ 
            return D3; 
        } 
        else if ((me.getLastMove() == 3 || me.getLastMove() == 4 || me.getLastMove() == 9) && closestbot.getX() < me.getX()){ 
            return D4; 
        } 
       
        // 4. GRAVE DODGING (G) --------------------------------------------------------------- 
        if (deadBots != null){
            for (int i = 0; i < deadBots.length; i++){ 
                if (Math.abs(deadBots[i].getX() - me.getX()) > 10) { 
                    if (me.getY() > 350){ 
                        return D1; 
                    }
                    else { 
                        return D2; 
                    }
                } 
                if (Math.abs(deadBots[i].getY() - me.getY()) > 10) { 
                    if (me.getX() > 500){ 
                        return D3; 
                    }
                    else { 
                        return D4; 
                    }
                }
            }
            return 0; 
        }
        // else {
        //     return 0; 
        // }

    // 2. BOT DETECTION AND MOVING (B) -------------------------------------------------------
    if (closestbot.getX() > me.getX() && dist2Closebot < moveDist) {
        return B3; 
    } else if (closestbot.getX() < me.getX() && dist2Closebot < moveDist) {
        return B4; 
    } else if (closestbot.getY() < me.getY() && dist2Closebot < moveDist) {
        return B2; 
    } else if (closestbot.getY() > me.getY() && dist2Closebot < moveDist) {
        return B1; 
    } 
    // else {
    //     return 0; 
    // }

    // 4. MESSAGES ------------------------------------------
    //ArrayList<String> closestBotArrayList = new ArrayList<String>(); 
    botDistanceArray = new BotInfo[liveBots.length]; 
    for (int i = 0; i < liveBots.length ; i++){ 
        BotInfo currentBot = liveBots[i]; 
        double currentDist = helperBot.calcDistance(me.getX(), me.getY(), currentBot.getX(),currentBot.getY()); //finds the distance between me and a live bot 
        int possibleIndex = i-1; 
            while (possibleIndex >=0)
            {
                double otherDist= helperBot.calcDistance(me.getX(), me.getY(), botDistanceArray[possibleIndex].getX(), botDistanceArray[possibleIndex].getY()); 
                if (otherDist <= currentDist) { 
                    break; 
                }
                botDistanceArray [possibleIndex + 1] = botDistanceArray [possibleIndex]; 
                possibleIndex--; 
            }
            botDistanceArray[possibleIndex + 1] = currentBot;
        }
        outgoingMessage(); 
        return BattleBotArena.SEND_MESSAGE; 
    } //closes method 
  
    public int smartDodge (BotInfo me, Bullet[] bullets){ 
        int bestMove = 0; 

        if (bullets == null || bullets.length == 0){ 
            return B9; //STAY 
        }

        //Find first two closest bullets 
        Bullet closestBullet = helperBot.findClosest(me, bullets);
        double dist2Closebullet = helperBot.calcDistance(me.getX(), me.getY(), closestBullet.getX(), closestBullet.getY());
        double dist2SecondClosebullet = 100; 
        Bullet SecondClosestBullet = bullets[0]; 

        for (int i = 0; i < bullets.length -1; i++){ 
            double dist2bullet = helperBot.calcDistance(me.getX(), me.getY(), bullets[i].getX(), bullets[i].getY());
            double dist2bulletTemp = helperBot.calcDistance(me.getX(), me.getY(), bullets[i+1].getX(), bullets[i+1].getY());

            if (dist2bullet < dist2bulletTemp && (bullets[i] != closestBullet)){ 
                SecondClosestBullet = bullets[i+1]; 
                dist2SecondClosebullet = helperBot.calcDistance(me.getX(), me.getY(), SecondClosestBullet.getX(), SecondClosestBullet.getY());
            }
            
        }

        int[] moves = {BattleBotArena.UP, BattleBotArena.DOWN, BattleBotArena.LEFT, BattleBotArena.RIGHT} ; 
        bestMove = BattleBotArena.UP; 
        for (int move : moves){ 
            double newX = me.getX(); 
            double newY = me.getY(); 
            switch (move){ 
                case BattleBotArena.UP : newY -= 10;  break; 
                case BattleBotArena.DOWN : newY += 10; break; 
                case BattleBotArena.LEFT : newX -= 10; break; 
                case BattleBotArena.RIGHT : newX += 10; break; 
            }
            double newDist2Closebullet = helperBot.calcDistance(newX, newY, closestBullet.getX(), closestBullet.getY());
            double newDist2SecondClosebullet = helperBot.calcDistance(newX, newY, SecondClosestBullet.getX(), SecondClosestBullet.getY());

            int risk = 0; 
            int lowestRisk = 1; 
            if (newDist2Closebullet < 15 || newDist2SecondClosebullet < 15){ 
                    risk = 5; 
            }
            else if ((newDist2Closebullet > 15 && newDist2Closebullet < 30) || (newDist2SecondClosebullet > 15 && newDist2SecondClosebullet < 30)){ 
                    risk = 3; 
            }
            else { 
                    risk = 1; 
            }

            if (risk < lowestRisk) {
                lowestRisk = risk;
                bestMove = move;
            } 
                                
            }
            return bestMove; 
        }       
        
        
    
    @Override
    public void draw(Graphics g, int x, int y) {
        g.setColor(Color.red);
        g.fillOval(x, y, Bot.RADIUS*2, Bot.RADIUS*2);        
        //throw new UnsupportedOperationException("Unimplemented method 'draw'");
    }

    @Override
    public String getName() {
    return "Claire";
    //throw new UnsupportedOperationException("Unimplemented method 'getName'");
  
}

    @Override
    public String getTeamName() {
        return "Claire";
       // throw new UnsupportedOperationException("Unimplemented method 'getTeamName'");
    }

    @Override
    public String outgoingMessage() {
        if (botDistanceArray == null || botDistanceArray.length == 0){ 
            return "nohtinnnn"; 
        }
        String targetName =  botDistanceArray[0].getName(); 
        System.out.println("hiiii"); 
        // TODO Auto-generated method stub
        return "Hello" + targetName + "! Watch out for my bullets!"; 
        // return null; 
        //throw new UnsupportedOperationException("Unimplemented method 'outgoingMessage'");
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
        // TODO Auto-generated method stub
        //return null; 
       // throw new UnsupportedOperationException("Unimplemented method 'incomingMessage'");
    }

    @Override
    public String[] imageNames() {
        // TODO Auto-generated method stub
        return null; 
       // throw new UnsupportedOperationException("Unimplemented method 'imageNames'");
    }

    @Override
    public void loadedImages(Image[] images) {
        // TODO Auto-generated method stub
       // throw new UnsupportedOperationException("Unimplemented method 'loadedImages'");
    }

}
