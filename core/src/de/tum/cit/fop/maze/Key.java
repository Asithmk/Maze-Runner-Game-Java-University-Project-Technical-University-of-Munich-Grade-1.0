package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Key extends StaticGameObject implements Touchable {
    private static final TextureRegion textureGau = new TextureRegion(new Texture(Gdx.files.internal("emptyGauntlet.png")));
    private static final TextureRegion textureRed=new TextureRegion(new Texture(Gdx.files.internal("red.png")));
    private static final TextureRegion textureYel=new TextureRegion(new Texture(Gdx.files.internal("yel3.png")));
    private static final TextureRegion texturePurp=new TextureRegion(new Texture(Gdx.files.internal("purp4.png")));
    private static final TextureRegion textureBlu=new TextureRegion(new Texture(Gdx.files.internal("blu5.png")));
    private static final TextureRegion textureGreen=new TextureRegion(new Texture(Gdx.files.internal("greenStone.png")));
    private static final TextureRegion textureOrange=new TextureRegion(new Texture(Gdx.files.internal("orangeStone.png")));
    private static final TextureRegion textureEmpty = new TextureRegion(new Texture(new Pixmap(1, 1, Pixmap.Format.RGBA8888)));





    private final TextureRegion active;


    /**
     * Default constructor for Key (objID 5)
     *
     * @param gameScreen : The screen, with which the object is associated
     * @param x          : The final x position
     * @param y          : The final y position
     */
    public Key(GameScreen gameScreen, int x, int y) {

        super(gameScreen, 5, false, x, y);
        active = getGameTexture(gameScreen.getCurrentKeyType());
//        if(x==1&&y==33){
//            this.active=textureRed;
//        }else if(x==35&&y==1){this.active=textureYel;}
//        else if(x==7&&y==38){this.active=texturePurp;}
//        else if(x==2&&y==14){this.active=textureBlu;}
//        else {this.active=textureGau;}
//        if(this.active==textureGau){
//            gameScreen.getHUD().setKeyMode(0);
//        }else {gameScreen.getHUD().setKeyMode(1);}
    }

    @Override
    public TextureRegion getTexture(long millis) {
        if(active!=textureGau){
            if((millis%700)<400){  //speed n freq
                return active;
            }else {return textureEmpty;}
        }
        return active;
    }

    @Override
    public void touch(DynamicGameObject obj) {
        if(obj instanceof Player player){
            player.pickupKey();
            gameScreen.removeStaticObjectFromGrid(this);
        }

    }


    public static TextureRegion getGameTexture(KeyType type) {
        return switch(type) {
            case Red -> textureRed;
            case Blue -> textureBlu;
            case Green -> textureGreen;
            case Orange -> textureOrange;
            case Purple -> texturePurp;
            case Yellow -> textureYel;
            case Gauntlet -> textureGau;
        };
    }


}
