package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Player extends DynamicGameObject {

    public Player(int objId, boolean hasCollision, float x, float y, float sizeX, float sizeY) {
        super(objId, hasCollision, x, y, sizeX, sizeY);
    }

    @Override
    public TextureRegion getTexture(long millis) {
        return null;
    }
}
