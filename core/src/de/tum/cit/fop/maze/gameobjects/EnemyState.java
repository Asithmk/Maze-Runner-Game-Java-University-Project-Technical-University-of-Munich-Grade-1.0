package de.tum.cit.fop.maze.gameobjects;

/**
 * The {@code EnemyState} enum represents the possible behavioral states
 * of an enemy in the game.
 * <p>
 * These states are used to control the enemy's logic and animations
 * during gameplay, such as idling, moving, and attacking.
 */
public enum EnemyState {

    /** Enemy is standing still and not performing any action */
    IDLE,

    /** Enemy is moving, typically patrolling or chasing the player */
    WALK,

    /** Enemy is performing an attack action */
    ATTACK
}
