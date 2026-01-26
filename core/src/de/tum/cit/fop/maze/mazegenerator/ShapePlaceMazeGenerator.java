package de.tum.cit.fop.maze.mazegenerator;

import com.badlogic.gdx.Gdx;
import de.tum.cit.fop.maze.gameobjects.EntryPoint;
import de.tum.cit.fop.maze.helpers.FieldManager;
import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.GridPos;
import de.tum.cit.fop.maze.gameobjects.*;
import de.tum.cit.fop.maze.progression.BoosterCardPile;

import java.util.*;

/**
 * Generating the maze by adding predefined shapes while guaranteeing a connected maze.
 * Randomly choosing entry and placing key, exit and other GameObjects randomly at fitting positions
 */
public class ShapePlaceMazeGenerator extends MazeGenerator {

    /**
     * Generation State
     */
    private enum GenState {
        BUILDING_WALLS,
        PLACING_ENTRY,
        PLACING_KEY,
        PLACING_EXIT,
        PLACING_TRAPS,
        PLACING_ENEMIES,
        PLACING_POWERUPS,
        FINISHED
    }

    /**
     * DistanceMap to store distances to a specific position (or even multiple)
     * @param order: Ordered List of positions in order of appearance in the generation algorithm (see {@link #getDistances(Queue) getDistance})
     * @param table Indexes for {@code order}, indicating the start of each next distance step (e.g. all positions with distance=2 will start at index {@code table.get(2)})
     */
    public record DistanceMap(ArrayList<GridPos> order, ArrayList<Integer> table) {}

    List<Set<GridPos>> shapes = new ArrayList<>();
    Set<GridPos> placedObjects = new HashSet<>();

    private GenState currentGenState = GenState.BUILDING_WALLS;

    /**
     * DIFFICULTY as general parameter for increasing hardness to complete the game. Should be between 0 and 1 usually, but can increase for even higher, extreme difficulties
     */
    private final float DIFFICULTY;

    private final float CELLS_PER_SHAPE_APPROX = 5.0f;
    private int MAX_SHAPES_TO_PLACE;
    private final int MAX_TRIES = 10;
    private final int MAX_INTERRUPTIONS = 20;
    private int shapesPlaced = 0;
    private int interruptions = 0;


    private GridPos entryPos;
    private DistanceMap entryDistanceMap;

    private GridPos keyPos;
    private DistanceMap keyEntryDistanceMap;
    private DistanceMap keyDistanceMap;
    private List<GridPos> keyPath;

    private GridPos exitPos;
    private DistanceMap optimalPathDistanceMap;
    private List<GridPos> exitPath;

    private final float ENEMIES_FACTOR = 1f/(26f*26f);
    private final float POWERUPS_FACTOR = 1f/200f;
    private final float TRAPS_FACTOR = 1f/10f;

    /**
     * Default constructor, initializing shapes and setting maze size
     * @param seed: Used to initialize RandomNumberGenerator in superclass
     * @param gameScreen: Passed on to super
     */
    public ShapePlaceMazeGenerator(long seed, GameScreen gameScreen, float difficulty) {
        super(30,30, seed, gameScreen);
        /**
         * Wall building
         */
        float DENSITY = FieldManager.getFloatValueFromPath(FieldManager.Field.MazeGeneratorDensity.path);
        MAX_SHAPES_TO_PLACE = (int)(((maze_height-2)*(maze_width-2)) * DENSITY / CELLS_PER_SHAPE_APPROX);
        DIFFICULTY = difficulty;
        addShapes();
        generateBorder();
    }

    /**
     * Mirror the given GridPos according to given rot
     * @param gp: GridPos to be mirror
     * @param rot:
     *           rot%4=0 -> dont mirror
     *           rot%4=1 -> mirror on y=0
     *           rot%4=2 -> mirror on x=0
     *           rot%4=3 -> mirror on x=0 and then on y=0
     *           rot%8 < 4 -> dont flip x and y
     *           rot%8 >= 4 -> flip x and y
     * @return Resulting GridPos
     */
    public static GridPos rotateGridPos(GridPos gp, int rot) {
        int x = rot % 2 == 0 ? gp.x():-gp.x();
        int y = rot % 4 < 2 ? gp.y():-gp.y();
        if (rot % 8 < 4) {
            return new GridPos(x,y);
        } else {
            return new GridPos(y,x);
        }

    }



    public static GridPos getAdjacent(GridPos gp, int index) {
        return gp.neighbor(index);
    }

    /**
     * Add arbitrary simple shapes which can be randomly placed later
     */
    public void addShapes() {
        HashSet<GridPos> shape1 = new HashSet<>();
        shape1.add(new GridPos(0,0));
        shape1.add(new GridPos(0,1));
        shape1.add(new GridPos(0,2));
        shape1.add(new GridPos(0,-1));
        shapes.add(shape1);

        HashSet<GridPos> shape2 = new HashSet<>();
        shape2.add(new GridPos(0,0));
        shape2.add(new GridPos(1,0));
        shape2.add(new GridPos(-1,0));
        shape2.add(new GridPos(0,1));
        shapes.add(shape2);

        HashSet<GridPos> shape3 = new HashSet<>();
        shape3.add(new GridPos(0,0));
        shape3.add(new GridPos(1,0));
        shape3.add(new GridPos(0,1));
        shape3.add(new GridPos(0,2));
        shape3.add(new GridPos(0,3));
        shapes.add(shape3);

        HashSet<GridPos> shape4 = new HashSet<>();
        shape4.add(new GridPos(0,0));
        shape4.add(new GridPos(1,1));
        shape4.add(new GridPos(1,0));
        shape4.add(new GridPos(1,-1));
        shape4.add(new GridPos(0,1));
        shape4.add(new GridPos(0,-1));
        shape4.add(new GridPos(-1,1));
        shape4.add(new GridPos(-1,0));
        shape4.add(new GridPos(-1,-1));
        shapes.add(shape4);
    }

    /**
     * Checks if given position is empty and inside maze bounds
     * @param gp: The position to check
     * @return true if empty, false if not
     */
    public boolean isPosEmpty(GridPos gp) {
        if (gp.x() < 1 || gp.x() >= maze_width-1 || gp.y() < 1 || gp.y() >= maze_height-1) { // Account for the maze wall, which is one block in from the actual edge
            return false;
        }
        if (placedObjects.contains(gp)) {
            return false;
        }
        return true;
    }

    /**
     * Checks whether placing a new wall at the given position will change the reachability among its neighbors
     * @param gp: The position to check
     * @return Whether it blocks a path or not
     */
    public boolean blocksPath(GridPos gp) {
        List<GridPos> emptyCells = new LinkedList<>();
        for (int i = 0; i < 4; i++) {
            GridPos neighbor = getAdjacent(gp,i);
            if (isPosEmpty(neighbor)) emptyCells.add(neighbor);
        }
        if (emptyCells.size() < 2) return false; // less than one empty cell next to it -> cannot block anything

        Queue<GridPos> front = new LinkedList<>();
        Set<GridPos> checkedPositions = new HashSet<>();
        front.add(emptyCells.remove(0));
        while (!front.isEmpty() && !emptyCells.isEmpty()) {
            GridPos p0 = front.poll();
            for (int i = 0; i<4; i++) {
                GridPos pi = getAdjacent(p0,i);
                if (isPosEmpty(pi) && !pi.equals(gp) && !checkedPositions.contains(pi)) {
                    checkedPositions.add(pi);
                    front.add(pi);
                    emptyCells.remove(pi);
                }
            }
        }
        return (!emptyCells.isEmpty());
    }

    @Override
    public float getEstimatedTime() {
        if (exitPath != null && keyPath != null) return (exitPath.size()+keyPath.size()) / (FieldManager.getFloatValueFromPath(FieldManager.Field.PlayerSprintSpeed.path)*0.9f);
        return 0f;
    }

    @Override
    public float getMaxBaseScore() {
        return 200*(1+DIFFICULTY)*(1+DIFFICULTY/5f)+getEstimatedTime()*10;
    }

    /**
     * Places a shape randomly, while checking that it won't block any paths.
     * Keeps track of total placed shapes and the count of interruptions, when a shape blocked a path
     * Terminates the shape generation if one of these counts reaches given constants
     * @return Whether the placement of walls should continue
     */
    public boolean placeShape() {
        if (shapesPlaced < MAX_SHAPES_TO_PLACE && interruptions < MAX_INTERRUPTIONS) {
            int c = 0;
            boolean placed = false;
            while (c < MAX_TRIES && !placed) {
                GridPos placementPos = new GridPos(rng.nextInt(maze_width),rng.nextInt(maze_height));
                int rot = rng.nextInt(8); // Rotate/Mirror the shape.
                Set<GridPos> shape = shapes.get(rng.nextInt(shapes.size()));

                boolean canBePlaced = true;
                for (GridPos offset : shape) {
                    GridPos actualPos = rotateGridPos(offset,rot).add(placementPos);
                    canBePlaced = isPosEmpty(actualPos) && canBePlaced;
                }
                if (canBePlaced) {
                    shapesPlaced ++;
                    placed = true;
                    for (GridPos offset : shape) {
                        GridPos actualPos = rotateGridPos(offset,rot).add(placementPos);
                        if (blocksPath(actualPos)) {
                            interruptions ++;
                            break;
                        }
                        this.queuedObjects.add(new MazeWall(gameScreen,actualPos.x(),actualPos.y()));
                        placedObjects.add(actualPos);
                    }
                }

                c++;
            }
            return true;
        }
        return false;
    }

    /**
     * Searches a suitable (i.e. reachable) position along the maze border to place the entry point
     * Prepares the DistanceMap with distances to the new entryPos
     */
    private void placeEntry() {
        LinkedList<GridPos> border = new LinkedList<>();
        getBorderCoords(border);
        List<GridPos> filtered = border.stream().filter(gridPos -> {
            for (int i = 0; i<4; i++) {
                if (isPosEmpty(getAdjacent(gridPos,i))) return true;
            }
            return false;
        }).toList();
        entryPos = filtered.get(rng.nextInt(filtered.size()));
        gameScreen.removeStaticObjectFromGrid(entryPos);
        queuedObjects.add(new EntryPoint(gameScreen,entryPos.x(),entryPos.y()));

        Queue<GridPos> front = new LinkedList<>();
        front.add(entryPos);
        entryDistanceMap = getDistances(front);
    }

    /**
     * Uses the {@link #entryDistanceMap entryDistanceMap} to find a suitable position for the key.
     * After placing the key, generates distanceMaps for both only the Key and (Entry & Key)
     */
    private void placeKey() {
        final float distance_factor = 0.8f;
        // Select a position approx 80% of max way from Entry
        int distance = (int)(entryDistanceMap.table.size()*distance_factor);
        int index = rng.nextInt(entryDistanceMap.table.get(distance),entryDistanceMap.table.get(distance+1)); // Pick a random gridPos with this distance
        keyPos = entryDistanceMap.order.get(index);
        queuedObjects.add(new Key(gameScreen,keyPos.x(),keyPos.y()));

        Queue<GridPos> front = new LinkedList<>();
        front.add(entryPos);
        front.add(keyPos);
        keyEntryDistanceMap = getDistances(front);

        Queue<GridPos> front2 = new LinkedList<>();
        front2.add(keyPos);
        keyDistanceMap = getDistances(front2);

        keyPath = getShortestPath(keyPos,entryDistanceMap);
    }

    /**
     * Helper method for {@link #placeExit() placeExit()}, searching along the border to find an exitPosition with a distance to both Key and Entry according to {@link #DIFFICULTY Difficulty} and the size of the maze
     * @return The calculated position
     */
    private GridPos getOptimalExitPlacement() {
        LinkedList<GridPos> border = new LinkedList<>();
        this.getBorderCoords(border);
        GridPos optimal = null;
        int bestIndex = Integer.MAX_VALUE;

        int diffIndex = (int)((DIFFICULTY / 2 + 0.5f) * keyEntryDistanceMap.table.size());
        final int GOAL_INDEX = keyEntryDistanceMap.table.get(Math.min(diffIndex,keyEntryDistanceMap.table.size()-1));

        for (GridPos bp : border) {
            if (bp.equals(entryPos)) continue;
            GridPos neighbor = getFirstAdjacentEmptySpace(bp);
            if (neighbor == null) continue;
            int idx = keyEntryDistanceMap.order.indexOf(neighbor);
            if (Math.abs(GOAL_INDEX-idx) < Math.abs(GOAL_INDEX-bestIndex)) {
                optimal = bp;
                bestIndex = idx;
            }
        }
        return optimal;
    }

    /**
     * Goes through neighboring cells checking if those are empty
     * @param gp: Origin position
     * @return The first empty neighbor encountered or null if there is none
     */
    private GridPos getFirstAdjacentEmptySpace(GridPos gp) {
        for (int i = 0; i<4; i++) {
            GridPos neighbor = getAdjacent(gp,i);
            if (isPosEmpty(neighbor)) return neighbor;
        }
        return null;
    }

    /**
     * Gets exitPosition with help of {@link #getOptimalExitPlacement() getOptimalExitPlacement}. Determines the {@link #optimalPathDistanceMap optimalPathDistanceMap} (i.e. the distance from the optimal path from start to finish) for later.
     */
    private void placeExit() {
        exitPos = getOptimalExitPlacement();
        if (exitPos == null) {
            Gdx.app.error("Maze","Apparently there are no borders accessible where an exit could be placed!");
        } else {
            gameScreen.removeStaticObjectFromGrid(exitPos);
            queuedObjects.add(new ExitPoint(gameScreen,exitPos.x(),exitPos.y()));
            queuedObjects.add(new Player(gameScreen,entryPos.x(),entryPos.y()));

            exitPath = getShortestPath(getFirstAdjacentEmptySpace(exitPos),keyDistanceMap);

            Queue<GridPos> front = new LinkedList<>(exitPath);
            front.addAll(keyPath);
            optimalPathDistanceMap = getDistances(front);
        }
    }

    /**
     * Searches in given {@code map} for possible positions which have a distance between {@code minDist} and {@code maxDist}. If these are too few options: try to extend the bounds.
     * @param map: A DistanceMap on which searched distances are defined and searched
     * @param minDist: minimal distance to look for
     * @param maxDist: maximal distance to look for
     * @param minAmount: the amount of options needed
     * @return All the calculated options with in given bounds
     */
    private List<GridPos> getOptionsForDistanceMap(DistanceMap map, int minDist, int maxDist, int minAmount) {
        minDist = Math.max(Math.min(map.table.size()-1, minDist), 0);
        maxDist = Math.max(Math.min(map.table.size()-1, maxDist), 0);
        int startIdx = map.table.get(minDist);
        int endIdx = map.table.get(maxDist);
        if (endIdx-startIdx < minAmount) {
            int remaining = minAmount - (endIdx - startIdx);
            endIdx = Math.min(map.order.size(),endIdx+remaining);
            remaining = minAmount - (endIdx - startIdx);
            if (remaining > 0) {
                startIdx = Math.max(map.table.get(1),startIdx-remaining);
            }
        }
        List<GridPos> options = new LinkedList<>();
        for (int i = startIdx; i<endIdx; i++) options.add(optimalPathDistanceMap.order.get(i));
        return options;
    }

    /**
     * Places enemies.
     * 1. Close to the optimal path (80%)
     * 2. Random, further away from the optimal path (20%)
     */
    private void placeEnemies() {
        float difficultyNumber = ((DIFFICULTY*(1+DIFFICULTY) * 0.6f + 0.4f) * 15f) + 4;
        int num_enemies = 0;
        Map<Enemy.EnemyType,Integer> map = getEnemyCounts(difficultyNumber);
        Enemy.EnemyType[] availableTypes = new Enemy.EnemyType[map.size()];
        int i = 0;
        for (Enemy.EnemyType type : map.keySet()) {
            num_enemies += map.get(type);
            availableTypes[i++] = type;
        }

        int num_pathGuarders = (int)Math.ceil(0.8f * num_enemies);
        int num_randoms = (int)(0.2f*num_enemies);
        List<GridPos> options = getOptionsForDistanceMap(optimalPathDistanceMap,3,7,num_pathGuarders);
        for (int c = 0; c<num_pathGuarders && !options.isEmpty(); c++) {
            GridPos gp = options.remove(rng.nextInt(options.size()));
            queuedObjects.add(new Enemy(gameScreen,gp.x(),gp.y(),chooseRandomKeyType(map,availableTypes)));
        }
        List<GridPos> options2 = getOptionsForDistanceMap(optimalPathDistanceMap,10,40,num_randoms);
        for (int c = 0; c<num_randoms && !options2.isEmpty(); c++) {
            GridPos gp = options2.remove(rng.nextInt(options2.size()));
            queuedObjects.add(new Enemy(gameScreen,gp.x(),gp.y(),chooseRandomKeyType(map,availableTypes)));
        }
    }

    private Enemy.EnemyType chooseRandomKeyType(Map<Enemy.EnemyType,Integer> map, Enemy.EnemyType[] availableTypes) {
        int c = 500;
        Enemy.EnemyType type;
        do {
            type = availableTypes[rng.nextInt(availableTypes.length)];
            c--;
        }
        while (c>0 && map.get(type) <= 0);
        if (c>0) {
            map.put(type,map.get(type)-1);
            return type;
        } else {
            Gdx.app.error("MazeGenerator","Could not find random next enemy type in Map");
            return Enemy.EnemyType.TonyStark;
        }
    }


    /**
     * Make amount of old enemy types decrease again by using exponential decay
     */
    private float applyFallOff(int i, float f, float mul, float diffN) {
        float fallOffStart = (float)Math.pow(mul,(2 + i*0.5f));
        if (diffN > fallOffStart) {
            f = (float) Math.pow(2,(-diffN+fallOffStart)/fallOffStart*2) *f;
        }
        return f;
    }


    /**
     * Floating Value is converted to int, but randomly clipping to upper or lower int (chance depending on float value)
     * @param f: Value to clip
     * @return
     */
    private int randomClip(float f) {
        int count = (int)f;
        count += rng.nextFloat(0f,1f) < f-count ? 1 : 0;
        return count;
    }

    /**
     * Calculates the number of each enemy type. Simulated with python script in advance for specific factors to get desirable distribution
     * @param difficultyNumber: Number used to build harder and harder levels over time
     * @return Map with supposed number for each enemy type
     */
    private Map<Enemy.EnemyType,Integer> getEnemyCounts(float difficultyNumber) {
        Map<Enemy.EnemyType,Integer> map = new HashMap<>();
        float[] arr = new float[Enemy.order.length];
        for (int i=0; i<Enemy.order.length;i++) arr[i]=0f;
        float mul = 3f;
        float minFactor = 1.8f;
        for (int i = Enemy.order.length-1; i>0;i--) {
            float enemy_difficulty = (float)Math.pow(mul,i);
            if ((int) ((difficultyNumber)/enemy_difficulty/minFactor) <= 0) continue;
            float avg = (float)Math.max((Math.floor(difficultyNumber/enemy_difficulty/minFactor) - 0.5f),0f);
            difficultyNumber -= (int) (avg*enemy_difficulty);
            arr[i] = avg;
        }
        arr[0] = difficultyNumber;
        for (int i = 0; i<Enemy.order.length; i++) {
            map.put(Enemy.order[i], randomClip(applyFallOff(i,arr[i],mul,difficultyNumber) * ((maze_width-2)*(maze_height-2)*ENEMIES_FACTOR))); // Put remaining as TonyStark
        }
        return map;
    }

    /**
     * Places some power-ups along the optimal path
     */
    private void placePowerUps() {
        int num_powerUps = (int) ( (maze_width * maze_height * POWERUPS_FACTOR * (1+0.5f*Math.sqrt(gameScreen.getBoosterValue(BoosterCardPile.BoosterType.POWERUPS)))) * rng.nextDouble(0.9f,1.1f) );
        List<GridPos> options = getOptionsForDistanceMap(optimalPathDistanceMap,4,12,num_powerUps);
        for (int c = 0; c<num_powerUps && !options.isEmpty(); c++) {
            GridPos gp = options.remove(rng.nextInt(options.size()));
            int r = rng.nextInt(2);
            if (r < 1) {
                queuedObjects.add(new ShieldPowerUp(gameScreen,gp.x(),gp.y()));
            } else {
                queuedObjects.add(new SpeedPowerUp(gameScreen,gp.x(),gp.y()));
            }
        }
    }

    /**
     * Places traps very close to the optimal path (can be even on top of it)
     */
    private void placeTraps() {
        int num_traps = (int) ((keyPath.size() + exitPath.size()) * TRAPS_FACTOR * (DIFFICULTY*0.25f + 0.1f) * rng.nextDouble(0.8f,1.3f)) + 1;
        List<GridPos> options = getOptionsForDistanceMap(optimalPathDistanceMap,0,1,num_traps);
        for (int c = 0; c<num_traps && !options.isEmpty(); c++) {
            GridPos gp = options.remove(rng.nextInt(options.size()));
            queuedObjects.add(new IronManShieldTrap(gameScreen,gp.x(),gp.y()));
        }
    }

    public void populate() {
        int numEn = (int)(ENEMIES_FACTOR * ((maze_width-2)*(maze_height-2)) * 5);
        List<GridPos> options = getOptionsForDistanceMap(optimalPathDistanceMap,0,80,numEn);
        for (int c = 0; c<numEn && !options.isEmpty(); c++) {
            GridPos gp = options.remove(rng.nextInt(options.size()));
            if (gameScreen.getObjAt(gp) == null)
                queuedObjects.add(new Enemy(gameScreen,gp.x(),gp.y(),Enemy.order[rng.nextInt(Enemy.order.length)]));
        }
    }

    /**
     * Calculates the distances to each accessible position when starting at the closest position in {@code front}
     * @param front: The starting positions
     * @return The calculates DistanceMap
     */
    private DistanceMap getDistances(Queue<GridPos> front) {
        ArrayList<GridPos> order = new ArrayList<>();

        // Stores startIdx of the distances e.g. all positions with distances of 5 will start at orderIdx=table.get(5)
        ArrayList<Integer> table = new ArrayList<>();
        table.add(0);
        table.add(front.size()); // the first element (will be at idx front.size()) after the front will have distance of 1
        while (!front.isEmpty()) {
            GridPos gp = front.poll();
            int orderIdx = order.size();
            if (table.get(table.size()-1) <= orderIdx) { // this is the first cell with the next distance
                table.add(orderIdx+front.size()+1); // -> all nodes in front plus this one will have this distance, next distance starting frontSize + 1 further
            }
            order.add(gp);
            for (int i = 0; i<4; i++) {
                GridPos neighbor = getAdjacent(gp,i);
                if (isPosEmpty(neighbor) && !order.contains(neighbor) && !front.contains(neighbor)) {
                    front.add(neighbor);
                }
            }

        }
        return new DistanceMap(order,table);
    }

    /**
     * Uses a distance map to determine the distance from given {@code pos} to the map origin
     * @param pos: Position which distance needs to be determined
     * @param map: The distance Map used (defining the origin therefor)
     * @return The distance w.r.t. the distance map
     */
    private int getDistance(GridPos pos, DistanceMap map) {
        int a = 0;
        int b = map.table.size();
        int index = map.order().indexOf(pos);
        while (b-a > 1) {
            int mid = (a+b)/2;
            if (map.table.get(mid) > index) {
                b = mid;
            } else if (map.table.get(mid) < index) {
                a = mid;
            } else {
                return mid;
            }
        }
        return a;
    }

    /**
     * Calculates the shortest path by using info from the map
     * @param pos: Destination
     * @param map: DistanceMap, originating at pos1 and including pos
     * @return Path from dist-0 on map to pos
     */
    private List<GridPos> getShortestPath(GridPos pos, DistanceMap map) {
        GridPos currPos = pos;
        int currDist = getDistance(pos,map);
        ArrayList<GridPos> path = new ArrayList<>();
        path.add(pos);
        while (currDist > 0) {
            for (int i = 0; i<4; i++) {
                GridPos neighbor = getAdjacent(currPos,(i+currDist)%4); // Add currDist to give it a bit of "randomness"
                boolean isCloser = false;
                for (int idx = map.table.get(currDist-1); idx<map.table.get(currDist); idx++) {
                    if (neighbor.equals(map.order.get(idx))) {
                        currPos = neighbor;
                        currDist --;
                        path.add(neighbor);
                        isCloser = true;
                        break;
                    }
                }
                if (isCloser) break;
            }
        }
        return path;
    }

    /**
     * Used for debugging info
     * @param type: Value to switch through the different maps
     * @return a prestored distance map
     */
    public DistanceMap getDistanceMap(int type) {
        return switch(type) {
            case 0->entryDistanceMap;
            case 1->keyDistanceMap;
            case 2->keyEntryDistanceMap;
            case 3->optimalPathDistanceMap;
            default -> null;
        };
    }

    /**
     * Used for debugging info
     * @param type: Value to switch through paths
     * @return prestored path selected by {@code type}
     */
    public List<GridPos> getKeyPath(int type) {
        return switch(type) {
            case 0->keyPath;
            case 1->exitPath;
            case 2->{
                if (exitPath == null || keyPath == null) yield null;
                List<GridPos> l = new ArrayList<>(exitPath);
                l.addAll(keyPath);
                yield l;
            }
            default->null;
        };
    }

    /**
     * Progress with {@code GenState} and generate the maze step by step
     * @return whether to continue generating
     */
    @Override
    public boolean generateNext() {
        switch (currentGenState) {
            case BUILDING_WALLS:
                if (placeShape()) {
                    break;
                }
                currentGenState = GenState.PLACING_ENTRY;
            case PLACING_ENTRY:
                placeEntry();
                currentGenState = GenState.PLACING_KEY;
                break;
            case PLACING_KEY:
                placeKey();
                currentGenState=GenState.PLACING_EXIT;
                break;
            case PLACING_EXIT:
                placeExit();
                currentGenState=GenState.PLACING_ENEMIES;
                break;
            case PLACING_ENEMIES:
                placeEnemies();
                currentGenState=GenState.PLACING_POWERUPS;
                break;
            case PLACING_POWERUPS:
                placePowerUps();
                currentGenState=GenState.PLACING_TRAPS;
                break;
            case PLACING_TRAPS:
                placeTraps();
                currentGenState=GenState.FINISHED;
            case FINISHED:
                return false;
        }
        return true;
    }
}
