package de.tum.cit.fop.maze.gameobjects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.GameScreen;

public class IronManShieldTrap extends Trap {
    private final TextureRegion texture;
    private float cooldown = 0;
    private final float COOLDOWN_TIME = 1.0f;

    public IronManShieldTrap(GameScreen gameScreen, int x, int y) {

        super(gameScreen, x, y);
        this.usesLeft = -1;
        this.damageTickTime = -1.0f;
        texture = new TextureRegion(new Texture(Gdx.files.internal("ironman.png")));
    }

    @Override
    public TextureRegion getTexture(long millis) {
        return texture;
    }

    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(texture, getIntX() * FieldManager.CELL_SIZE, getIntY() * FieldManager.CELL_SIZE, FieldManager.CELL_SIZE, FieldManager.CELL_SIZE);
    }

    @Override
    public void touch(DynamicGameObject obj) {
         }

    public void update(float delta) {
        if (cooldown > 0) cooldown -= delta;

        Player player = gameScreen.getPlayer();
        if (player != null && player.getIntX() == this.getIntX() &&
                player.getIntY() == this.getIntY() && cooldown <= 0 &&
        !player.isMoving()) {
            triggerBeam(player);
        }
    }

    private void triggerBeam(Player player) {
        cooldown = COOLDOWN_TIME;
        gameScreen.spawnWhiteBeam(this.getIntX(), this.getIntY());
        player.takeDamage(10);
        Gdx.app.log("STARK_TECH", "Shield Trap Activated!");
    }
}
