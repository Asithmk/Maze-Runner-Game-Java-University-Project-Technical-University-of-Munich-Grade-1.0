package de.tum.cit.fop.maze;

import java.util.*;

/**
 * Generating the maze by adding predefined shapes while guaranteeing a connected maze.
 * Randomly choosing entry and placing key, exit and other GameObjects randomly at fitting positions
 */
public class ShapePlaceMazeGenerator extends MazeGenerator {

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

    public record DistanceMap(ArrayList<GridPos> order, ArrayList<Integer> table) {

    }

    List<Set<GridPos>> shapes = new ArrayList<>();
    Set<GridPos> placedObjects = new HashSet<>();

    private GenState currentGenState = GenState.BUILDING_WALLS;

    /**
     * DIFFICULTY as general parameter for increasing hardness to complete the game. Should be between 0 and 1 usually, but can increase for even higher, extreme difficulties
     */
    private final float DIFFICULTY = 0f;

    /**
     * Wall building
     */
    private final float DENSITY = 0.25f;
    private final float CELLS_PER_SHAPE_APPROX = 5.0f;
    private int MAX_SHAPES_TO_PLACE = 50;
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

    private final float ENEMIES_FACTOR = 1f/50f;
    private final float POWERUPS_FACTOR = 1f/200f;
    private final float TRAPS_FACTOR = 1f/10f;

    public ShapePlaceMazeGenerator(long seed, GameScreen gameScreen) {
        super(25,25, seed, gameScreen);
        MAX_SHAPES_TO_PLACE = (int)(((maze_height-2)*(maze_width-2)) * DENSITY / CELLS_PER_SHAPE_APPROX);
        addShapes();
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

    /**
     * Returns an adjacent gridPos
     * @param gp: The origin
     * @param index Chooses the direction. 0<=index<4: Direct neighbors, 4<=index<8: Diagonal neighbors
     * @return New GridPos Object adjacent to the origin
     */
    public static GridPos getAdjacent(GridPos gp, int index) {
        return switch (index) {
            case 0 -> new GridPos(gp.x()+1,gp.y());
            case 1 -> new GridPos(gp.x()-1,gp.y());
            case 2 -> new GridPos(gp.x(),gp.y()+1);
            case 3 -> new GridPos(gp.x(),gp.y()-1);
            case 4 -> new GridPos(gp.x()+1,gp.y()+1);
            case 5 -> new GridPos(gp.x()+1,gp.y()-1);
            case 6 -> new GridPos(gp.x()-1,gp.y()+1);
            case 7 -> new GridPos(gp.x()-1,gp.y()-1);
            default->null;
        };
    }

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

    private void placeKey() {
        // Select a position approx 80% of max way from Entry
        int distance = (int)(entryDistanceMap.table.size()*0.8f);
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
    private GridPos getFirstAdjacentEmptySpace(GridPos gp) {
        for (int i = 0; i<4; i++) {
            GridPos neighbor = getAdjacent(gp,i);
            if (isPosEmpty(neighbor)) return neighbor;
        }
        return null;
    }

    private void placeExit() {
        exitPos = getOptimalExitPlacement();
        if (exitPos == null) {
            System.err.println("Apparently there are no borders accessible");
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

    private void placeEnemies() {
        int num_enemies = (int) ((DIFFICULTY * 0.6f + 0.4f) * (maze_width * maze_height * ENEMIES_FACTOR) * rng.nextDouble(0.9f,1.1f*(1+DIFFICULTY/5f))) + 1;
        int num_pathGuarders = (int)Math.ceil(0.8f * num_enemies);
        int num_randoms = (int)(0.2f*num_enemies);
        List<GridPos> options = getOptionsForDistanceMap(optimalPathDistanceMap,3,7,num_pathGuarders);
        for (int c = 0; c<num_pathGuarders && !options.isEmpty(); c++) {
            GridPos gp = options.remove(rng.nextInt(options.size()));
            queuedObjects.add(new Enemy(gameScreen,gp.x(),gp.y()));
        }
        List<GridPos> options2 = getOptionsForDistanceMap(optimalPathDistanceMap,10,40,num_randoms);
        for (int c = 0; c<num_randoms && !options2.isEmpty(); c++) {
            GridPos gp = options2.remove(rng.nextInt(options2.size()));
            queuedObjects.add(new Enemy(gameScreen,gp.x(),gp.y()));
        }


    }

    private void placePowerUps() {
        int num_powerUps = (int) ( (maze_width * maze_height * POWERUPS_FACTOR) * rng.nextDouble(0.9f,1.1f) );
        List<GridPos> options = getOptionsForDistanceMap(optimalPathDistanceMap,4,6,num_powerUps);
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

    private void placeTraps() {
        int num_traps = (int) ((keyPath.size() + exitPath.size()) * TRAPS_FACTOR * (DIFFICULTY*0.9f + 0.1f) * rng.nextDouble(0.8f,1.3f)) + 1;
        List<GridPos> options = getOptionsForDistanceMap(optimalPathDistanceMap,0,1,num_traps);
        for (int c = 0; c<num_traps && !options.isEmpty(); c++) {
            GridPos gp = options.remove(rng.nextInt(options.size()));
            queuedObjects.add(new RatTrap(gameScreen,gp.x(),gp.y()));
        }
    }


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

    public DistanceMap getDistanceMap() {
        return optimalPathDistanceMap;
    }
    public List<GridPos> getKeyPath() {
        return exitPath;
    }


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
