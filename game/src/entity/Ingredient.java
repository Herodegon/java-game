package entity;

import engine.CollisionBox;
import main.GamePanel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

public class Ingredient extends Entity {

    public float speed;
    public String name;
    public String spritePath;
    public CollisionBox playerCollider;

    public float stackOffsetX;

    public boolean caught;
    public ArrayList<Entity> activeEntities;
    public CollisionBox targetCollider;

    boolean wasColliding = false;

    public Ingredient(GamePanel panel, float spawnX, String name, String spritePath, ArrayList<Entity> activeEntities) {
        this.panel = panel;
        this.x = spawnX;
        this.name = name;
        this.spritePath = spritePath;
        this.activeEntities = activeEntities;

        setDefaultValues();
    }

    public void setDefaultValues() {
        y = -panel.tileSize;
        speed = 5f;

        caught = false;
        stackOffsetX = -9999f;

        try {
            sprite = ImageIO.read(getClass().getResourceAsStream(spritePath));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public float getY() {
        return y;
    }

    public void update() {
        collider.update();

        boolean justCollided = false;

        for (Entity entity : activeEntities) {
            if (collider != null && collider.enabled) {
                if (entity.collider != null && entity.collider != collider && entity.collider.enabled) {

                    if (collider.intersects(entity.collider)) {
                        justCollided = true;

                        if (!wasColliding) {
                            getCaught(entity.collider);
                        }
                        break;
                    }
                }
            }
        }

        wasColliding = justCollided;

        if (!caught) {
            y += speed;
        } else {
            x = targetCollider.x - stackOffsetX;
        }
    }

    public void getCaught(CollisionBox col) {
        if (caught) return;

        caught = true;
        targetCollider = col;
        stackOffsetX = targetCollider.x - x;

        panel.catchIngredient(this);
    }

    public void draw(Graphics2D g2) {
        g2.drawImage(sprite, (int) x, (int) y, panel.tileSize, panel.tileSize, null);
        //collider.draw(g2);
    }
}
