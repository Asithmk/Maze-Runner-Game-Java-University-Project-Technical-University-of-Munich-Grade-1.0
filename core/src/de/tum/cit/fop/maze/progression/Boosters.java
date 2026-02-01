package de.tum.cit.fop.maze.progression;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.Lobby;
import de.tum.cit.fop.maze.MazeRunnerGame;

import java.util.*;
import java.util.List;


/**
 * The Boosters class handles the complete Booster loadout and Lootbox functionality
 */
public class Boosters implements Screen {

    private static final int MAX_SELECTED_COUNT = 5;

    private final MazeRunnerGame game;
    private final List<BoosterCardPile> allBoosters;

    private final List<BoosterCardPile> selectedBoosters;

    private final Stage stage;
    private Button backButton;
    private Image lootboxButton;
    private Table invTable;
    private Table mainTable;
    private Table selectedTable;
    private Table pageTable;
    private Label pageNumberLabel;
    private ScrollPane invScrollPane;
    private ScrollPane selScrollPane;
    private TextButton buyWithResource;
    private Button confirmBuyWithBoosters;
    private Label essenceLabel;
    private BitmapFont pressSpaceFont;

    private int numColumns = -1;
    private int numRows = -1;
    private int unlockedSelected = 1;

    private static final int PADDING_TOP = 100;
    private static final int PADDING_BOTTOM = 200;

    private final List<Image> blancList = new ArrayList<>();

    private BoosterCardPile draggedCard = null;
    private Vector2 dragPos;
    private int claimed = -1;
    private Image backgroundOverlay;
    private Texture backgroundTexture;
    private Image backgroundImage;
    private Lobby lobby;



    /**
     * Models the screen state
     */
    private enum Mode {
        /**
         * In Loadout mode, the user can select up to five boosters, which will be active during gameplay
         */
        LOADOUT,
        /**
         * In Lootbox mode, the user can puy lootboxes and view the addicting opening
         */
        LOOTBOX
    }
    private Mode currentMode = Mode.LOADOUT;

    private final List<Lootbox> lootboxes = new ArrayList<>();
    private int currentLootbox = -1;
    private final BoosterCardPile[] lootboxSelectedCards = new BoosterCardPile[2];

    private enum AnimationState {
        OFF,
        STARTED,
        SPACE_PRESSED,
        SHOWING
    }

    private AnimationState currentAnimState = AnimationState.OFF;
    private final Texture transparentScreen;
    private static final float ANIMATION_AFTER_SPACE = 5f;
    private float animationTimeLeft = ANIMATION_AFTER_SPACE;
    private float spawnCooldown = 0f;
    private final LinkedList<BoosterCardPile> flyingCards = new LinkedList<>();
    private final Map<BoosterCardPile,Float> flyingCardsXMap = new HashMap();
    private BoosterCardPile wonCard;
    private int currAnimLootbox = -1;

    private final Random rng = new Random();



    public Boosters(MazeRunnerGame game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());
        allBoosters = new ArrayList<>();
        selectedBoosters = new ArrayList<>();
        allBoosters.add(new BoosterCardPile(BoosterCardPile.BoosterType.SPEED, BoosterCardPile.BoosterQuality.COMMON));
        setCardInSelectedArray(allBoosters.get(0),0);
        Pixmap map = new Pixmap(1,1, Pixmap.Format.RGBA8888);
        map.setColor(0.2f,0.2f,0.2f,0.9f);
        map.fill();
        transparentScreen = new Texture(map);
        map.dispose();
        this.lobby = new Lobby(game);

        setupLootboxes();
        updateStats();
        setupMenu();
    }

    /**
     * Update the count of activated lootboxes and loadout slots
     */
    public void updateStats() {
        unlockedSelected = game.getPlayerProgression().getLevel()/15 +2;
        int numUnlockedBoxes = game.getPlayerProgression().getLevel()/10 +1;
        int i = 0;
        for (Lootbox l : lootboxes) {
            l.setUnlocked(i++<numUnlockedBoxes);
        }

    }

    /**
     * For serializing the game state
     * @return An array representing all booster cards the player has
     */
    public int[][] toBoosterArray() {
        int[][] arr = new int[BoosterCardPile.BoosterType.values().length][BoosterCardPile.BoosterQuality.values().length];
        for (int i = 0; i<arr.length; i++) {
            int size = arr[i].length;
            for (int j = 0; j<size; j++) {
                arr[i][j] = 0;
            }
        }
        for (BoosterCardPile card : allBoosters) {
            arr[BoosterCardPile.typeIndex(card.getType())][BoosterCardPile.qualIndex(card.getQuality())] = card.getCount();
        }
        return arr;
    }

    /**
     * For serializing the game state
     * @return An array with type and quality of each box in the loadout (column and row for the toBoosterArray)
     */
    public int[] toSelBoosterArray() {
        int[] arr = new int[selectedBoosters.size()*2];
        int i=0;
        for (BoosterCardPile card : selectedBoosters) {
            if (card == null) {
                arr[i]=-1;
                arr[i+1]=-1;
            } else {
                arr[i]=BoosterCardPile.typeIndex(card.getType());
                arr[i+1]=BoosterCardPile.qualIndex(card.getQuality());
            }
            i+=2;
        }
        return arr;
    }

    public BoosterCardPile findBooster(BoosterCardPile.BoosterType type, BoosterCardPile.BoosterQuality qual) {
        for (BoosterCardPile card : allBoosters) {
            if (card.getType() == type && card.getQuality() == qual) {
                return card;
            }
        }
        return null;
    }

    /**
     * Loads the boosters and loadout from previously serialized arrays
     * @param game: For Boosters constructor
     * @param all: 2D-Array representing all boosters
     * @param selected: Array representing selected loadout
     * @return new instance of Boosters which has the given configuration w.r.t the available boosters
     */
    public static Boosters fromArrays(MazeRunnerGame game, int[][] all, int[] selected) {
        Boosters b = new Boosters(game);
        if (all != null && selected != null) {
            b.allBoosters.clear();
            b.selectedBoosters.clear();
            for (int i = 0; i<all.length; i++) {
                int size = all[i].length;
                for (int j = 0; j<size; j++) {
                    int count = all[i][j];
                    if (count > 0) {
                        b.allBoosters.add(new BoosterCardPile(BoosterCardPile.BoosterType.fromIdx(i), BoosterCardPile.BoosterQuality.fromIdx(j),count));
                    }
                }
            }
            for (int x = 0; x<selected.length-1; x+=2) {
                int i = selected[x];
                int j = selected[x+1];
                BoosterCardPile selCard = null;
                if (i>=0 && j>=0 && i<all.length) {
                    selCard = b.findBooster(BoosterCardPile.BoosterType.fromIdx(i),BoosterCardPile.BoosterQuality.fromIdx(j));
                    b.setCardInSelectedArray(selCard,x/2);
                }
            }
        }
        b.layoutSelected();
        b.layoutInventory();
        return b;
    }

    /**
     * For the gui, add lootboxes in order
     */
    public void setupLootboxes(){
        lootboxes.add(new Lootbox(BoosterCardPile.BoosterQuality.COMMON));
        lootboxes.add(new Lootbox(BoosterCardPile.BoosterQuality.UNCOMMON));
        lootboxes.add(new Lootbox(BoosterCardPile.BoosterQuality.RARE));
        lootboxes.add(new Lootbox(BoosterCardPile.BoosterQuality.EPIC));
        lootboxes.add(new Lootbox(BoosterCardPile.BoosterQuality.LEGENDARY));
    }

    public void toggleMode() {
        currentMode = currentMode == Mode.LOOTBOX ? Mode.LOADOUT : Mode.LOOTBOX;
        clearAllSelected_lootbox();
        layoutInventory();
        layoutSelected();
        lootboxButton.setDrawable(new TextureRegionDrawable(new Texture(Gdx.files.internal(currentMode == Mode.LOOTBOX ? "LoadoutIcon.png" : "lootboxIcon.png"))));
        lootboxButton.layout();
    }

    /**
     * Called when a lootbox animation is started. Resets animation parameters and starts by setting currentAnimState
     */
    public void startLootboxAnimation() {
        animationTimeLeft = ANIMATION_AFTER_SPACE;
        currentAnimState = AnimationState.STARTED;
        clearAllSelected_lootbox();
        currAnimLootbox = currentLootbox;
        currentLootbox = -1;
        spawnCooldown = 0.2f;
        layoutSelected();
        layoutInventory();
    }

    /**
     * Determines the cost per Lootbox
     * @param i: given index of lootbox
     * @return Cost per given lootbox
     */
    public int lootBoxEssenceCost(int i) {
        return 3<<i;
    }

    public void buyLootbox_resource() {
        game.getPlayerProgression().payEssence(lootBoxEssenceCost(currentLootbox));
        startLootboxAnimation();
    }
    public void buyLootbox_cards() {
        removeCard(lootboxSelectedCards[0]);
        removeCard(lootboxSelectedCards[1]);
        startLootboxAnimation();
    }

    /**
     * When buying a lootbox from cards, the cards need to be removed
     * @param card
     */
    public void removeCard(BoosterCardPile card) {
        if (card == null) return;
        card.reduceCount();
        if (card.getCount() == 0) {
            allBoosters.remove(card);
        }
        int cardsLeft = card.getCount();
        for (BoosterCardPile c2 : selectedBoosters) {
            if (c2 == card) {
                cardsLeft--;
            }
        }
        if (cardsLeft < 0) {
            for (int i = selectedBoosters.size()-1; i>=0 ; i--) {
                if (selectedBoosters.get(i) == card) {
                    selectedBoosters.set(i,null);
                    break;
                }
            }
        }

    }

    public void addCard(BoosterCardPile card) {
        for (BoosterCardPile c2 :allBoosters) {
            if (c2.getQuality() == card.getQuality() && c2.getType() == card.getType()) {
                c2.increaseCount();
                return;
            }
        }
        allBoosters.add(card);
        game.getPlayerProgression().save();
    }

    public boolean hasTwoCardsSelected_lootbox() {
        for (BoosterCardPile b : lootboxSelectedCards) {
            if (b == null) {
                return false;
            }
        }
        return true;
    }

    public void updateLootboxBuyGUI() {
        boolean rightMode = currentMode == Mode.LOOTBOX && currentLootbox >= 0;
        buyWithResource.setVisible(rightMode && lootBoxEssenceCost(currentLootbox) <= game.getPlayerProgression().getEssenceAmount());
        confirmBuyWithBoosters.setVisible(rightMode && hasTwoCardsSelected_lootbox());
        essenceLabel.setVisible(currentMode == Mode.LOOTBOX);
        essenceLabel.setText(""+game.getPlayerProgression().getEssenceAmount());
        buyWithResource.setText("Buy for: "+lootBoxEssenceCost(currentLootbox));
    }

    public void setupMenu() {



            backgroundTexture = new Texture(Gdx.files.internal("NewBack_.png"));
            backgroundImage = new Image(backgroundTexture);
            backgroundImage.setFillParent(true);
            stage.addActor(backgroundImage);


            mainTable = new Table();
            mainTable.setFillParent(true);


            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(0f, 0f, 0f, 0.5f);
            pixmap.fill();
            Texture overlayTexture = new Texture(pixmap);
            pixmap.dispose();

            backgroundOverlay = new Image(overlayTexture);
            backgroundOverlay.setFillParent(true);
            stage.addActor(backgroundOverlay);


            mainTable = new Table();
            mainTable.setFillParent(true);

            mainTable = new Table();
        mainTable.setFillParent(true);
        backButton = new TextButton("Back",lobby.getSkin());
        backButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                game.goToLobby();
            }
        });

        lootboxButton = new Image(new TextureRegionDrawable(new Texture(Gdx.files.internal("lootboxIcon.png"))));
        lootboxButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                toggleMode();
            }
        });



        selectedTable = new Table();
        mainTable.top().padTop(PADDING_TOP).padLeft(50).padRight(50);
        selScrollPane = new ScrollPane(selectedTable);
        selScrollPane.setScrollingDisabled(false,true);
        selScrollPane.setScrollbarsVisible(true);



        mainTable.add(selScrollPane).minHeight(BoosterCardPile.SIZE);
        mainTable.row();
        Pixmap m = new Pixmap(1,2, Pixmap.Format.RGBA8888);
        m.setColor(Color.LIGHT_GRAY);
        m.fill();

        Image separator = new Image(new Texture(m));

        mainTable.add(separator).padTop(20).growX();
        mainTable.row();

        Table t = new Table();
        t.add(backButton).padTop(20).padLeft(50);
        t.setFillParent(true);
        t.top().left();

        Table t2 = new Table();
        t2.add(lootboxButton).padTop(20).padRight(20);
        t2.setFillParent(true);
        t2.top().right();

        buyWithResource = new TextButton("Pay 32 essence", game.getButtonSkin());
        buyWithResource.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                buyLootbox_resource();
            }
        });
        confirmBuyWithBoosters = new TextButton("Pay cards",game.getButtonSkin());
        confirmBuyWithBoosters.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                buyLootbox_cards();
            }
        });
        essenceLabel = new Label(""+game.getPlayerProgression().getEssenceAmount(),game.getButtonSkin());
        essenceLabel.setFontScale(2.5f);
        Table t3 = new Table();
        t3.add(buyWithResource).maxWidth(110);
        t3.add(essenceLabel).padLeft(10);
        t3.add(confirmBuyWithBoosters).padLeft(10).maxWidth(110);
        t3.top().padTop(20);
        t3.setFillParent(true);

        invTable = new Table();

        invScrollPane = new ScrollPane(invTable);
        invScrollPane.setScrollingDisabled(true,false);
        invScrollPane.setFlickScroll(false);

        mainTable.add(invScrollPane).padTop(20);

        stage.addActor(mainTable);
        stage.addActor(t);
        stage.addActor(t2);
        stage.addActor(t3);

        fillBlancBuffer(5);

        layoutSelected();

        pressSpaceFont = new BitmapFont();

        stage.addListener(new InputListener() {
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (draggedCard != null && button == 0) {
                    stopDragging();
                }
                super.touchUp(event, x, y, pointer, button);
            }

            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == Input.Keys.SPACE) stopAnimation();
                return super.keyDown(event, keycode);
            }
        });

    }

    /**
     * Starting drag and drop of cards in Loadout mode
     * @param card: Card to drag
     * @param x: X-Position where drag started
     * @param y: Y-Position where drag started
     */
    public void dragCard(BoosterCardPile card, float x, float y) {
        if (draggedCard == null && currentMode == Mode.LOADOUT && !game.hasRunningGame()) {
            draggedCard = card;
            dragPos = new Vector2(x,y);
            claimed = -1;
            layoutInventory();

        }
    }

    public void setCardInSelectedArray(BoosterCardPile card, int idx) {
        if (selectedBoosters.size() > idx) {
            BoosterCardPile beforeCard = selectedBoosters.get(idx);
            if (beforeCard != null) {
                beforeCard.reduceSelected();
            }
            selectedBoosters.set(idx,card);
        } else {
            for (int i = 0; i< idx-selectedBoosters.size(); i++) {
                selectedBoosters.add(null);
            }
            selectedBoosters.add(idx,card);
        }
        card.increaseSelected();
    }

    public void stopDragging() {
        if (claimed >= 0 && claimed < unlockedSelected) {
            setCardInSelectedArray(draggedCard,claimed);
            layoutSelected();
        }
        claimed = -1;
        draggedCard = null;
        layoutInventory();
        game.getPlayerProgression().save();
    }


    public void fillBlancBuffer(int count) {
        for (int i = 0; i<count; i++) {
            blancList.add(new Image(BoosterCardPile.getBlanc()));
        }
    }


    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        updateStats();
        updateLootboxBuyGUI();
    }

    public void claim(int idx) {
        claimed = idx;
    }

    public int getRandomQualityIdx(float[] weights) {
        float rF = rng.nextFloat(0,1f);
        float acc = 0f;
        int i=0;
        for (float f : weights) {
            acc += f;
            if (acc > rF) {
                return i;
            }
            i++;
        }
        Gdx.app.error("Lootbox","Apparently the weights do not add up to 0.");
        return 0;
    }
    public BoosterCardPile.BoosterType getRandomType() {
        return BoosterCardPile.BoosterType.values()[rng.nextInt(BoosterCardPile.BoosterType.values().length)];
    }

    public void stopAnimation() {
        if (currentAnimState == AnimationState.STARTED) {
            currentAnimState = AnimationState.SPACE_PRESSED;
        }else if (currentAnimState ==AnimationState.SHOWING) {
            currentAnimState = AnimationState.OFF;
            layoutSelected();
            layoutInventory();
            currAnimLootbox = -1;
            flyingCards.clear();
            flyingCardsXMap.clear();
        }
    }

    public float distToMiddle(BoosterCardPile card) {
        Float x = flyingCardsXMap.get(card);
        if (x != null) {
            return Math.abs(x+BoosterCardPile.SIZE/2f-stage.getCamera().position.x);
        }
        return Float.POSITIVE_INFINITY;
    }

    public void renderPressSpaceText(Batch batch) {
        pressSpaceFont.draw(batch,currentAnimState == AnimationState.STARTED ? "Press <SPACE> to stop!" : "Press <Space> to continue!",stage.getCamera().position.x-100f,stage.getCamera().position.y-100f);
    }


    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act();
        stage.draw();
        if (draggedCard != null && !Gdx.input.isButtonPressed(0)) {
            stopDragging();
        }

        Batch batch = stage.getBatch();
        if (game.hasRunningGame()) {
            batch.begin();
            pressSpaceFont.setColor(1f,0f,0f,1f);
            pressSpaceFont.draw(batch,"You cant change your boosters while the game is running!",stage.getCamera().position.x-200,stage.getCamera().viewportHeight-355);
            pressSpaceFont.setColor(1f,1f,1f,1f);
            batch.end();
        }
        if (draggedCard != null) {

            batch.begin();
            int size = BoosterCardPile.SIZE;
            batch.draw(draggedCard.getTexture(),Gdx.input.getX()-size/2,Gdx.graphics.getHeight()-Gdx.input.getY()-size/2,size,size);
            batch.end();
        }

        if (currentAnimState!=AnimationState.OFF) {
            if (currentAnimState == AnimationState.SPACE_PRESSED) {
                animationTimeLeft -= delta;
                if (animationTimeLeft < 0) {
                    currentAnimState = AnimationState.SHOWING;
                    BoosterCardPile closest = null;
                    for (BoosterCardPile card :flyingCards) {
                        if (closest == null || distToMiddle(closest) > distToMiddle(card)) closest = card;
                    }
                    if (closest == null) {
                        closest = new BoosterCardPile(
                                getRandomType(),
                                BoosterCardPile.BoosterQuality.fromIdx(getRandomQualityIdx(Lootbox.getWeights(BoosterCardPile.BoosterQuality.fromIdx(currAnimLootbox))))
                        );
                    }
                    wonCard = closest;
                    addCard(wonCard);
                }
            }
            if (spawnCooldown>0) spawnCooldown-=delta;

            Camera cam = stage.getCamera();
            float x = cam.position.x-cam.viewportWidth/2;
            float y = cam.position.y-cam.viewportHeight/2;
            batch.begin();
            batch.draw(transparentScreen,x,y,cam.viewportWidth,cam.viewportHeight);

            if (currentAnimState== AnimationState.STARTED || currentAnimState==AnimationState.SPACE_PRESSED) {
                float speedFactor = (animationTimeLeft/ANIMATION_AFTER_SPACE);

                while (flyingCards.peek() != null && flyingCardsXMap.get(flyingCards.peek())+BoosterCardPile.SIZE < x) {
                    flyingCardsXMap.remove(flyingCards.poll());
                }
                if (spawnCooldown<=0) {
                    spawnCooldown = 0.15f/speedFactor;
                    BoosterCardPile nCard = new BoosterCardPile(
                            getRandomType(),
                            BoosterCardPile.BoosterQuality.fromIdx(getRandomQualityIdx(Lootbox.getWeights(BoosterCardPile.BoosterQuality.fromIdx(currAnimLootbox))))
                    );
                    flyingCards.add(nCard);
                    flyingCardsXMap.put(nCard,(stage.getCamera().viewportWidth+x));
                }
                for (BoosterCardPile card : flyingCards) {
                    float currX = flyingCardsXMap.get(card);
                    batch.draw(card.getTexture(),currX,cam.position.y, BoosterCardPile.SIZE,BoosterCardPile.SIZE);
                    flyingCardsXMap.put(card,(currX-delta*3000f*speedFactor));
                }
                if (currentAnimState== AnimationState.STARTED) renderPressSpaceText(batch);
            }
            else if (currentAnimState == AnimationState.SHOWING) {
                if (wonCard != null) {
                    batch.draw(wonCard.getTexture(),cam.position.x-BoosterCardPile.SIZE/2f,cam.position.y, BoosterCardPile.SIZE,BoosterCardPile.SIZE);
                }
                renderPressSpaceText(batch);
            }
            batch.end();
        }
    }

    private void placeCardBack(int idx) {
        if (selectedBoosters.size() > idx && selectedBoosters.get(idx) != null && !game.hasRunningGame()) {
            selectedBoosters.get(idx).reduceSelected();
            selectedBoosters.set(idx,null);
            layoutSelected();
            layoutInventory();
            game.getPlayerProgression().save();
        }
    }

    public InputListener getSelectedCallable(int idx) {
        return new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (button == 0) {
                    placeCardBack(idx);
                }
                return button == 0;
            }


        };
    }


    public void clickedOnLootbox(int i) {
        if (currentAnimState != AnimationState.OFF) return;
        if (i != currentLootbox) {
            currentLootbox = i;
        } else {
            currentLootbox = -1;
        }
        clearAllSelected_lootbox();
        layoutSelected();
        layoutInventory();

    }

    public ClickListener getLootboxListener(int i) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                clickedOnLootbox(i);
            }
        };
    }

    /**
     * Update the selected loadout / the lootbox display
     */
    public void layoutSelected() {
        selectedTable.clear();
        if (currentMode == Mode.LOADOUT) {
            for (int i = 0; i<MAX_SELECTED_COUNT; i++) {
                Image im;
                if (i < selectedBoosters.size() && selectedBoosters.get(i)!=null) {
                    im = new DragReceivingImage(selectedBoosters.get(i).getTexture(),i,this);
                } else if (i < unlockedSelected) {
                    im = new DragReceivingImage(BoosterCardPile.getBlanc(),i,this);
                } else {
                    im = new Image(BoosterCardPile.getLocked());
                }
                im.addListener(getSelectedCallable(i));
                selectedTable.add(im).padLeft(10);
            }
        } else {
            for (int i = 0; i<lootboxes.size(); i++) {
                Stack st = new Stack();
                Image im = new Image(lootboxes.get(i).getTexture());
                st.add(im);
                if (i == currentLootbox) {
                    Image im2 = new Image(BoosterCardPile.getChosen(0));
                    st.add(im2);
                }
                selectedTable.add(st).padLeft(10);
                if (lootboxes.get(i).isUnlocked()) {
                    st.addListener(getLootboxListener(i));
                }
            }
        }
        updateLootboxBuyGUI();

    }

    public void clearAllSelected_lootbox() {
        clearSelected_lootbox(lootboxSelectedCards[0]);
        clearSelected_lootbox(lootboxSelectedCards[1]);
    }

    public void clearSelected_lootbox(BoosterCardPile c) {
        if (c == null) return;
        for (int i = 0; i<lootboxSelectedCards.length; i++) {
            BoosterCardPile card = lootboxSelectedCards[i];
            if (card == c) {
                card.setChosenCount(0);
                lootboxSelectedCards[i] = null;
            }
        }
    }

    public void selectNewCard_lootbox(BoosterCardPile card) {
        for (int i = 0; i<lootboxSelectedCards.length; i++) {
            BoosterCardPile c2 = lootboxSelectedCards[i];
            if (c2 == null) {
                lootboxSelectedCards[i] = card;
                card.setChosenCount(card.getChosenCount()+1);
                break;
            }
        }
    }

    public void boosterCardClicked(BoosterCardPile card) {
        if (currentMode == Mode.LOOTBOX && currentLootbox > 0) {
            if (!hasTwoCardsSelected_lootbox() && card.getChosenCount() < card.getCount()) {
                selectNewCard_lootbox(card);
            }
            layoutInventory();
            updateLootboxBuyGUI();

        }
    }

    public void boosterCardRightClicked(BoosterCardPile card) {
        if (currentAnimState != AnimationState.OFF) return;
        if (currentMode == Mode.LOOTBOX) {
            clearSelected_lootbox(card);
            layoutInventory();
            updateLootboxBuyGUI();
        }
    }

    /**
     * Update the selectable boosters (bottom of the screen). Subtract selected or dragged boosters / display only relevant boosters in lootbox mode
     */
    public void layoutInventory() {
        invTable.clear();
        List<BoosterCardPile> filteredList = new ArrayList<>(allBoosters.size());
        for (int i = 0; i<allBoosters.size(); i++) {
            BoosterCardPile b = allBoosters.get(i);
            if (currentMode == Mode.LOADOUT) {
                int c = b.getCount() - b.getSelectedCount() - ((draggedCard == b) ? 1:0);
                if (c > 0) {
                    filteredList.add(b);
                }
            } else {
                if (currentLootbox <= 0 || lootboxes.get(currentLootbox-1).getQuality() == b.getQuality()) {
                    filteredList.add(b);
                }
            }
        }
        int count = filteredList.size();

        int blancsNeeded = count%numColumns == 0 ? 0 : numColumns-(count%numColumns);
        if (blancsNeeded > blancList.size()) {
            fillBlancBuffer(blancsNeeded-blancList.size());
        }
        int bIdx = 0;
        for (int i = 0; i < count || bIdx <blancsNeeded; i++) {
            if ((i) % numColumns == 0) {
                invTable.row();
            }
            if (i < count) {
                Stack st = new Stack();
                BoosterCardPile card = filteredList.get(i);
                Image im = new Image(card.getTexture());
                int c;
                if (currentMode == Mode.LOADOUT) {
                    c = card.getCount()-card.getSelectedCount()- ((draggedCard == card) ? 1:0);
                } else {
                    c = card.getCount();
                }


                Label l = new Label("  "+(c <= 1 ? "":c),game.getButtonSkin());
                l.setFontScale(2.5f);
                l.setColor(0.6f,0.6f,0.7f,1.0f);
                l.setAlignment(Align.topLeft);

                st.add(im);
                st.add(l);
                if (card.getChosenCount()>0) {
                    st.add(new Image(BoosterCardPile.getChosen(card.getChosenCount())));
                }

                st.addListener(new InputListener() {
                    @Override
                    public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                        if (button == 0) {
                            dragCard(card,x,y);
                            boosterCardClicked(card);
                            return true;
                        } else if (button == 1) {
                            boosterCardRightClicked(card);
                        }
                        return super.touchDown(event,x,y,pointer,button);
                    }

                    @Override
                    public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                        super.touchUp(event, x, y, pointer, button);
                        Actor target = stage.hit(event.getStageX(),event.getStageY(),true);
                        if (target instanceof DragReceivingImage i) {
                            i.onDragReleased();
                        }

                    }
                });

                invTable.add(st).pad(5);
            } else {
                invTable.add(blancList.get(bIdx++));
            }
        }
        invTable.invalidateHierarchy();

    }

    /**
     * Aggregates all selected boosters in loadout to determine the total effect
     * @return Map with aggregated booster values
     */
    public Map<BoosterCardPile.BoosterType,Integer> getBoosterValues() {
        Map<BoosterCardPile.BoosterType,Integer> map = new HashMap<>();
        for (BoosterCardPile card :selectedBoosters) {
            if (card != null) {
                int prevVal = map.getOrDefault(card.getType(), 0);
                map.put(card.getType(),prevVal+(int)Math.pow(3,BoosterCardPile.qualIndex(card.getQuality())));
            }
        }
        for (BoosterCardPile.BoosterType type : BoosterCardPile.BoosterType.values()) {
            map.putIfAbsent(type,0);
        }
        return map;
    }


    /**
     * Unsure smooth behavior and rescaling on resizing the window
     * @param width
     * @param height
     */
    @Override
    public void resize(int width, int height) {
        int columns = Math.max((width - 200) / BoosterCardPile.SIZE,1);
        int rows = Math.max((height-PADDING_TOP-PADDING_BOTTOM) / BoosterCardPile.SIZE,1);
        stage.getViewport().update(width,height,true);
        invTable.layout();
        if (columns != numColumns || rows != numRows) {
            numColumns = columns;
            numRows = rows;
            layoutInventory();
        }
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {

    }
}
