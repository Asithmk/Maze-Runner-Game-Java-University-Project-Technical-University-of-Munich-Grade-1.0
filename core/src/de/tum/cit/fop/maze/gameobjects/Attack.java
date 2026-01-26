package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import de.tum.cit.fop.maze.GridPos;
import de.tum.cit.fop.maze.helpers.KeyBindings;


/**
 * Modelling one attack, coming from a {@link Fighter}.
 * Takes a specific time in which the attacked can parry by observing the attacker and predicting his moves
 * When parried, the attacked has an advantage, as his parry surprised the attacker who is now shocked. The attacked can use this to become the new attacker of the next attack
 * When not parried, the attacker is obviously on the better end of it. Increasing their combo for the next attack shortly after
 */
public class Attack {

    /**
     * The 4 types of attacks, need to be parried by their corresponding actions
     * Swing: Basic attack, a swing from right to left to slice through the opponents stomach. Parried when you can react fast enough
     * Slay: A strong attack, used to end the opponent with one single hit. Raise your sword to the maximum reach over your head and pull it down onto your enemies head. This attack takes a lot of time and cannot be performed when hit in the meantime.
     * Stab: A very bloody attack. Draw your sword back to gain some velocity and then push it forward into or even through the opponents body. This can leave a lot of blood and might make the opponent stand still out of shock.
     * Throw: When your opponent always is a step ahead on your sword attacks, throw at him with a stone, irritate him and use this surprise to your advantage ...
     */
    public enum AttackType {
        Swing,
        Slay,
        Stab,
        Throw
    }

    private final AttackType attack;
    private final float reactionTime;
    private final float damage;
    private final Fighter sender;
    private final Fighter receiver;

    private static final TextureRegion thanosSword = new TextureRegion(new Texture(Gdx.files.internal("thanosSword.png")));
    private static final TextureRegion throwable = new TextureRegion(new Texture(Gdx.files.internal("throwable.png")));

    private final static Color bgColor = new Color(0.2f,0.2f,0.2f,0.6f);
    private final static Color fgColor = new Color(0.7f,0.7f,0.7f,0.6f);


    private boolean cancelled = false;
    private float timePassed = 0f;

    /**
     * Creating a new attack
     * @param attack: The attack types which is used by the attacker
     * @param reactTime: The time the attack will take, i.e. the time in which the attacked can parry
     * @param damageMultiplier: The amount of damageMultiplier this attack will deal
     * @param sender: The attacker
     * @param receiver: The attacked
     */
    public Attack(AttackType attack, float reactTime, float damageMultiplier, Fighter sender, Fighter receiver) {
        Gdx.app.debug("FightingSystem",sender.toString()+" starts attack on "+receiver.toString()+ " of type "+attack+" leaving "+reactTime+" seconds to react. "+sender.getComboDescription());
        this.attack = attack;
        this.reactionTime = reactTime * getReactTimeModifier(attack);
        this.damage = damageMultiplier * getBaseDamage(attack);
        this.sender = sender;
        this.receiver = receiver;
    }

    /**
     * For actually following through with an attack, the attacked needs to be within a specific range. If the attacked moves away, then the attacker will not reach anymore.
     * @param gp1: Attacker pos
     * @param gp2: Attacked pos
     * @return Whether both positions are within a distance of 2 steps
     */
    public static boolean withinRange(GridPos gp1, GridPos gp2) {
        for (int i = 0; i<8; i++) {
            GridPos neighbor = gp1.neighbor(i);
            if (neighbor.equals(gp2)) return true;
            if (i<4) {
                GridPos neighborsNeighbor = neighbor.neighbor(i);
                if (neighborsNeighbor.equals(gp2)) return true;
            }
        }
        return false;
    }

    public static float getReactTimeModifier(AttackType type) {
        return switch(type) {
            case Slay -> 2.2f;
            case Stab -> 1.3f;
            case Swing -> 1.0f;
            case Throw -> 0.7f;
        };
    }

    /**
     * Determines the stamina used by the attacker to perform this attack
     * @param type: Attack type
     * @param trainingFactor: A factor from 0 to 1 measuring how trained the attacker is and how much stamina he will consume
     * @return The used amount of Stamina
     */
    public static float getStaminaUsage(AttackType type, float trainingFactor) {
        return switch(type) {
            case Swing -> (0.2f * (1.5f-trainingFactor));
            case Stab -> ((2.5f-trainingFactor)*0.2f);
            case Slay -> 1f;
            case Throw -> 0.1f*(2f-trainingFactor);
        };
    }

    public static float getBaseDamage(AttackType type) {
        return switch(type) {
            case Swing -> 15f;
            case Stab -> 18f;
            case Slay -> 30f;
            case Throw -> 8f;
        };
    }

    /**
     * Try to parry the attack with given parry-type i.e. attack-type
     * @param parryType: The parry performed
     * @param holdingParry: Whether the attacked was already holding the parry before the attack was even planed.
     * @return Whether the parry worked
     */
    public boolean parry(AttackType parryType, boolean holdingParry) {
        if (parryType == attack) {
            Gdx.app.debug("FightingSystem",receiver.toString()+" successfully parried attack of type "+attack+" from "+sender.toString()+"! Parrier had "+receiver.getComboDescription());
            sender.notifyParried();
            return true;
        }
        return false;
    }

    public void cancelAttack() {
        Gdx.app.debug("FightingSystem",sender.toString()+" cancelled attack on "+receiver.toString()+ " of type "+attack+".");
        receiver.removeAttacker(sender);
        cancelled = true;
    }


    /**
     * If still within range, the time which has passed is added and as soon as the attack is done, both fighters are notified about the results.
     * @param delta: Time passed since last frame
     */
    public void tick(float delta) {
        if (!withinRange(sender.getGridPos(),receiver.getGridPos())) {
            cancelAttack();
        }
        timePassed = Math.min(reactionTime,timePassed+delta);
        if (timePassed >= reactionTime) {
            cancelled = true;
            Gdx.app.debug("FightingSystem",sender.toString()+" successfully hit "+receiver.toString()+ " with a "+attack+" dealing "+damage+" damage! "+sender.getComboDescription());
            receiver.hit(sender, this);
            sender.notifyHitSuccess(this);
        }
    }

    /**
     * If a parry is performed successfully, the originally attacked fighter is now able to attack faster.
     * @return New reaction time bonus based for this parry
     */
    public float getReactionTimeBonus() {
        return ((timePassed)/reactionTime)/3f + 2/3f;
    }


    public boolean isCancelled() {return cancelled;}

    public float getDamage() {
        return damage;
    }

    public AttackType getAttackType() {return attack;}

    public float getProgress() {
        return timePassed/reactionTime;
    }

    public String getAttackDisplay() {
        return Input.Keys.toString(switch (attack) {
            case Slay -> KeyBindings.get(KeyBindings.KeyBind.SLAY);
            case Stab -> KeyBindings.get(KeyBindings.KeyBind.STAB);
            case Swing -> KeyBindings.get(KeyBindings.KeyBind.SWING);
            case Throw -> KeyBindings.get(KeyBindings.KeyBind.THROW);
        });
    }
    public String getParryDisplay() {
        return Input.Keys.toString(switch (attack) {
            case Slay -> KeyBindings.get(KeyBindings.KeyBind.COUNTER_SLAY);
            case Stab -> KeyBindings.get(KeyBindings.KeyBind.COUNTER_STAB);
            case Swing -> KeyBindings.get(KeyBindings.KeyBind.COUNTER_SWING);
            case Throw -> KeyBindings.get(KeyBindings.KeyBind.COUNTER_THROW);
        });
    }

    public Vector2 getDisplayPosVec() {
        float x = sender.getVisualX()-receiver.getVisualX();
        float y = sender.getVisualY()-receiver.getVisualY();
        Vector2 dir = new Vector2(x,y).nor();
        return new Vector2(sender.getVisualX(),sender.getVisualY()).mulAdd(dir,24f);
    }

    public Vector2 getDirection() {
        float x = receiver.getVisualX()-sender.getVisualX();
        float y = receiver.getVisualY()-sender.getVisualY() - 4f;
        Vector2 dir = new Vector2(x,y);
        return dir;
    }

    public void renderAttackSword(SpriteBatch batch) {
        final float percentageDisplayed = 0.6f;
        if (!isCancelled() && getProgress() > percentageDisplayed) {
            Vector2 dir = getDirection().nor();
            if (attack == AttackType.Swing) {

                float time = (getProgress()-percentageDisplayed)/(1-percentageDisplayed);
                float rot = (float) Math.PI/6 * ((time)-0.8f);
                dir.rotateRad(rot);

                batch.draw(thanosSword,
                        sender.getVisualX() + dir.x * 4,
                        sender.getVisualY()-4f + dir.y * 4,
                        0f,
                        0f,
                        280,
                        80,
                        0.1f,
                        0.1f,
                        (float)(rot/Math.PI*180+dir.angleDeg())
                );
            } else if (attack == AttackType.Stab) {

                float time = (getProgress()-percentageDisplayed+0.1f)/(1-percentageDisplayed+0.1f);
                float rot;
                if (time < 0.4) {
                    rot = (float)(Math.PI/12 * (time/0.5-1f));
                } else {
                    float adjustedTime = (time-0.4f)/0.6f;
                    rot = (float) (Math.PI/15 * Math.sin(adjustedTime*2*Math.PI)*Math.pow(2,-adjustedTime*3));
                }
                float offset = (float) (time < 0.6 ? -10f : (14f*(time-0.6)/0.4)-10f);
                dir.rotateRad(rot);
                batch.draw(thanosSword,
                        sender.getVisualX() + dir.x * offset,
                        sender.getVisualY()-4f + dir.y * offset,
                        0f,
                        0f,
                        280,
                        80,
                        0.1f,
                        0.1f,
                        (float)(rot/Math.PI*180+dir.angleDeg())
                );
            } else if (attack == AttackType.Throw) {

            }
        }
    }

    public void renderSlay(SpriteBatch batch) {
        final float percentageDisplayed = 0.3f;
        if (!isCancelled() && getProgress() > percentageDisplayed) {
            float time = (getProgress() - percentageDisplayed) / (1 - percentageDisplayed);
            float rot = (float) Math.PI / 6 * ((time) - 0.8f);
            Vector2 dir = getDirection().nor();
            dir.rotateRad(-0.9f * 3.1415926f);
            Vector2 axis = dir.cpy().rotateRad(-0.5f * 3.1415926f);
            Vector3 dir3d = new Vector3(dir.x, dir.y, 2f);
            dir3d.nor();
            dir3d.rotateRad(new Vector3(axis, 0f), (float) (Math.PI * (time * time) * 0.6f));
            Vector2 proj = new Vector2(dir3d.x, dir3d.y);
            float len = proj.len();

            batch.draw(thanosSword,
                    sender.getVisualX(),
                    sender.getVisualY() - 4f,
                    0f,
                    0f,
                    280,
                    80,
                    0.1f * len,
                    (1-time)*0.05f+0.02f,
                    (float) (rot / Math.PI * 180 + proj.angleDeg() - 30)
            );
        }
    }

    public void renderThrow(SpriteBatch batch) {
        final float percentageDisplayed = 0.35f;
        if (!isCancelled() && getProgress() > percentageDisplayed) {
            float time = (getProgress() - percentageDisplayed) / (1 - percentageDisplayed);
            float scale = 0.4f*(1f-4*(time-1)*time*0.2f);
            Vector2 dir = getDirection();
            final float backwardStart = 0.2f;
            float dist = (1+backwardStart)*time-backwardStart;
            batch.draw(throwable,
                    sender.getVisualX()+dir.x*dist-16,
                    sender.getVisualY()+dir.y*dist-16,
                    0f,
                    0f,
                    64,
                    64,
                    scale,
                    scale,
                    0
            );
        }
    }

    public void drawFont(BitmapFont font, SpriteBatch batch) {
        if (!isCancelled()) {
            String text = sender instanceof Player ? getAttackDisplay() : getParryDisplay();
            Color c = sender instanceof Player ? Color.GREEN : Color.RED;
            font.setColor(c);
            GridPos gp = sender.getGridPos();
            Vector2 pos = getDisplayPosVec();
            font.draw(batch, text,
                    pos.x-6f,
                    pos.y + font.getCapHeight() / 2f
            );
        }
    }

    public void drawArc(ShapeRenderer shapeRenderer) {
        if (!isCancelled()) {
            GridPos gp = sender.getGridPos();
            Vector2 pos = getDisplayPosVec();
            shapeRenderer.setColor(bgColor);
            shapeRenderer.circle(pos.x,pos.y,18);
            shapeRenderer.setColor(fgColor);
            shapeRenderer.arc(pos.x,pos.y,16,90,-getProgress()*360f,20);

        }
    }

    public Fighter getSender() {return sender;}
    public Fighter getReceiver() {return receiver;}


}
