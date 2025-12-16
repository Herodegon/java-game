package entity;

import engine.CollisionBox;
import main.GamePanel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

public class Player extends Entity{

    float lerpSpeed;
    float targetX;

    public Player(GamePanel panel) {
        this.panel = panel;

        setDefaultValues();
    }

    public void setDefaultValues() {
        x = panel.screenWidth/2f - panel.tileSize/2f;;
        y = panel.screenHeight - panel.tileSize;

        lerpSpeed = 0.1f;
        targetX = x;

        collider = new CollisionBox(
                this,
                16f * panel.scale,
                16f * panel.scale,
                32f * panel.scale,
                1f * panel.scale
        );

        try {
            sprite = ImageIO.read(getClass().getResourceAsStream("/sprite/tray.png"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void setTargetX(float mouseX) {
        this.targetX = mouseX - panel.tileSize;
        this.targetX = Math.max(0, Math.min(panel.screenWidth - panel.tileSize*2, targetX));
    }

    public void update() {
        x = x + (targetX - x) * lerpSpeed;

        collider.update();
    }

    public void draw(Graphics2D g2) {
        g2.drawImage(sprite, (int) x, (int) y, panel.tileSize*2, panel.tileSize, null);
        //collider.draw(g2);
    }

}
