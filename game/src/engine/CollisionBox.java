package engine;

import entity.Entity;

import java.awt.*;

public class CollisionBox extends Rectangle {

    public Entity parent;
    public float xOffset, yOffset, width, height;
    public float x, y;
    public boolean enabled;

    public CollisionBox(Entity parent, float xOffset, float yOffset, float width, float height) {
        this.parent = parent;
        this.xOffset = xOffset;
        this.yOffset = yOffset;
        this.width = width;
        this.height = height;

        setDefaultValues();
    }

    public void setDefaultValues() {
        x = xOffset + parent.x;
        y = yOffset + parent.y;
        enabled = true;
    }

    public void update() {
        x = parent.x + xOffset;
        y = parent.y + yOffset;

        this.setBounds((int)x, (int)y, (int)width, (int)height);
    }

    public void draw(Graphics2D g2) {
        g2.setColor(new Color(255, 0, 255, 100));
        g2.fillRect((int) x, (int) y, (int) width, (int) height);
    }

}
