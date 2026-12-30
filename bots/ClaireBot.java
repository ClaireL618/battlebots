/*
PROGRAM NAME: ClaireBot.java 

SUMMARY: ClaireBot autonomously battles other bots to achieve the highest score.

VERSION - v7 

DATE - Started October 27, 2025, Ended November 5, 2025 

DESCRIPTION - ClaireBot autonomously battles other bots to achieve the highest score. 
It detects and dodges incoming bullets, moves toward or away from other bots,
shoots when aligned with a target, dodgest tombstones, and sends taunting messages to nearby opponents. 
    ClaireBot implements: 
    1. Bullet dodging 
    2. Bot dodging
    3. Bot targeting 
    4. Advanced shooting features 
    5. Tombstone dodging 
    6. Messaging 

VARIABLE LIST: 
Border collision detection variables 
    boolean borderLeft = false; 
    boolean borderRight = false; 
    boolean borderBottom = false; 
    boolean borderTop = false; 

Dangerous distance between other bots varaible 
    int moveDist = 30; 

Creates a new bothelper class 
    BotHelper helperBot = new BotHelper(); 

Movement directions variables 
    int moveUp = 1; 
    int moveDown = 2; 
    int moveLeft = 3; 
    int moveRight = 4; 
    int stay = 5 ; 

Shooting directions variables 
    int fireUp = 6; 
    int fireDown = 7; 
    int fireLeft = 8; 
    int fireRight = 9; 

Time between messages variable 
    int messageCooldown = 200; 

RETURNS 
Returns ClaireBot's actions, including movement and shooting directions: 
Movements: 
    Move up - BattleBotArena.UP
    Move down - BattleBotArena.DOWN 
    Move left - BattleBotArena.LEFT 
    Move right - BattleBotArena.RIGHT 
    Stay - BattleBotArena.STAY 
Shooting: 
    Shoot up - BattleBotArena.FIREUP 
    Shoot down - BattleBotArena.FIREDOWN 
    Shoot left - BattleBotArena.FIRELEFT 
    Shoot right - BattleBotArena.FIRERIGHT 

SELF-ASSESSMENT
I believe this program deserves a Level 4+ because it demonstrates advanced problem-solving, clear organization, and effective use of object-oriented programming learned in class. 
Not only did I exceed the expectations from level 3, but I created a bot that performs above and beyond, implementing many features and coding strategies. 

Logical and organized structure: 
    The bot’s behavior is divided into clear sections (bullet dodging, attacking, targeting, bot dodging, tombstone dodging, and messaging) 
    with thoroughly commented and indented code and effective naming conventions.

Advanced coding concepts: 
    I used what I learned in class to create my own insertion sort to rank bots by distance. 
    I also used advanced control flow in my bot, combining nested if/else/else if statements, switch cases, arrays, array lists, and different loops (for, while) to handle movement, dodging, 
    and targeting decisions

Strategic actions: 
    The bot continuously analyzes its surroundings, dodging bullets based on projectile direction, aligning for optimal attack shots, and detecting obstacles 
    (dead bots) to avoid collisions. Code considers different situations the bot might encounter, while limiting CPU usage. 
 
Code organization: 
    Includes complete headers, clear indentation, and meaningful variable names. Each method carries out a purposeful task, is easy to follow, 
    and thoroughly commented.

*/

package bots;
//import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
//import java.util.ArrayList;
import java.util.ArrayList;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;


 
public class ClaireBot extends Bot {

    
    
    @Override
    public void newRound() {
        /* 
        Summary: This method is called at the beginning of each round 
        Description: Used to perform any initialization required when starting a new round 
        */
    }

    private Image[] loadedImgs = null;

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

    //Create new array list for ordering live bots by distance 
    ArrayList<BotInfo> botDistanceArray = new ArrayList<>(); 

    //Define sorted array list for message 
    ArrayList<BotInfo> messageArray = null;  


    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        /* 
        Summary: This method is called at every time step to find out what the Bot should to do 
        Description: The legal moves are defined in constants in the BattleBotArena class (UP, DOWN, LEFT, RIGHT, FIREUP, FIREDOWN, FIRELEFT, FIRERIGHT, STAY, SEND_MESSAGE).
        Parameters:
            me : BotInfo 
                A BotInfo object with all publicly available info about this Bot
            shotOK : boolean
                True if a FIRE move is currently allowed
            BotInfo[] : liveBots 
                An array of BotInfo objects for the other Bots currently in play
            BotInfo[] : deadBots 
                An array of BotInfo objects for the dead Bots littering the arena
            Bullet[] : bullets 
                An array of all Bullet objects currently in play
        Returns:
            int 
            A legal move (use the constants defined in BattleBotArena)
        */
        messageCooldown --; //message cooldown timer begins 
        
        int nextMove = actionPlan(me, shotOK, bullets, liveBots, deadBots); //Call actionPlan method to determine next action 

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
                messageArray = distanceSorting(me, liveBots); //Sorts all the live bots by distance from my bot  
                if (messageCooldown <= 0) { //Checks if cooldown timer is up and resets it 
                    messageCooldown = 200; 
                    return BattleBotArena.SEND_MESSAGE;
                }
                return BattleBotArena.STAY; 
            }
    } 

    public int actionPlan(BotInfo me, boolean shotOK, Bullet[] bullets, BotInfo[] liveBots, BotInfo[] deadBots) {    
        
        /* 
        Summary: This method is called to determine bot's next action based on its environment 
        Description: Action strategy is based on factors: 
        - Incoming bullet risk 
        - Location of closest bot 
        - Closest bot to target 
        - Dead bots blocking the way 

        Action strategy is weighted based off priorities: 
            Priority 1: Avoid incoming bullet in the danger range 
            Priority 2: Shoot nearby bots 
            Priority 3: Chase closest bot to attack & move around tombstones blocking the way 
            Priority 4: Avoids nearby bots 

        Parameters:
            me : BotInfo 
                A BotInfo object with all publicly available info about this Bot
            shotOK : boolean
                True if a FIRE move is currently allowed
            BotInfo[] : liveBots 
                An array of BotInfo objects for the other Bots currently in play
            BotInfo[] : deadBots 
                An array of BotInfo objects for the dead Bots littering the arena
            Bullet[] : bullets 
                An array of all Bullet objects currently in play
        Returns:
            int 
            Variables that control bot's actions (Moving up, down, left, right / Shooting up, down, left, right): 
            moveUp, moveDown, moveLeft, moveRight, stay 
            fireUp, fireDown, fireLeft, fireRight 
        */ 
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
                        return moveDown;  //Move away from bullet 
                    }
                    else { 
                        return moveUp;  //Move away from bullet 
                    } 
                } 
                else { //Incoming bullet moving in y-direction 
                    if (me.getX() + Bot.RADIUS*2 < closestBullet.getX()){ //Bot is to the left of bullet 
                        return moveLeft; //Move away from bullet 
                    }
                    else if (me.getX() + Bot.RADIUS*2 > closestBullet.getX()) { //Bot is to the right of bullet 
                        return moveRight; //Move away from bulelt 
                    } 
                } 
            } 
        
            //Border collision detection 

            if (me.getX() < 50) { //If bot is near left border 
                borderLeft = true; 
            } 
            else { 
                borderLeft = false; 
            }
                
            if (me.getX() > 850) { //If bot is near right border 
                borderRight = true; 
            } 
            else {
                borderRight = false; 
            }
            
            if (me.getY() > 650) { //If bot is near bottom border  
                borderBottom = true; 
            } 
            else {
                borderBottom = false; 
            }
            if (me.getY() < 50) { //If bot is near top border  
                borderTop = true; 
            } 
            else {
                borderTop = false; 
            }

        
            // Check if bot is near border and bullet is detected: 
    
            // Checks if  bot is near left or right border, if it shares approximately the same y-value as incoming bullet, and if the horizontal distance between bot and bullet is danger close 
            if ((borderLeft == true || borderRight == true) && (Math.abs(me.getY() + Bot.RADIUS*2 - closestBullet.getY()) < 20) && (Math.abs(me.getX() + Bot.RADIUS*2 - closestBullet.getX()) < 30)){ 
                if (me.getY() > 350){ //If bot resides on the bottom half of the arena 
                    return moveUp; 
                }
                else { 
                    return moveDown; 
                }
            } 
            
            // Checks if bot is near top or bottom border, if it shares approximately the same x-value as incoming bullet, and if the vertical distance between bot and bullet is danger close 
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
        
        boolean alignedY = Math.abs(YdistanceTargetBot ) < RADIUS + 7; // Checks if the bot and target are roughly horizontally aligned (~same Y level) 
        boolean alignedX = Math.abs(XdistanceTargetBot) < RADIUS + 7;  // Checks if the bot and target are roughly vertically aligned (~same X level) 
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

                else {  //If target is to the left of bot  
                    if (deadBotDetection( me, deadBots, moveLeft) == true){ //If no tombstone is in the way, continue to move left 
                        return moveLeft; 
                    }
                    else { //If tombstone is in the way, dodge it by moving in the perpendicular direction  
                        if (YdistanceTargetBot < 0){  //If target is above me, move up  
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
                    if (deadBotDetection( me, deadBots, moveDown) == true){ //If no tombstone is in the way, continue to move down   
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

                else { //If target is above me 
                    if (deadBotDetection( me, deadBots, moveUp) == true){  //If no tombstone is in the way, continue to move up    
                        return moveUp; 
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
            } 
        } 
    

    // -------- BOT DETECTION AND AVOIDING --------------------- 
    if (closestbot.getX() > me.getX() && distToClosestBot < moveDist) { //If closest bot is to the right of my bot and is dangerously close, move away 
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
       /* 
        Summary: This method is called to detect if a tombstone is blocking the way 
        Description: Checks the direction the bot's planning to move, comapres its X and Y coordiantes to the nearest tombstone to determine if tombstone is blocking the path within a defined distance. 
        Parameters:
            me : BotInfo 
                A BotInfo object with all publicly available info about this Bot
            BotInfo[] : deadBots 
                An array of BotInfo objects for the dead Bots littering the arena
            inputDirection : int  
                An int of the bot's current movement direction 
                moveUp = 1 
                moveDown = 2 
                moveLeft = 3 
                moveRight = 4 
                stay = 5      
        Returns:
            boolean  
            returns true if there is no tombstone blocking the path 
            returns false if there is a tombstone blocking the path, and corrective action must be taken 
        */ 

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
                //Checks 1: If my bot shares around the same X-coordinate as the dead bot, 2: If the dead bot is above me (blocking bot's path) 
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
    public ArrayList<BotInfo> distanceSorting(BotInfo me, BotInfo[] liveBots){ 
     /* 
        Summary: This method is called to order live bots from closest to farthest distance from my bot. 
        Description:  Sorts livebots in asending order based on distance using botDistanceArray. Used to for message sending. 
        Parameters:
            me : BotInfo 
                A BotInfo object with all publicly available info about this Bot
            BotInfo[] : liveBots 
                An array of BotInfo objects for the other Bots currently in play
        Returns: 
        ArrayList <BotInfo> 
            returns sorted array of live bots (botDistanceArray) 
        */ 

        //botDistanceArray = new BotInfo[liveBots.length]; //Create a new array to hold sorted bots 
        ArrayList<BotInfo> botDistanceArray = new ArrayList<>();
        BotInfo currentBot = liveBots[0]; 

        //Use insertion sort to sort bots from closest to farthest from me 
        for (int i = 0; i < liveBots.length ; i++){ 
            currentBot = liveBots[i]; 
            double currentDist = helperBot.calcDistance(me.getX(), me.getY(), currentBot.getX(),currentBot.getY()); //Finds the distance between me and a live bot 
            int possibleIndex = i-1; //Set largest possible index for new array 
            if (i == 0) { 
                botDistanceArray.add(currentBot); //Add first bot to the new array list 
            }
            else { 
                while (possibleIndex >=0) { //Compare distance with the values in the new array, starting with the largest possible index and moving down 
                    double otherDist= helperBot.calcDistance(me.getX(), me.getY(), (botDistanceArray.get(possibleIndex)).getX(), (botDistanceArray.get(possibleIndex)).getY()); 
                    //Compare currentDist with the distances of the bots already in the new array list 
                    if (otherDist > currentDist) { //If distance in the new array list is larger than the current distance, then shift left to compare with the left value 
                        possibleIndex--; 
                    }
                    else { 
                        break; 
                    }
                }
                botDistanceArray.add(possibleIndex + 1, currentBot); //Inserting the current bot into the new array at the correct index number 
            }
        }
        return botDistanceArray; 

    } 

    @Override
    public void draw(Graphics g, int x, int y) { 
        /* 
        Summary: Called when it is time to draw the Bot. 
        Description:  Bot is within a circle inscribed inside a square with top left coordinates (x,y) and a size of RADIUS * 2. 
        Parameters:
            g : Graphics 
                The Graphics object to draw bot on.
            x : int 
                The x location of the top left corner of the drawing area
            y : int 
                The y location of the top left corner of the drawing area
        */ 
        g.drawImage(loadedImgs[0], x, y, RADIUS*2, RADIUS*2, null); //// Draws the bot’s tank image at its current position, scaled to match the bot’s size. 
    }

    @Override
    public String getName() {
    /* 
    Summary: Sets bot name. 
    Description: This method will only be called once, just after the Bot is created, to set the name permanently for the entire match. 
    Returns:
        The Bot's name 
    */ 
    return "Claire";  
}

    @Override
    public String getTeamName() {
    /* 
    Summary: Sets team name. 
    Description: This method is called at every time step to find out what team you are currently on. 
    Returns:
        The Bot's current team name 
    */
        return "Claire";
    }


    @Override
    public String outgoingMessage() { 
    /* 
    Summary: Sends a message, subject to length and messaging limits. 
    Description: This is only called after requesting a SEND_MESSAGE move. 
    If over the messaging cap, this method will not be called. 
    Messages longer than 200 characters will be truncated and messages will be further truncated to fit on the message area of the screen.
    Returns:
        The message you want to broadcast
    */ 
         if (messageArray.size() > 0) {
            //String array that holds all message options 
            String[] messageOptions = {"Watch out " + (messageArray.get(0)).getName(), "Im coming for you, " +  (messageArray.get(1)).getName(), "Beware, " +  (messageArray.get(2)).getName() + "!"}; 
            int msgIndex = (int)(Math.random()*messageOptions.length); 
			String nextMessage = messageOptions[msgIndex]; // Randomly selects a message from the options 
            return nextMessage; 
        } 
        else { 
            return null;
        }
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
    /* 
    Summary: Handles incoming broadcast messages. 
    Description: This is called whenever the referee or a Bot sends a broadcast message.
    Parameters:
        botNum : int 
            The ID of the Bot who sent the message, or BattleBotArena.SYSTEM_MSG if the message is from the referee.
        msg : String 
            The text of the message that was broadcast.
    */ 
    }

    @Override
    public String[] imageNames() { 
    /* 
    Summary: Determines name of image to load  
    Description: This is called by the arena at startup to find out what image names it should load. Image names are returned. 
    Returns:
        An array of image names the arena will load.
    */ 
    
       return new String[]{"Tank_Sprite.png"}; 
    }

    @Override
    public void loadedImages(Image[] images) { 
    /* 
    Summary: Receives and stores loaded images for use in the bot’s drawing. 
    Description: Once the arena has loaded the images, it calls this method to pass the images it has loaded. 
    It is stored and used in the draw method. 
    Parameters:
        images : Image[] 
            The array of images (or null if there was a problem)
    */ 
        this.loadedImgs = images;

    }

}
