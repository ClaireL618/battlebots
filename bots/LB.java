package bots;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;

public class LB extends Bot {
  // TODO: do this later
  private static final String[] IMAGES = {};
  private static final Color SPRITE_COLOR = Color.decode("#5E17EB");

  private static final int ARENA_TOP_GOAL = 10; // distance from wall considered unsafe
  private static final int ARENA_BOTTOM_GOAL = BattleBotArena.BOTTOM_EDGE - 26;
  private static final int BULLET_DODGE_RADIUS = 1000; // squared distance to dodge bullet

  private double targetX;
  private boolean isOscillatingUp;
  private double prevY = -1;
  private boolean isMovingVertically = false;

  private int targetBotId;
  private String targetBotName;

  private Message queuedMsg = Message.NONE;

  private static enum Message {
    NONE, NEW_TARGET
  }

  /**
   * iterates through all (alive) bots to find the nearest one,
   * then sets the target bot to the nearest one
   * 
   * @param me   your bot info
   * @param bots list of (alive) bots
   */
  private void updateTargetBot(BotInfo me, BotInfo[] bots) {
    BotInfo closest = null;
    double nearestDist = Double.MAX_VALUE;
    double x = me.getX(), y = me.getY();

    for (BotInfo e : bots) {
      if (e.getBotNumber() == me.getBotNumber())
        continue;

      double dx = x - e.getX();
      double dy = y - e.getY();
      double dist = dx * dx + dy * dy;

      if (dist < nearestDist) {
        closest = e;
        nearestDist = dist;
      }
    }

    targetBotId = closest.getBotNumber();
    targetBotName = closest.getName();
  }

  private int sendMessage(Message msg) {
    queuedMsg = msg;
    return BattleBotArena.SEND_MESSAGE;
  }

  private boolean isBotInArray(int id, BotInfo[] bots) {
    for (BotInfo bot : bots)
      if (id == bot.getBotNumber())
        return true;

    return false;
  }

  @Override
  public void newRound() {
    // clear last round's targets
    targetBotId = -1;
    targetBotName = null;
  }

  @Override
  public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
    double x = me.getX();
    double y = me.getY();

    // if no bot is targetted then choose the first one we see
    if (targetBotId == -1 || isBotInArray(targetBotId, deadBots)) {
      updateTargetBot(me, liveBots);
      // announce our new target ;)
      return sendMessage(Message.NEW_TARGET);
    }

    for (BotInfo e : liveBots) {
      // skip self
      if (e.getBotNumber() == me.getBotNumber())
        continue;

      if (e.getBotNumber() == targetBotId) {
        // update the target's posistion every frame
        targetX = e.getX();
      }

      // fire if bot in row/col
      if (shotOK) {
        // same row
        if (Math.abs(e.getY() - y) < RADIUS)
          return e.getX() < x ? BattleBotArena.FIRELEFT : BattleBotArena.FIRERIGHT;

        // same column
        if (Math.abs(e.getX() - x) < RADIUS)
          return e.getY() < y ? BattleBotArena.FIREUP : BattleBotArena.FIREDOWN;
      }
    }

    // dodge nearby bullets that are coming towards us
    for (Bullet b : bullets) {
      // if bullet outside radius just skip it
      double dx = x - b.getX(), dy = y - b.getY();
      if (dx * dx + dy * dy > BULLET_DODGE_RADIUS)
        continue;

      double bxv = b.getXSpeed();
      double byv = b.getYSpeed();

      // check if bullet is heading roughly toward us
      if ((bxv * dx + byv * dy) >= 0)
        continue;

      // bullet moving vertically
      if (Math.abs(byv) > Math.abs(bxv)) {
        // move left/right perpendicular to bullet's path
        return x < BattleBotArena.RIGHT_EDGE / 2 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
      }

      // bullet moving horizontally
      if (Math.abs(bxv) > Math.abs(byv)) {
        // move up/down perpendicular to bullet's path
        return y < BattleBotArena.BOTTOM_EDGE / 2 ? BattleBotArena.DOWN : BattleBotArena.UP;
      }

    }

    // go towards the horizontal target x Â± 2 units
    if (isMovingVertically && Math.abs(x - targetX) > 2) {
      isMovingVertically = !isMovingVertically;

      return x < targetX ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
    } else {
      isMovingVertically = !isMovingVertically;

      // go between the top and bottom of the arena
      if (y <= ARENA_TOP_GOAL && isOscillatingUp)
        isOscillatingUp = false;
      else if (y >= ARENA_BOTTOM_GOAL && !isOscillatingUp)
        isOscillatingUp = true;

      // if we haven't moved vertically in a frame, go the other direction
      if (prevY == y)
        isOscillatingUp = !isOscillatingUp;
      prevY = y;

      return isOscillatingUp ? BattleBotArena.UP : BattleBotArena.DOWN;
    }

  }

  @Override
  public void draw(Graphics g, int x, int y) {
    g.setColor(SPRITE_COLOR);
    g.fillOval(x, y, Bot.RADIUS * 2, Bot.RADIUS * 2);
  }

  @Override
  public String getName() {
    return "LB";
  }

  @Override
  public String getTeamName() {
    return "404 ;)";
  }

  @Override
  public String outgoingMessage() {
    switch (queuedMsg) {
      case NEW_TARGET:
        queuedMsg = Message.NONE;
        return targetBotName + ", you're cooked ;)";
      default:
        return null;
    }
  }

  @Override
  public void incomingMessage(int botNum, String msg) {
  }

  @Override
  public String[] imageNames() {
    return IMAGES;
  }

  @Override
  public void loadedImages(Image[] images) {
  }

}