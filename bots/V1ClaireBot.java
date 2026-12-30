package bots;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;


import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;



/**
 * The is an empty template for a bot
 */
public class V1ClaireBot extends Bot {

    @Override
    public void newRound() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'newRound'");
    }
    boolean borderLeft = false; 
    boolean borderRight = false; 
    boolean borderBottom = false; 
    boolean borderTop = false; 
    int moveDist = 200; 
    int moveDistbullet = 100;  
    String direction = "none"; 
    String bulletDirection = "none"; 
    BotHelper helperBot = new BotHelper(); //creates a new bothelper class
    int shotCount = 0; 

   // String bulletDirection = "none"; 

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        
    System.out.println (shotCount ); 
   // System.out.println (liveBots[0].getX()); 

   // BotHelper helperBot = new BotHelper(); //creates a new bothelper class
    BotInfo closestbot = helperBot.findClosest(me, liveBots); //finds the closest bot
//------------------------------------------------****************------------

    if (shotOK == true && me.getLastMove() != 0){ 
    return offense(me, shotOK, bullets, liveBots); 
    } 
        

      //Bullet Detection and Movement 

        // Find closest bullet 
        //Bullet closestBullet = helperBot2.findClosest(me, bullets);  

        Bullet closestBullet = null;
        if (bullets != null && bullets.length > 0) {
            closestBullet = helperBot.findClosest(me, bullets);
        }

        double bulletDist = helperBot.manhattanDist(me.getX(), me.getY(), closestBullet.getX(), closestBullet.getY());

        if (closestBullet != null) {
            if ( Math.abs(me.getY() - closestBullet.getY()) < 20 && bulletDist < moveDistbullet) {
                if (me.getY() > closestbot.getY()){ 
                    bulletDirection = "down"; 
                }
                else {
                    bulletDirection = "up"; 

                }
            } 
            else if ( Math.abs(me.getX() - closestBullet.getX()) < 20 && bulletDist < moveDistbullet) {
                if (me.getX() > closestbot.getX()){ 
                    bulletDirection = "right"; 
                }
                else {
                    bulletDirection = "left"; 

                }
  //      System.out.println (me.getY() + "     " + closestBullet.getY() + "     " + direction); 

    } 
} // closes if statement ln 51 


     //double manDist2Closebullet = helperBot.manhattanDist(me.getX(), me.getY(), closestBullet.getX(), closestBullet.getY()); //finds the distance to the closest bullet 

        //System.out.println (me.getX() + "    " + closestBullet.getX() ); 

      

    double manDist2Closebot = helperBot.manhattanDist(me.getX(), me.getY(), closestbot.getX(), closestbot.getY()); //finds the distance to the closest bot
//    System.out.println (manDist2Closebot + "   " + me.getX() + "   " + me.getY() + "   " + closestbot.getX() + "    " + closestbot.getY()); 
     //   System.out.println ( me.getX() + "    " + me.getY()); 

    if (closestbot.getX() > me.getX() && manDist2Closebot < moveDist) {
        direction = "left"; 
    } else if (closestbot.getX() < me.getX() && manDist2Closebot < moveDist) {
        direction = "right"; 
    } else if (closestbot.getY() < me.getY() && manDist2Closebot < moveDist) {
        direction = "down"; 
    } else if (closestbot.getY() > me.getY() && manDist2Closebot < moveDist) {
        direction = "up"; 
    } else {
        direction = "none"; 
    }
        
    
        // If bot reaches borders, turn around and move in the opposite direction 
       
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

        

        if ((borderLeft == true || borderRight == true) && (Math.abs(me.getX() - manDist2Closebot) < 100 || bulletDist < 50)){ 
            if (me.getY() > 350){ 
                return BattleBotArena.UP; 
            }
            else { 
                return BattleBotArena.DOWN; 
            }
        } 
        else if (borderLeft == true) {
                return BattleBotArena.RIGHT; 
        } 
        else if (borderRight == true){ 
            return BattleBotArena.LEFT; 
        }


        if ((borderBottom == true|| borderTop == true) && (Math.abs(me.getY() - manDist2Closebot) < 100 || bulletDist < 50)){ 
            if (me.getX() > 500){ 
                return BattleBotArena.LEFT; 
            }
            else { 
                return BattleBotArena.RIGHT; 
            }
        } 
         else if (borderBottom == true){ 
            return BattleBotArena.UP; 
        }
        else if (borderTop == true){ 
            return BattleBotArena.DOWN; 
        }

        if (bulletDirection == "down"){ 
            return BattleBotArena.DOWN; 
        }
        else if (bulletDirection == "up") { 
            return BattleBotArena.UP; 
        }
         else if (bulletDirection == "left") { 
            return BattleBotArena.LEFT; 
         } 
          else if (bulletDirection == "right"){  
            return BattleBotArena.RIGHT; 
          }
      //  else {
    
        if ( direction == "left"){ 
            return BattleBotArena.LEFT; 

        }
        else if( direction == "right"){ 
            return BattleBotArena.RIGHT; 
        }
        else if( direction == "up"){ 
            return BattleBotArena.UP; 
        }
        else if( direction == "down"){ 
            return BattleBotArena.DOWN; 
        }
        else { 
            if ( me.getLastMove() == 4 ){ 
            return BattleBotArena.RIGHT; 
            }
            else if(me.getLastMove() == 3){ 

                return BattleBotArena.LEFT; 
            }
            else if(me.getLastMove() == 1){ 

                return BattleBotArena.UP; 
            } 
            else { 
                return BattleBotArena.DOWN; 
            }
        
       // }  //closes else 
    }  //closes else 
        
}  //closes getMove 
            //throw new UnsupportedOperationException("Unimplemented method 'getMove'");


        


        // if (borderLeft == true){ 
        //     return BattleBotArena.RIGHT; 
        //     } 
        // else if (borderRight == true){ 
        //     return BattleBotArena.LEFT; 
        // }
        // else { 
        //     if ( me.getLastMove() == 4 ){ 
        //         return BattleBotArena.RIGHT; 
        //     }
        //     else if(me.getLastMove() == 3){ 
        //         return BattleBotArena.LEFT; 
        //     }

        // }


      public int offense(BotInfo me, boolean shotOK, Bullet[] bullets, BotInfo[] liveBots) { //rrrrrrecursion?????????? 
        int leftOfme = 0; 
        int rightOfme = 0; 
        int bottomOfme = 0; 
        int topOfme = 0; 
        System.out.print (shotCount); 

        if (shotOK == true && shotCount == 0){ 
            if (me.getLastMove() == 1 || me.getLastMove() == 2){ 
                for (int i = 0; i < liveBots.length; i++){ 
                    if (liveBots[i].getX() < me.getX()) { 
                        leftOfme ++; 
                    }
                    else { 
                        rightOfme ++; 
                    }
                } 
                if (leftOfme > rightOfme){
                    System.out.print ("Shooting left"); 
                    shotCount = 1; 
                    return BattleBotArena.FIRELEFT; 
                } 
                else { 
                    System.out.print ("Shooting right"); 
                    shotCount = 1; 
                    return BattleBotArena.FIRERIGHT; 
                }
            } 
            else if (me.getLastMove() == 3 || me.getLastMove() == 4){ 
                for (int i = 0; i < liveBots.length; i++){ 
                    if (liveBots[i].getY() > me.getY()) { 
                        bottomOfme ++; 
                    }
                    else { 
                        topOfme ++; 
                    }
                } 
                
                if (topOfme > bottomOfme){ 
                    System.out.print ("Shooting up "); 
                    shotCount = 1; 
                    return BattleBotArena.FIREUP; 
                } 
                else { 
                    System.out.print ("Shooting down"); 
                    shotCount = 1; 
                    return BattleBotArena.FIREDOWN; 
                } 
            } 
            else {                     
                return 0; 
            }
        }    
        else { 
            return 0; 
        }    
    } //closes method 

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
        // TODO Auto-generated method stub
        return null; 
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
