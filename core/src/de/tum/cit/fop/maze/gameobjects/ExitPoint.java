package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.GameScreen;


public class ExitPoint extends StaticGameObject {

    private static final TextureRegion texture = new TextureRegion(new Texture(Gdx.files.internal("basictiles.png")), 16, 16, 16, 16);

    private final ParticleEffect portalEffect;
    private boolean portalOpened = false;

    public ExitPoint(GameScreen gameScreen, int x, int y) {
        super(gameScreen, 2, true, x, y);

         portalEffect = new ParticleEffect();
        portalEffect.load(Gdx.files.internal("portal.p"), Gdx.files.internal(""));

         portalEffect.setPosition(
                (x + 0.5f) * FieldManager.CELL_SIZE,
                (y + 0.5f) * FieldManager.CELL_SIZE
        );
    }

    /**
     * Call this from your GameScreen's render loop or update logic
     */
    public void update(float delta, Player player) {
        if (player == null) return;
        if (portalOpened && player.getGridPos().equals(this.getGridPos())) {
            gameScreen.exitMaze();    }
        if (!portalOpened && player.hasKey()) {
            portalOpened = true;
            portalEffect.start();
        }

        if (portalOpened) {
            portalEffect.update(delta);
        }
    }

    /**
     * Draw the portal on top of the exit tile
     */
    public void drawPortal(SpriteBatch batch) {
        if (portalOpened) {
            float cellSize = FieldManager.CELL_SIZE;
            Texture voidTex = gameScreen.getBlackCircleTexture();

            if (voidTex != null) {
                 float targetSize = 72f;

                 float x = getIntX() * cellSize - (targetSize - cellSize) / 2f;
                float y = getIntY() * cellSize - (targetSize - cellSize) / 2f;

                batch.setColor(Color.WHITE);
                batch.draw(voidTex, x, y, targetSize, targetSize);
            }


            float centerX = getIntX() * cellSize + (cellSize / 2f);
            float centerY = getIntY() * cellSize + (cellSize / 2f);
            portalEffect.setPosition(centerX, centerY);
            portalEffect.draw(batch);
        }
    }

    @Override
    public TextureRegion getTexture(long millis) {
        return texture;
    }


    public void dispose() {
        portalEffect.dispose();
    }

    @Override
    public void draw(SpriteBatch batch) {
        super.draw(batch);
        drawPortal(batch);
    }
}