package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.util.*;

public class VisualSkillTree {

    private final List<SkillTreeNode> nodes = new ArrayList<>();
    private final Map<String, SkillTreeNode> nodeMap = new HashMap<>();

    public VisualSkillTree() {
        loadFromJson();
        autoLayout();
    }

    private void loadFromJson() {
        //TextureRegion placeholder = new TextureRegion(new Texture(Gdx.files.internal("SkillIconAtlas.png")),0,0,128,128);

        JsonReader reader = new JsonReader();
        JsonValue root = reader.parse(Gdx.files.internal("skill_tree.json"));

        for (JsonValue nodeJson : root) {
            SkillTreeNode node = new SkillTreeNode(
                    nodeJson.getString("id"),
                    SkillType.valueOf(nodeJson.getString("type")),
                    nodeJson.getString("description"),
                    nodeJson.getInt("cost")
            );
            node.setUnlocked(FieldManager.game.getPlayerProgression().getSkillTree().getLevel(node.getType()) >= 1);

            nodes.add(node);
            nodeMap.put(node.getId(), node);
        }

        for (JsonValue nodeJson : root) {
            SkillTreeNode node = nodeMap.get(nodeJson.getString("id"));
            JsonValue prereqArray = nodeJson.get("prerequisites");
            for (JsonValue pre : prereqArray) {
                node.addPrerequisite(nodeMap.get(pre.asString()));
            }
        }

    }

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
            float xSpacing = 800f / (row.size() + 1);
            for (int i = 0; i < row.size(); i++) {
                float x = xSpacing * (i + 1);
                row.get(i).setPosition(new Vector2(x-400f, y));
            }
        }
    }

    private int getDepth(SkillTreeNode node) {
        if (node.getPrerequisites().isEmpty()) return 0;
        int max = 0;
        for (SkillTreeNode pre : node.getPrerequisites()) {
            int d = getDepth(pre) + 1;
            if (d > max) max = d;
        }
        return max;
    }

    public List<SkillTreeNode> getNodes() { return nodes; }
}
