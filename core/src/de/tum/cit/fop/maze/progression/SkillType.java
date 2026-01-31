package de.tum.cit.fop.maze.progression;

/**
 * Enumeration of all possible skill types in the game.
 * <p>
 * Each skill type corresponds to a specific upgrade or ability
 * that can be unlocked in the player's skill tree.
 */
public enum SkillType {
    /** Pushes enemies back upon attack. */
    THROW_BACK,

    /** Allows throwing two projectiles instead of one. */
    THROW_DOUBLE,

    /** Increases damage and terrifies enemies on slay. */
    SLAY_TERRIFY,

    /** Grants a critical strike chance on slay. */
    SLAY_CRITICAL,

    /** Stuns enemies when performing a stab attack. */
    STAB_IMMOBILIZE,

    /** Causes bleeding effect when performing a stab attack. */
    STAB_BLEED,

    /** Deals area-of-effect damage with a swing attack. */
    SWING_AOE,

    /** Enhanced area-of-effect damage with swing attack. */
    SWING_AOE_PLUS,

    /** Stuns enemies temporarily. */
    STUN,

    /** Starts or enhances combo chains. */
    START_COMBO,

    /** Increases the player's maximum stamina. */
    MORE_STAM
}
