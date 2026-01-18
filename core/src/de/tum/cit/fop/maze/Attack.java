package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;


/**
 * Modelling one attack, coming from a {@link Fighter}.
 * Takes a specific time in which the attacked can parry by observing the attacker and predicting his moves
 * When parried, the attacked has an advantage, as his parry surprised the attacker who is now shocked. The attacked can use this to become the new attacker of the next attack
 * When not parried, the attacker is obviously on the better end of it. Increasing their combo for the next attack shortly after
 */
public class Attack {

    /**
     * The 4 types of attacks, need to be parried by their corresponding actions
     */
    public enum AttackType {
        Swing,
        Slay,
        Stab,
        Throw
    } // ToDO: Make AttackTypes more distinct

    private final AttackType attack;
    private final float reactionTime;
    private final float damage;
    private final Fighter sender;
    private final Fighter receiver;

    private final static Color bgColor = new Color(0.2f,0.2f,0.2f,0.6f);
    private final static Color fgColor = new Color(0.7f,0.7f,0.7f,0.6f);


    private boolean cancelled = false;
    private float timePassed = 0f;

    /**
     * Creating a new attack
     * @param attack: The attack types which is used by the attacker
     * @param reactTime: The time the attack will take, i.e. the time in which the attacked can parry
     * @param damage: The amount of damage this attack will deal
     * @param sender: The attacker
     * @param receiver: The attacked
     */
    public Attack(AttackType attack, float reactTime, float damage, Fighter sender, Fighter receiver) {
        Gdx.app.setLogLevel(3);
        Gdx.app.debug("FightingSystem",sender.toString()+" starts attack on "+receiver.toString()+ " of type "+attack+" leaving "+reactTime+" seconds to react. "+sender.getComboDescription());
        this.attack = attack;
        this.reactionTime = reactTime;
        this.damage = damage;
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
            sender.notifySuccess(this);
            // damage and end
        }
    }

    /**
     * If a parry is performed successfully, the originally attacked fighter is now able to attack faster.
     * @return New reaction time bonus based for this parry
     */
    public float getReactionTimeBonus() {
        System.out.println("Reacted fast: "+timePassed/reactionTime);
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
        return switch (attack) {
            case Slay -> "Q";
            case Stab -> "W";
            case Swing -> "E";
            case Throw -> "R";
        };
    }
    public String getParryDisplay() {
        return switch (attack) {
            case Slay -> "A";
            case Stab -> "S";
            case Swing -> "D";
            case Throw -> "F";
        };
    }

    public void drawFont(BitmapFont font, SpriteBatch batch) {
        if (!isCancelled()) {
            String text = sender instanceof Player ? getAttackDisplay() : getParryDisplay();
            Color c = sender instanceof Player ? Color.GREEN : Color.RED;
            font.setColor(c);
            GridPos gp = sender.getGridPos();
            font.draw(batch, text,
                    gp.x() * FieldManager.CELL_SIZE-6f,
                    gp.y() * FieldManager.CELL_SIZE + font.getCapHeight() / 2f
            );
        }
    }

    public void drawArc(ShapeRenderer shapeRenderer) {
        if (!isCancelled()) {
            GridPos gp = sender.getGridPos();
            shapeRenderer.setColor(bgColor);
            shapeRenderer.circle(gp.x()*FieldManager.CELL_SIZE,gp.y()* FieldManager.CELL_SIZE,18);
            shapeRenderer.setColor(fgColor);
            shapeRenderer.arc(gp.x()*FieldManager.CELL_SIZE,gp.y()* FieldManager.CELL_SIZE,16,90,-getProgress()*360f,20);

        }
    }


}
