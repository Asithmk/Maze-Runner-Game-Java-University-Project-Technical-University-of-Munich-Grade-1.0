package de.tum.cit.fop.maze.progression;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;

public class DragReceivingImage extends Image {

    private final int index;
    private final Boosters b;


    public DragReceivingImage(TextureRegion region, int index, Boosters b) {
        super(region);
        this.b = b;
        this.index = index;
    }

    public void onDragReleased() {
        b.claim(index);
    }

}
