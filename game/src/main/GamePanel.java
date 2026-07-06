package main;

import engine.CollisionBox;
import engine.IngredientType;
import entity.Entity;
import entity.Ingredient;
import entity.Player;

import java.lang.String;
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

    boolean finished = false;

    // entities
    Random random = new Random();

    Player player = new Player(this);
    ArrayList<Entity> activeEntities = new ArrayList<Entity>();
    ArrayList<Ingredient> ingredientsPool = new ArrayList<Ingredient>();
    IngredientType[] ingredientTypes = {
            new IngredientType("bunBottom", 3f*scale, 14f*scale, 26f*scale, 6f*scale),
            new IngredientType("bunTop", 3f*scale, 16f*scale, 26f*scale, 6f*scale),
            new IngredientType("cheese", 3f*scale, 14f*scale, 26f*scale, 4f*scale),
            new IngredientType("patty", 3f*scale, 14f*scale, 26f*scale, 6f*scale),
            new IngredientType("lettuce", 3f*scale, 14f*scale, 26f*scale, 4f*scale),
            new IngredientType("tomato", 6f*scale, 16f*scale, 20f*scale, 3f*scale),
            new IngredientType("onion", 3f*scale, 14f*scale, 26f*scale, 4f*scale),
            new IngredientType("pickles", 6f*scale, 16f*scale, 20f*scale, 3f*scale),
    };

    ArrayList<Ingredient> ingredientsStack = new ArrayList<Ingredient>();

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);

        // get mouse position
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                super.mouseMoved(e);

                if (!finished){
                    player.setTargetX(e.getX());
                } else {
                    player.setTargetX(512f/2f);
                }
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

        boolean isFirstIngredient = true;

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
                if (!finished) {
                    if (isFirstIngredient) {
                        spawnIngredient(getIngredient("bunBottom"));
                        isFirstIngredient = false;
                    } else {
                        spawnIngredient(getIngredient());
                    }
                }

                System.out.println("FPS:" + drawCount);
                drawCount = 0;
                timer = 0;
            }

        }
    }

    public IngredientType getIngredient(String ingredientName) {
        for (IngredientType type : ingredientTypes) {
            if (type.name.equals(ingredientName)) {
                return type;
            }
        }
        return null;
    }

    public IngredientType getIngredient() {
        int index = random.nextInt(ingredientTypes.length);
        IngredientType type = ingredientTypes[index];
        return type;
    }

    public void spawnIngredient(IngredientType type) {
        float ingredientSpawnPos = random.nextFloat((screenWidth-tileSize*2) - tileSize*2) + tileSize*2;
        Ingredient ingredient = new Ingredient(
                this,
                ingredientSpawnPos,
                type.name,
                (String)"/sprite/" + type.name + ".png",
                activeEntities
        );

        ingredient.collider = new CollisionBox(
                ingredient,
                type.colX,
                type.colY,
                type.colW,
                type.colH
        );

        ingredientsPool.add(ingredient);
        activeEntities.add(ingredient);
    }

    public void catchIngredient(Ingredient ingredient) {
        ingredientsStack.add(ingredient);

        if (ingredient.name.equals("bunTop")) {
            finished = true;

            for (Ingredient i : ingredientsStack) {
                System.out.println(i.name);
            }
        }
    }

    public void update() {

        player.update();

        for (int i = ingredientsPool.size() - 1; i >= 0; i--) {
            Ingredient currentIngredient = ingredientsPool.get(i);
            currentIngredient.update();

            currentIngredient.collider.enabled = !finished;

            // remove when exits screen
            if (currentIngredient.getY() > screenHeight + tileSize) {
                //System.out.println("removing: " + ingredientsPool.get(i).name);
                currentIngredient.collider = null;
                ingredientsPool.remove(i);
                activeEntities.remove(currentIngredient);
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

        if (finished) {
            g2.setColor(Color.white);
            g2.drawString("There are no second chances. You must live with your creation.", 32, 32);
            g2.drawString("Specimen:", 32, 64);
            for (int i = 0; i <= ingredientsStack.size()-1; i++) {
                g2.drawString("- " + ingredientsStack.get(i).name, 32, 64+(12*(i+1)));
            }
        }

        g2.dispose();
    }
}

