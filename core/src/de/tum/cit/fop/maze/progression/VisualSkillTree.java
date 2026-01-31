package de.tum.cit.fop.maze.progression;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import de.tum.cit.fop.maze.helpers.FieldManager;

import java.util.*;

/**
 * Represents the visual and structural layout of the player's skill tree.
 * <p>
 * This class:
 * <ul>
 *     <li>Loads skill nodes and their properties from a JSON file.</li>
 *     <li>Tracks prerequisites and unlock states for each node.</li>
 *     <li>Automatically calculates node positions for visual rendering.</li>
 *     <li>Provides access to the list of skill nodes.</li>
 * </ul>
 *
 * Each {@link SkillTreeNode} contains its type, description, cost, prerequisites,
 * and unlock state. The auto-layout algorithm arranges nodes in levels based
 * on prerequisites, positioning them horizontally and vertically for display.
 */
public class VisualSkillTree {

    private final List<SkillTreeNode> nodes = new ArrayList<>();
    private final Map<String, SkillTreeNode> nodeMap = new HashMap<>();

    /**
     * Constructs a new {@code VisualSkillTree}, loading nodes from the JSON
     * configuration and calculating their visual layout.
     */
    public VisualSkillTree() {
        loadFromJson();
        autoLayout();
    }

    /**
     * Loads skill nodes and their prerequisites from {@code skill_tree.json}.
     * <p>
     * Each node is initialized with its type, description, cost, and unlock state
     * based on the player's progression.
     */
    private void loadFromJson() {
        JsonReader reader = new JsonReader();
        JsonValue root = reader.parse(Gdx.files.internal("skill_tree.json"));

        for (JsonValue nodeJson : root) {
            SkillTreeNode node = new SkillTreeNode(
                    nodeJson.getString("id"),
                    SkillType.valueOf(nodeJson.getString("type")),
                    nodeJson.getString("description"),
                    nodeJson.getInt("cost")
            );

            node.setUnlocked(FieldManager.game.getPlayerProgression()
                    .getSkillTree().getLevel(node.getType()) >= 1);

            nodes.add(node);
            nodeMap.put(node.getId(), node);
        }

        for (JsonValue nodeJson : root) {
            SkillTreeNode node = nodeMap.get(nodeJson.getString("id"));
            JsonValue prereqArray = nodeJson.get("prerequisites");
            if (prereqArray != null) {
                for (JsonValue pre : prereqArray) {
                    node.addPrerequisite(nodeMap.get(pre.asString()));
                }
            }
        }
    }

    /**
     * Automatically calculates the positions of each skill node for visual display.
     * <p>
     * Nodes are grouped by depth level based on prerequisites, then spaced evenly
     * horizontally with fixed vertical spacing between levels.
     */
    private void autoLayout() {
        Map<Integer, List<SkillTreeNode>> levels = new HashMap<>();
        for (SkillTreeNode node : nodes) {
            int depth = getDepth(node);
            levels.computeIfAbsent(depth, k -> new ArrayList<>()).add(node);
        }

        float startY = 900;
        float ySpacing = 200;

        for (Map.Entry<Integer, List<SkillTreeNode>> entry : levels.entrySet()) {
            int depth = entry.getKey();
            List<SkillTreeNode> row = entry.getValue();
            float y = startY - depth * ySpacing;
            float xSpacing = 1400f / (row.size() + 1);
            for (int i = 0; i < row.size(); i++) {
                float x = xSpacing * (i + 1);
                row.get(i).setPosition(new Vector2(x - 700f, y));
            }
        }
    }

    /**
     * Recursively calculates the depth of a node in the skill tree.
     * <p>
     * Depth is defined as the maximum number of prerequisite levels from
     * this node to a root node.
     *
     * @param node the skill tree node
     * @return the depth of the node
     */
    private int getDepth(SkillTreeNode node) {
        if (node.getPrerequisites().isEmpty()) return 0;
        int max = 0;
        for (SkillTreeNode pre : node.getPrerequisites()) {
            int d = getDepth(pre) + 1;
            if (d > max) max = d;
        }
        return max;
    }

    /**
     * Returns the list of all skill tree nodes in this visual tree.
     *
     * @return list of {@link SkillTreeNode} objects
     */
    public List<SkillTreeNode> getNodes() {
        return nodes;
    }
}
