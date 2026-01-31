package de.tum.cit.fop.maze.progression;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;

/**
 * Represents a visual actor for a {@link SkillTreeNode} in the skill tree UI.
 * <p>
 * Each node actor displays the skill's icon and can respond to clicks. The
 * icon's appearance changes depending on whether the skill is unlocked.
 */
public class SkillTreeNodeActor extends Actor {

    /** The skill tree node represented by this actor. */
    private final SkillTreeNode node;

    /** A runnable that executes when this actor is clicked. */
    private Runnable clickRunnable;

    /**
     * Constructs a new SkillTreeNodeActor for the given skill tree node.
     * <p>
     * Sets the actor's position based on the node's coordinates and
     * attaches an input listener to handle click events.
     *
     * @param node the skill tree node this actor represents
     */
    public SkillTreeNodeActor(SkillTreeNode node) {
        this.node = node;
        setBounds(node.getPosition().x, node.getPosition().y, 64, 64);

        addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (clickRunnable != null) clickRunnable.run();
                return true;
            }
        });
    }

    /**
     * Programmatically triggers the click action for this actor.
     */
    public void onClick() {
        if (clickRunnable != null) clickRunnable.run();
    }

    /**
     * Sets the {@link Runnable} to be executed when this actor is clicked.
     *
     * @param r the action to run on click
     */
    public void setClickRunnable(Runnable r) {
        this.clickRunnable = r;
    }

    /**
     * Draws the skill node icon.
     * <p>
     * If the node is unlocked, it is drawn at full brightness. If it is locked,
     * the icon is dimmed to 30% brightness.
     *
     * @param batch       the batch used for drawing
     * @param parentAlpha the parent alpha (opacity)
     */
    @Override
    public void draw(Batch batch, float parentAlpha) {
        Gdx.gl20.glEnable(GL20.GL_BLEND);
        batch.setColor(node.isUnlocked() ? 1f : 0.3f, node.isUnlocked() ? 1f : 0.3f, node.isUnlocked() ? 1f : 0.3f, 1f);
        batch.draw(node.getTexture(), getX()+Gdx.graphics.getWidth()/2f-64, getY()-64, getWidth(), getHeight());
        batch.setColor(1,1,1,1);


        float brightness = node.isUnlocked() ? 1f : 0.3f;
        batch.setColor(brightness, brightness, brightness, 1f);

        batch.draw(
                node.getTexture(),
                getX() + Gdx.graphics.getWidth() / 2f - 64,
                getY() - 64,
                getWidth(),
                getHeight()
        );

        batch.setColor(1, 1, 1, 1);
    }

    /**
     * Animates the unlocking of this skill node.
     * <p>
     * Currently unimplemented, but can be used to add a visual effect
     * when the player unlocks the skill.
     */
    public void animateUnlock() {
        // TODO: Implement unlock animation (e.g., scaling, glowing)
    }
}
