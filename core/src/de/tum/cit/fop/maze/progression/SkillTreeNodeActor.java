package de.tum.cit.fop.maze.progression;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;

public class SkillTreeNodeActor extends Actor {

    private final SkillTreeNode node;
    private Runnable clickRunnable;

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

    public void onClick() {
        if (clickRunnable != null) clickRunnable.run();
    }

    public void setClickRunnable(Runnable r) { this.clickRunnable = r; }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        Gdx.gl20.glEnable(GL20.GL_BLEND);
        batch.setColor(node.isUnlocked() ? 1f : 0.3f, node.isUnlocked() ? 1f : 0.3f, node.isUnlocked() ? 1f : 0.3f, 1f);
        batch.draw(node.getTexture(), getX()+Gdx.graphics.getWidth()/2f-64, getY()-64, getWidth(), getHeight());
        batch.setColor(1,1,1,1);
    }

    public void animateUnlock() {

    }
}
