package bots;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
//import java.util.ArrayList;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;


 
public class V6ClaireBot extends Bot {

    @Override
    public void newRound() {
    }

    //------INITIALIZE VARIABLES-----------

    //Border collision detection variables 
    boolean borderLeft = false; 
    boolean borderRight = false; 
    boolean borderBottom = false; 
    boolean borderTop = false; 

    //Dangerous distance between other bots varaible 
    int moveDist = 30; 

    //Creates a new bothelper class 
    BotHelper helperBot = new BotHelper(); 

    //Movement directions variables 
    int moveUp = 1; 
    int moveDown = 2; 
    int moveLeft = 3; 
    int moveRight = 4; 
    int stay = 5 ; 

    //Shooting directions variables 
    int fireUp = 6; 
    int fireDown = 7; 
    int fireLeft = 8; 
    int fireRight = 9; 

    //Time between messages variable 
    int messageCooldown = 200; 

private BotInfo[] botDistanceArray; 

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        
        messageCooldown --; //message cooldown timer begins 
        
        int nextMove = modeMain(me, shotOK, bullets, liveBots, deadBots); //Call modeMain method to determine next action 

        //------PERFORM ACTIONS ----------------
        switch (nextMove) { //Uses a switch statement to delegate movement and shooting actions  
            
            //Moving:  
            case 1:  // moveUp = UP
                return BattleBotArena.UP;
            case 2:  // moveDown = DOWN
                return BattleBotArena.DOWN;
            case 3:  // moveLeft = LEFT
                return BattleBotArena.LEFT;
            case 4:  // moveRight = RIGHT
                return BattleBotArena.RIGHT;
            case 5:  // stay = STAY
                return BattleBotArena.STAY;


            //Attacking:  
            case 6: // fireUp = FIREUP
                return BattleBotArena.FIREUP;
            case 7: // fireDown = FIREDOWN
                return BattleBotArena.FIREDOWN;
            case 8: // fireLeft = FIRELEFT
                return BattleBotArena.FIRELEFT;
            case 9: // fireRight = FIRERIGHT
                return BattleBotArena.FIRERIGHT; 
            
            // --- Default ---   When bot isn't dodging or shooting, send messages 
            default: 
                messages(me, liveBots); //Sorts all the live bots by distance from my bot  
                outgoingMessage(); //Create the message text 
                if (messageCooldown <= 0) { //Checks if cooldown timer is up and resets it 
                    messageCooldown = 200; 
                    return BattleBotArena.SEND_MESSAGE;
                }
                return BattleBotArena.STAY; 
            }
    } 

    public int modeMain(BotInfo me, boolean shotOK, Bullet[] bullets, BotInfo[] liveBots, BotInfo[] deadBots) { 

        BotInfo closestbot = helperBot.findClosest(me, liveBots); //Finds the closest bot
        double distToClosestBot = helperBot.calcDistance(me.getX(), me.getY(), closestbot.getX(), closestbot.getY()); //Finds the distance to the closest bot

        //------BULLET DODGING -------------
        Bullet closestBullet = null;

        if (bullets != null && bullets.length > 0) {
            closestBullet = helperBot.findClosest(me, bullets);
        }

        if (closestBullet != null) {
            double distToClosestBullet = helperBot.calcDistance(me.getX() + Bot.RADIUS , me.getY() +Bot.RADIUS, closestBullet.getX(), closestBullet.getY()); //Finds the closest bullet 
            double XbulletSpeed = closestBullet.getXSpeed(); //Finds closest bullet's horizontal speed (left, right)
            double YbulletSpeed = closestBullet.getYSpeed(); //Finds closest bullet's vertical speed (up, down)

            if (distToClosestBullet < 100){ //Dodge bullets if incoming bullet is near the bot 
            
                if (Math.abs(XbulletSpeed) > Math.abs(YbulletSpeed)){ //Incoming bullet moving in x-direction 
                    if (me.getY() + Bot.RADIUS*2 > closestBullet.getY()) { //Bot is below bullet 
                        return moveDown;  
                    }
                    else { 
                        return moveUp;  
                    } 
                } 
                else { //Incoming bullet moving in y-direction 
                    if (me.getX() + Bot.RADIUS*2 < closestBullet.getX()){ //Bot is to the left of bullet 
                        return moveLeft; 
                    }
                    else if (me.getX() + Bot.RADIUS*2 > closestBullet.getX()) { //Bot is to the right of bullet 
                        return moveRight; 
                    } 
                } 
            } 
        
            //Border collision detection 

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

        
            // Check if bot is near border and bullet is detected: 
    
            // Checks if  bot is near left or right border, it shares approximately the same y-value as incoming bullet, and the horizontal distance between bot and bullet is danger close 
            if ((borderLeft == true || borderRight == true) && (Math.abs(me.getY() + Bot.RADIUS*2 - closestBullet.getY()) < 20) && (Math.abs(me.getX() + Bot.RADIUS*2 - closestBullet.getX()) < 30)){ 
                if (me.getY() > 350){ //If bot resides on the bottom half of the arena 
                    return moveUp; 
                }
                else { 
                    return moveDown; 
                }
            } 
            
            // Checks if  bot is near top or bottom border, it shares approximately the same x-value as incoming bullet, and the vertical distance between bot and bullet is danger close 
            if ((borderBottom == true|| borderTop == true) && (Math.abs(me.getX() + Bot.RADIUS*2 - closestBullet.getX()) < 20) && (Math.abs(me.getY() + Bot.RADIUS*2 - closestBullet.getY()) < 30)){ 
                if (me.getX() > 500){ //If bot resides on the right half of the arena 
                    return moveLeft; 
                }
                else { 
                    return moveRight; 
                }
            }      
        }
 
        // -------- ATTACK/SHOOTING -------------- 
            
        double XdistanceTargetBot = ((closestbot.getX() + Bot.RADIUS) - (me.getX()+ Bot.RADIUS)); //Finds the horizontal distance between bot and it's target (closest bot)
        double YdistanceTargetBot = ((closestbot.getY() + Bot.RADIUS) - (me.getY()+ Bot.RADIUS)); //Finds the vertical distance between bot and it's target (closest bot) 
        
        boolean alignedY = Math.abs(YdistanceTargetBot ) < 20; // Checks if the bot and target are roughly horizontally aligned (~same Y level) 
        boolean alignedX = Math.abs(XdistanceTargetBot) < 20;  // Checks if the bot and target are roughly vertically aligned (~same X level) 
        if (shotOK == true){ 

            if (alignedY) { 
                    if (XdistanceTargetBot > 0){ //Checks if target is to the right of bot and fires towards it 
                        return fireRight; 
                    }
                    else { 
                        return fireLeft; 
                    }
            }  
            else if (alignedX) { 
                if (YdistanceTargetBot < 0){ //Checks if target is above bot and fires towards it 
                    return fireUp; 
                }
                else { 
                    return fireDown; 
                }
            }       
        } 

    // ---------CHASING/TARGETING----------- 
    
        if (alignedX == false && alignedY == false){   //If bot is not aligned with any target, chase down the closest bot 

            if (XdistanceTargetBot > YdistanceTargetBot){ //Check if target is farther from bot horizontally or vertically 

                if (XdistanceTargetBot > 0){ //Checks if target is to the right of bot  
                    if (deadBotDetection( me, deadBots, moveRight) == true){ //Checks if there are tombstones/dead bots in the way 
                        return moveRight; //If not tombstones in the way, continue to move right 
                    }
                    else { //If tombstone is in the way, dodge it by moving in the perpendicular direction 
                        if (YdistanceTargetBot < 0){ //If target is above me, move up 
                                return moveUp; 
                            }
                            else { 
                                return moveDown; 
                            }
                    }
                }

                else {  
                    if (deadBotDetection( me, deadBots, moveLeft) == true){
                        return moveLeft; 
                    }
                    else { 
                        if (YdistanceTargetBot < 0){ 
                            return moveUp; 
                        }
                        else { 
                            return moveDown; 
                        }
                    }
                }
            } 

            else { 
                if (YdistanceTargetBot > 0){ //If target is below me 
                    if (deadBotDetection( me, deadBots, moveDown) == true){
                        return moveDown; 
                    }
                    else { 
                        if (XdistanceTargetBot < 0){ //If target is left of me, move left 
                            return moveLeft; 
                        }
                        else { 
                            return moveRight; 
                        }                 
                    }
                }

                else { 
                    if (deadBotDetection( me, deadBots, moveUp) == true){
                        return moveUp; 
                    }
                    else { 
                        if (XdistanceTargetBot < 0){ 
                            return moveLeft; 
                        }
                        else { 
                            return moveRight; 
                        }                 
                    } 
                }
            } 
        } 
    

        


    // -------- BOT DETECTION AND AVOIDING --------------------- 
    if (closestbot.getX() > me.getX() && distToClosestBot < moveDist) { //If closest bot is right of my bot and is dangerously close, move away 
        return moveLeft; 

    } else if (closestbot.getX() < me.getX() && distToClosestBot < moveDist) {
        return moveRight; 
    
    } else if (closestbot.getY() < me.getY() && distToClosestBot < moveDist) { //If closest bot is above my bot and is dangerously close, move away 
        return moveDown; 

    } else if (closestbot.getY() > me.getY() && distToClosestBot < moveDist) {
        return moveUp; 
    } 
    
    return 0; 
    

    } //closes method 
  

    // -------CHECKS IF THERE ARE TOMBSTONES IN THE BOT'S PATH ------ 
    public boolean deadBotDetection (BotInfo me, BotInfo[] deadBots, int inputDirection){ 

        if (deadBots != null && deadBots.length != 0){ 
            BotInfo closestDeadbot = helperBot.findClosest(me, deadBots); //Finds the closest dead bot
            if (inputDirection == moveRight) { //If bot is moving right 
                //Checks 1: If my bot shares around the same Y-coordinate as the dead bot, 2: If the dead bot is on my right (blocking bot's path)
                if (Math.abs(closestDeadbot.getY() - me.getY()) < 30 && (closestDeadbot.getX() > me.getX()) && (Math.abs(closestDeadbot.getX() - me.getX()) < 30 )){ 
                    return false; 
                } 
                else{ 
                    return true; 
                } 
            } 

            else if (inputDirection == moveLeft) { //If bot is moving left 
                //Checks 1: If my bot shares around the same Y-coordinate as the dead bot, 2: If the dead bot is on my left (blocking bot's path)
                if (Math.abs(closestDeadbot.getY() - me.getY()) < 30 && (closestDeadbot.getX() < me.getX()) && (Math.abs(closestDeadbot.getX() - me.getX()) < 30 )){ 
                    return false; 
                } 
                else{ 
                    return true; 
                } 
            }

            else if (inputDirection == moveDown){ //If bot is moving down 
                //Checks 1: If my bot shares around the same X-coordinate as the dead bot, 2: If the dead bot is below me (blocking bot's path) 
                if (Math.abs(closestDeadbot.getX() - me.getX()) < 30 && (closestDeadbot.getY() > me.getY()) && (Math.abs(closestDeadbot.getY() - me.getY()) < 30 )){ 
                    return false; 
                }
                else{ 
                    return true; 
                }
            } 
        
            else if (inputDirection == moveUp){ //If bot is moving up 
                //Checks 1: If my bot shares around the same X-coordinate as the dead bot, 2: If the dead bot is below me (blocking bot's path) 
                if (Math.abs(closestDeadbot.getX() - me.getX()) < 30 && (closestDeadbot.getY() < me.getY()) && (Math.abs(closestDeadbot.getY() - me.getY()) < 30 )){ 
                    return false; 
                }
                else{ 
                    return true; 
                }
            }

            else { 
                return true; 
            }
        }

        else { 
            return true; 
        }
    } 

    // ------- ORDERS LIVE BOTS FROM CLOSEST TO FARTHEST FOR MESSAGE SENDING ----------- 
    public void messages(BotInfo me, BotInfo[] liveBots){ 
    
        botDistanceArray = new BotInfo[liveBots.length]; //Create a new array to hold sorted bots 
        BotInfo currentBot = liveBots[0]; 

        //Use insertion sort to sort bots from closest to farthest from me 
        for (int i = 0; i < liveBots.length ; i++){ 
            currentBot = liveBots[i]; 
            double currentDist = helperBot.calcDistance(me.getX(), me.getY(), currentBot.getX(),currentBot.getY()); //Finds the distance between me and a live bot 
            int possibleIndex = i-1; 
                
            while (possibleIndex >=0) {
                double otherDist= helperBot.calcDistance(me.getX(), me.getY(), botDistanceArray[possibleIndex].getX(), botDistanceArray[possibleIndex].getY()); 
                //Compare currentDist with the distances of the bots already in botDistanceArray 
                if (otherDist <= currentDist) { //If currentBot belongs after this bot, stop shifting 
                    break; 
                }
                botDistanceArray [possibleIndex + 1] = botDistanceArray [possibleIndex]; //Shift the bot at possibleIndex one position to the right 
                possibleIndex--; 
            }
            botDistanceArray[possibleIndex + 1] = currentBot; //Place currentBot in its correct spot 
        }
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
        // if (botDistanceArray == null || botDistanceArray.length == 0){ 
         if (botDistanceArray != null && botDistanceArray.length > 0 && botDistanceArray[0] != null) {
            String[] messageOptions = {"Watch out " + botDistanceArray[0].getName(), "Im coming for you, " + botDistanceArray[1].getName(), "Beware, " + botDistanceArray[2].getName() + "!"};


            int msgIndex = (int)(Math.random()*messageOptions.length);
			String nextMessage = messageOptions[msgIndex];
            

            return nextMessage; 
        } 
        else {
            return null;
        }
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
