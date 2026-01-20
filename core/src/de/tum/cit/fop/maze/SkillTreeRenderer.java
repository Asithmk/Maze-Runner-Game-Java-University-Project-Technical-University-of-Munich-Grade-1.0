package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class SkillTreeRenderer {

    private final ShapeRenderer shapeRenderer = new ShapeRenderer();

    public void renderConnections(VisualSkillTree tree) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.LIGHT_GRAY);

        for (SkillTreeNode node : tree.getNodes()) {
            for (SkillTreeNode parent : node.getPrerequisites()) {
                // Use getters for position
                shapeRenderer.line(
                        parent.getPosition().x + 32, parent.getPosition().y + 32,
                        node.getPosition().x + 32, node.getPosition().y + 32
                );
            }
        }

        shapeRenderer.end();
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
