package de.tum.cit.fop.maze;


import com.badlogic.gdx.Gdx;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * A Fighter is an advances movable object, who is able to fight. But with fighting also comes pain ...
 * There can always only be one attack active and after each attack there is a small cooldown at least
 */
public abstract class Fighter extends DynamicGameObject implements Sufferable {

    // ToDO: Make based on inventory and player progress / enemy level / difficulty

    public static final float emptyAttackPenalty = 1.5f;
    public static final float standardAttackCoolDown = 0.5f; // ToDo: make visible for the player
    public static final float parryStun = 1.8f;
    public static final float standardReactionTime = 0.6f;



    private float reactionTimeBonus = 1.0f;

    private int combo = 0;
    private float comboDecay = 0f;

    private Attack outgoingAttack;
    private List<Fighter> parriableAttackers = new LinkedList<>();
    private float attackCooldown = 0f;


    private Map<Attack.AttackType,Float> cooldowns = new HashMap<>(); // ToDO: actually use it


    /**
     * Default Constructor with basic parameters that need to be passed to super class
     *
     * @param gameScreen   : GameScreen with which the DynamicGameObject is associated
     * @param objId        : The id w.r.t. the given id to object table
     * @param hasCollision : If the dynamic game object can collide with other objects
     * @param x            : the initial x position
     * @param y            : the initial y position
     */
    public Fighter(GameScreen gameScreen, int objId, boolean hasCollision, int x, int y) {
        super(gameScreen, objId, hasCollision, x, y);
        for (Attack.AttackType type : Attack.AttackType.values()) {
            cooldowns.put(type,0.0f);
        }
    }

    /**
     * Sometimes it is not wise to attack someone ({@link Enemy})
     * @param f: the fighter that could be attacked
     * @return whether this fighter would attack
     */
    public boolean wouldAttack(Fighter f) {
        return true;
    }

    /**
     * Called whenever a new attack should be launched.
     * @param type: The type of the attack
     */
    public void startAttack(Attack.AttackType type) {
        if ((outgoingAttack == null || outgoingAttack.isCancelled()) && attackCooldown<=0f && cooldowns.get(type)<=0) {
            List<Fighter> attackOptions = new LinkedList<>();
            for (int i = 0; i<4; i++) {
                GridPos neighbor = this.getGridPos().neighbor(i);
                if (gameScreen.getObjAt(neighbor) instanceof Fighter fighter && wouldAttack(fighter)) {
                    attackOptions.add(fighter);
                }
            }
            if (attackOptions.isEmpty()) {
                reactionTimeBonus = 1f;
                attackCooldown = emptyAttackPenalty;
                Gdx.app.debug("FightingSystem",this+" tried to "+type+", but could not reach anything.");
            }
            else {
                Fighter target = attackOptions.get(0); // ToDo: Change to target locking system or similar
                outgoingAttack = new Attack(type, standardReactionTime *calcReactionTimeBonus(),15f+getCombo(),this,target);
                target.registerAttacker(this);
            }
        }
    }

    /**
     * Called when an attack should be parried
     * @param type: The parry type
     * @param holdingParry: Whether the fighter was already prepared and holding the parry before
     * @return whether the parry worked
     */
    public boolean parryAttack(Attack.AttackType type, boolean holdingParry) {
        for (Fighter f : parriableAttackers) {
            Attack attack = f.getCurrentAttack();
            if (attack != null) {
                if (attack.parry(type,holdingParry)) {
                    if (!holdingParry) {
                        reactionTimeBonus = Math.min(attack.getReactionTimeBonus(),reactionTimeBonus);
                    }
                    increaseCombo(Math.max(f.getCombo(),1));
                    parriableAttackers.remove(f);
                    return true;
                }
            }
        }
        if (!parriableAttackers.isEmpty()) {
            reactionTimeBonus = 1f;
            parriableAttackers.clear();
        }
        return false;
    }

    /**
     * Called from the current attack, when the attacked has successfully parried. This is unexpected for the fighter and therefor he is stunned, loses some combo and speed for the next attacks
     */
    public void notifyParried() {
        attackCooldown = Math.max(attackCooldown,parryStun);
        comboPenalty();
        reactionTimeBonus *= 1.2f;
        reactionTimeBonus = Math.min(reactionTimeBonus,1f);
        cancelAttack();
    }


    public void cancelAttack() {
        if (outgoingAttack == null) {
            Gdx.app.error("FightingSystem",this+" wanted to cancel attack, but there was no attack to be canceled.");
        }else {
            outgoingAttack.cancelAttack();
        }
    }

    public Attack getCurrentAttack() {
        return outgoingAttack;
    }

    public void registerAttacker(Fighter fighter) {
        if (!parriableAttackers.contains(fighter))
            parriableAttackers.add(fighter);
    }

    public void removeAttacker(Fighter fighter) {
        parriableAttackers.remove(fighter);
    }

    /**
     * Called when an attack came to an end. Damaging the fighter and making him loose combo
     * @param fighter: The attacker
     * @param attack: Incoming attack
     */
    public void hit(Fighter fighter, Attack attack) {
        removeAttacker(fighter);
        comboPenalty();
        takeDamage((int)attack.getDamage());
    }

    /**
     * An attack from this fighter worked out, increasing combo but setting a short cooldown to prepare for the next attack
     * @param attack
     */
    public void notifySuccess(Attack attack) {
        attackCooldown = standardAttackCoolDown;
        increaseCombo(1);
    }

    /**
     * The higher the combo, the faster it decreases again
     */
    public void comboPenalty() {
        int comboDiff = combo*2/3;
        combo = Math.max(combo-Math.max(comboDiff,5),0);
    }

    public float calcReactionTimeBonus() {
        final float STANDARD_MIN_REACT_TIME = 0.7f;

        float minVal = reactionTimeBonus*STANDARD_MIN_REACT_TIME;
        return (float) ((1-minVal)*Math.pow(1.05,-getCombo()*2)) + minVal;
    }

    /**
     * Decrease cooldown counters and tick an outgoing attack if existing
     * @param delta: Time passed since last frame
     */
    public void tick(float delta) {
        attackCooldown = Math.max(attackCooldown-delta,0);
        if (getCombo() > 0) {
            comboDecay += delta;
        }

        if (outgoingAttack != null && !outgoingAttack.isCancelled()) {
            outgoingAttack.tick(delta);
        }
    }

    public String getComboDescription() {
        return "Combo: "+getCombo()+" timeFactor: "+calcReactionTimeBonus() + " timeBonus: "+reactionTimeBonus;
    }

    public void increaseCombo(int amount) {
        comboDecay = 0f;
        combo += amount;
    }

    /**
     * This calculated the decayed combo. After a few seconds not being in the fight, the combo is lost and need to be rebuilt.
     * @return Actual possibly decayed combo
     */
    public int getCombo() {
        final float DECAY_START = 4f;

        float mod_comboDecay = comboDecay-DECAY_START;

        if (mod_comboDecay < 0) {
            return combo;
        } else {
            int actualCombo = combo - (int)((mod_comboDecay)*(mod_comboDecay)/4f);
            if (actualCombo <= 0) {
                actualCombo = 0;
                combo = 0;
                comboDecay = 0f;
                reactionTimeBonus = 1f;
            }
            return actualCombo;
        }
    }

    public abstract float getVisualX();
    public abstract float getVisualY();
}
