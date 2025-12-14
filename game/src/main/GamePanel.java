package main;

import engine.CollisionBox;
import entity.Entity;
import entity.Ingredient;
import entity.Player;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.*;

public class GamePanel extends JPanel implements Runnable {

    // ----------- panel properties -----------
    final int originalTileSize = 32;
    public final int scale = 2;

    public final int tileSize = originalTileSize * scale;
    final int maxScreenCol = 8;
    final int maxScreenRow = 8;

    public final int screenWidth = tileSize * maxScreenCol;
    public final int screenHeight = tileSize * maxScreenRow;

    // ----------- game variables -----------

    // loop
    Thread gameThread;
    final int FPS = 60;

    // entities
    Random random = new Random();

    Player player = new Player(this);
    ArrayList<Entity> activeEntities = new ArrayList<Entity>();
    ArrayList<Ingredient> ingredientsPool = new ArrayList<Ingredient>();

    String[] ingredients = {
            "bunBottom",
            "bunTop",
            "cheese",
            "patty",
            "lettuce",
            "tomato",
            "onion",
            "pickles",
    };

    float[][] colliderSize = {
            {3f*scale, 14f*scale, 26f*scale, 6f*scale},
            {3f*scale, 16f*scale, 26f*scale, 6f*scale},
            {3f*scale, 14f*scale, 26f*scale, 4f*scale},
            {3f*scale, 14f*scale, 26f*scale, 6f*scale},
            {3f*scale, 14f*scale, 26f*scale, 4f*scale},
            {6f*scale, 16f*scale, 20f*scale, 3f*scale},
            {3f*scale, 14f*scale, 26f*scale, 4f*scale},
            {6f*scale, 16f*scale, 20f*scale, 3f*scale},
    };

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);

        // get mouse position
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                super.mouseMoved(e);
                player.setTargetX(e.getX());
            }
        });

    }

    public void startGameThread() {
        activeEntities.add(player);

        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {

        double drawInterval = 1000000000 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timer = 0;
        int drawCount = 0;

        // game loop
        while (gameThread != null) {
            currentTime = System.nanoTime();

            delta += (currentTime - lastTime) / drawInterval;
            timer += (currentTime - lastTime);
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint(); // calls paintComponent
                delta--;
                drawCount++;
            }

            if (timer >= 1000000000) {
                spawnIngredient();

                System.out.println("FPS:" + drawCount);
                drawCount = 0;
                timer = 0;
            }

        }
    }

    public void spawnIngredient() {
        int ingredientIndex = random.nextInt(ingredients.length);
        float ingredientSpawnPos = random.nextFloat((screenWidth-tileSize*2) - tileSize*2) + tileSize*2;
        Ingredient ingredient = new Ingredient(
                this,
                ingredientSpawnPos,
                ingredients[ingredientIndex],
                (String)"/sprite/" + ingredients[ingredientIndex] + ".png",
                activeEntities
        );

        ingredient.collider = new CollisionBox(
                ingredient,
                colliderSize[ingredientIndex][0],
                colliderSize[ingredientIndex][1],
                colliderSize[ingredientIndex][2],
                colliderSize[ingredientIndex][3]
        );

        ingredientsPool.add(ingredient);
        activeEntities.add(ingredient);
    }

    public void update() {
        player.update();

        for (int i = ingredientsPool.size()-1; i >= 0; i--) {
            ingredientsPool.get(i).update();

            // remove when exits screen
            if (ingredientsPool.get(i).getY() > screenHeight+tileSize) {
                //System.out.println("removing: " + ingredientsPool.get(i).name);
                ingredientsPool.get(i).collider = null;
                ingredientsPool.remove(ingredientsPool.get(i));
            }
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        player.draw(g2);

        for (Ingredient ingredient : ingredientsPool) {
            ingredient.draw(g2);
        }

        g2.dispose();
    }
}

