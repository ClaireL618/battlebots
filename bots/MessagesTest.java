package bots;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
//import java.util.ArrayList;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;



/**
 * The is an empty template for a bot
 */
public class MessagesTest extends Bot {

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


    boolean targetDown = false; 
    boolean targetUp = false; 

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
        default: return BattleBotArena.SEND_MESSAGE; 
  
        }
       
    } 

    public int modeMain(BotInfo me, boolean shotOK, Bullet[] bullets, BotInfo[] liveBots, BotInfo[] deadBots) { //rrrrrrecursion?????????? 
        messages(me, liveBots); 
        BotInfo closestbot = helperBot.findClosest(me, liveBots); //finds the closest bot
        double dist2Closebot = helperBot.calcDistance(me.getX(), me.getY(), closestbot.getX(), closestbot.getY()); //finds the distance to the closest bot

        //1. BULLET DETECTION AND DODGING (D) --------------------------------------------------
        Bullet closestBullet = null;

        if (bullets != null && bullets.length > 0) {
            closestBullet = helperBot.findClosest(me, bullets);
        }

        if (closestBullet != null) {
            double dist2Closebullet = helperBot.calcDistance(me.getX() + Bot.RADIUS , me.getY() +Bot.RADIUS, closestBullet.getX(), closestBullet.getY());
            double XbulletSpeed = closestBullet.getXSpeed(); 
            double YbulletSpeed = closestBullet.getYSpeed(); 

            if (dist2Closebullet < 100){ 
            
                if (Math.abs(XbulletSpeed) > Math.abs(YbulletSpeed)){ 
                    if (me.getY() + Bot.RADIUS*2 > closestBullet.getY()) { //Bot is below bullet 
                            return D2; 
                       // }
                        }
                    else{ 
                        return D1;  
                    } 
                } 
                else { 
                    if (me.getX() + Bot.RADIUS*2 > closestBullet.getX()){ //Bot is right of bullet 
                        //if (me.getX() + Bot.RADIUS > BattleBotArena.RIGHT_EDGE / 2){ 
                            return D3; 
                        //} 
                    }
                    else if (me.getX() + Bot.RADIUS*2 > closestBullet.getX()) {
                        return D4; 
                    } 
                } 

                //define borders 
                if (me.getX() < 50) { 
                    borderLeft = true; 
                } 
                else {
                    borderLeft = false; 
                }
                    
                if (me.getX() > 850) { 
                    borderRight = true; 
                } 
                else {
                    borderRight = false; 
                }
                
                if (me.getY() > 650) { 
                    borderBottom = true; 
                } 
                else {
                    borderBottom = false; 
                }
                if (me.getY() < 50) { 
                    borderTop = true; 
                } 
                else {
                    borderTop = false; 
                }

           
                // Check if bot is near border and bullet is detected 
            if ((borderLeft == true || borderRight == true) && (Math.abs(me.getX() - dist2Closebullet) < 100 || dist2Closebullet < 70)){ 
                if (me.getY() > 350){ 
                    return D1; 
                }
                else { 
                    return D2; 
                }
            } 
        
            if ((borderBottom == true|| borderTop == true) && (Math.abs(me.getY() - dist2Closebullet) < 100 || dist2Closebullet < 70)){ 
                if (me.getX() > 500){ 
                    return D3; 
                }
                else { 
                    return D4; 
                }
            } 
       
        
            } 
        }
 // 3. ATTACK/SHOOTING (A) --------------------------------------------------------------- 


   //Appoaching target 
       

        

            double XdistanceTargetBot = ((closestbot.getX() + Bot.RADIUS) - (me.getX()+ Bot.RADIUS)); 
            double YdistanceTargetBot = ((closestbot.getY() + Bot.RADIUS) - (me.getY()+ Bot.RADIUS)); 
            boolean alignedY = Math.abs(YdistanceTargetBot ) < 20; 
            boolean alignedX = Math.abs(XdistanceTargetBot) < 20; 

            if (shotOK == true){ 

                if (alignedY) { 
                    //if (XdistanceTargetBot > YdistanceTargetBot){ 

                        if (XdistanceTargetBot > 0){ 

                            return A8; 
                        }
                    
                        else{ 
                            return A7; 
                        }
        
                   // }
                }  
                else if (alignedX) { 
                    if (YdistanceTargetBot < 0){ 

                        return A5; 
                    }

                    else{ 

                        return A6; 
                    }
                
                }
                    
            } 

            
            if (alignedX == false && alignedY == false){   

                if (XdistanceTargetBot > YdistanceTargetBot){ 

                    if (XdistanceTargetBot > 0){ 
                        if (deadBotDetection( me, deadBots, B4) == true){
                            return B4; 
                        }
                        else { 
                            if (YdistanceTargetBot < 0){ //If target is above me 
                                    return B1; 
                                }
                                else { 
                                    return B2; 
                                }
                        }
                   }

                    else {  
                        if (deadBotDetection( me, deadBots, B3) == true){
                            return B3; 
                        }
                        else { 
                                if (YdistanceTargetBot < 0){ //If target is above me 
                                        return B1; 
                                }
                                else { 
                                    return B2; 
                                }
                        }
                   }
               } 

                else{ 
                    if (YdistanceTargetBot > 0){ 
                        if (deadBotDetection( me, deadBots, B2) == true){
                            return B2; 
                        }
                        else { 
                            if (XdistanceTargetBot < 0){ //If target is left of me 
                                return B3; 
                            }
                            else { 
                                return B4; 
                            }                 
                        }
                   }

                    else { 
                        if (deadBotDetection( me, deadBots, B1) == true){
                            return B1; 
                        }
                        else { 
                            if (XdistanceTargetBot < 0){ //If target is left of me 
                                return B3; 
                            }
                            else { 
                                return B4; 
                            }                 
                        } 
                    }
                
                } 
        
            } 
        

        

        // if (shotOK == true){ 
        //     if (me.getLastMove() == 1 || me.getLastMove() == 2){ 
        //         if (closestbot.getX() < me.getX()){ 
        //             return A7; 
        //         }
        //         else {
        //             return A8; 
        //         }
        //     } 
        //     else if (me.getLastMove() == 3 || me.getLastMove() == 4 || me.getLastMove() == 9){ 
        //         if (closestbot.getY() < me.getY()){ 
        //             return A5; 
        //         }
        //         else {
        //             return A6; 
        //         }
        //     } 
        //     else {                     
        //         return 0; 
        //     }
        // }
        // else if ((me.getLastMove() == 1 || me.getLastMove() == 2) && closestbot.getY() < me.getY()){ 
        //     return D1; 
        // }
        // else if ((me.getLastMove() == 1 || me.getLastMove() == 2) && closestbot.getY() > me.getY()){ 
        //     return D2; 
        // } 
        // else if ((me.getLastMove() == 3 || me.getLastMove() == 4 || me.getLastMove() == 9) && closestbot.getX() > me.getX()){ 
        //     return D3; 
        // } 
        // else if ((me.getLastMove() == 3 || me.getLastMove() == 4 || me.getLastMove() == 9) && closestbot.getX() < me.getX()){ 
        //     return D4; 
        // } 
       

        // 4. GRAVE DODGING (G) --------------------------------------------------------------- 
        // if (deadBots != null){
        //     for (int i = 0; i < deadBots.length; i++){ 
        //         if (Math.abs(deadBots[i].getX() - me.getX()) < 10) { 
        //             if (me.getY() > 350){ 
        //                 return D1; 
        //             }
        //             else { 

        //                 return D2; 
        //             }
        //         } 
        //         if (Math.abs(deadBots[i].getY() - me.getY()) < 10) { 
        //             if (me.getX() > 500){ 
        //                 return D3; 
        //             }
        //             else { 
        //                 return D4; 
        //             }
        //         }
        //     }
        //     return 0; 
        // }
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
    
    return 0; 
    

    } //closes method 
  
    public boolean deadBotDetection (BotInfo me, BotInfo[] deadBots, int inputDirection){ 

        if (deadBots != null && deadBots.length != 0){ 
            BotInfo closestDeadbot = helperBot.findClosest(me, deadBots); //finds the closest dead bot
            if (inputDirection == B4) {
                if (Math.abs(closestDeadbot.getY() - me.getY()) < 30 && (closestDeadbot.getX() > me.getX()) && (Math.abs(closestDeadbot.getX() - me.getX()) < 30 )){ //Checks 1: If my bot shares around the same Y-coordinate as the dead bot, 2: If the dead bot is on my right 
                    return false; 
                } 
                else{ 
                    return true; 
                } 
            } 

            else if (inputDirection == B3) { 
                if (Math.abs(closestDeadbot.getY() - me.getY()) < 30 && (closestDeadbot.getX() < me.getX()) && (Math.abs(closestDeadbot.getX() - me.getX()) < 30 )){ //Checks 1: If my bot shares around the same Y-coordinate as the dead bot, 2: If the dead bot is on my left  
                    return false; 
                } 
                else{ 
                    return true; 
                } 
            }

            else if (inputDirection == B2){ 
                if (Math.abs(closestDeadbot.getX() - me.getX()) < 30 && (closestDeadbot.getY() > me.getY()) && (Math.abs(closestDeadbot.getY() - me.getY()) < 30 )){ //Checks 1: If my bot shares around the same X-coordinate as the dead bot, 2: If the dead bot is below me  
                    return false; 
                }
                else{ 
                    return true; 
                }
            } 
        
            else if (inputDirection == B1){ 
                if (Math.abs(closestDeadbot.getX() - me.getX()) < 30 && (closestDeadbot.getY() < me.getY()) && (Math.abs(closestDeadbot.getY() - me.getY()) < 30 )){ //Checks 1: If my bot shares around the same X-coordinate as the dead bot, 2: If the dead bot is below me  
                    return false; 
                }
                else{ 
                    return true; 
                }
            }

           
            else{ 
                return true; 
            }
        }

        else{ 
            return true; 
        }
    } 


    public void messages(BotInfo me, BotInfo[] liveBots){ 
        // 4. MESSAGES ------------------------------------------
        //ArrayList<String> closestBotArrayList = new ArrayList<String>(); 
        BotInfo currentBot = null; 
        botDistanceArray = new BotInfo[liveBots.length]; 
        botDistanceArray[0] = liveBots[0]; 
        for (int i = 1; i < liveBots.length ; i++){ 
            //System.out.println ("working"); 
            currentBot = liveBots[i]; 
            double currentDist = helperBot.calcDistance(me.getX(), me.getY(), currentBot.getX(),currentBot.getY()); //finds the distance between me and a live bot 
            int possibleIndex = i-1; 
                while (possibleIndex >=0) { 
                   // System.out.println ("hi"); 
                
                    double otherDist= helperBot.calcDistance(me.getX(), me.getY(), botDistanceArray[possibleIndex].getX(), botDistanceArray[possibleIndex].getY()); 
                    if (otherDist <= currentDist) { 
                      //  System.out.println ("bruh"); 

                        break; 
                    }
                    botDistanceArray [possibleIndex + 1] = botDistanceArray [possibleIndex]; 
                    possibleIndex--; 
                    
                   // System.out.println ("bruh"); 

                }
                botDistanceArray[possibleIndex + 1] = currentBot;
            }
           // System.out.println (currentBot); 
        } 
    

  
    @Override
    public void draw(Graphics g, int x, int y) {
        g.setColor(Color.red);
        g.fillOval(x, y, Bot.RADIUS*2, Bot.RADIUS*2);        
        //throw new UnsupportedOperationException("Unimplemented method 'draw'");
    }

    @Override
    public String getName() {
    return "TestClaire";
    //throw new UnsupportedOperationException("Unimplemented method 'getName'");
  
}

    @Override
    public String getTeamName() {
        return "TestClaire";
       // throw new UnsupportedOperationException("Unimplemented method 'getTeamName'");
    }

    @Override
    public String outgoingMessage() {

        // if (botDistanceArray == null || botDistanceArray.length == 0){ 
         if (botDistanceArray != null && botDistanceArray.length > 0 && botDistanceArray[0] != null) {
          //  System.out.println ("message"); 

            return "Watch out " + botDistanceArray[0].getName();
        } else {
            return null;
        }
        
        // }
        // String targetName = ("hello" + botDistanceArray[0].getName());
        // // TODO Auto-generated method stub
        // return (targetName); 
        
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
