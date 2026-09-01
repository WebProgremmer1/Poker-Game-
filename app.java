import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;




public class App extends JFrame {
    public int WIDTH = 320; 
    public int HEIGHT = 384;
    public App() {
        RectanglePanel panel = new RectanglePanel();
        panel.setPreferredSize(new Dimension(WIDTH, HEIGHT));

        add(panel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        pack();
        setVisible(true);
    }

    
    public static void main(String[] args) {
        new App();
        
    }

    // set up all the cretiarias 
    public class RectanglePanel extends JPanel {

        public BufferedImage image, image1, image2, enemy1, enemy2, enemy3, tower_wood, tower_stone, tower_magic;
        int spiderX = 32;
        int spiderY = 288;
        ArrayList<Point> pathTiles = new ArrayList<>();
        int characterIndex = 0;
        int counter = 0;

        int towerx = 0;
        int towery = 0;
        int selectedTower = 0;
        public int[][] towers = new int[6][3]; 
        public int count=0;
        
        // CHARACTERISTICS PART ENEMY | TOWERS 
        public int health_t = 4;

        public int health_cat = 3;
        ArrayList<Enemy> enemies = new ArrayList<>();

        // how many enemy hits it can handle 


        public int attackWood = 4; // temporary decision, has to be flexisible to enemy attack

        public RectanglePanel() {
            try {
                image = ImageIO.read(getClass().getResourceAsStream("/tiles/grass.png"));
                image1 = ImageIO.read(getClass().getResourceAsStream("/tiles/sand.png"));
                image2 = ImageIO.read(getClass().getResourceAsStream("/tiles/spider.png"));
                enemy1 = ImageIO.read(getClass().getResourceAsStream("/tiles/snail.png"));
                enemy2 = ImageIO.read(getClass().getResourceAsStream("/tiles/ice.png"));
                enemy3 = ImageIO.read(getClass().getResourceAsStream("/tiles/dessert.png"));
                
                // inventory = ImageIO.read(getClass().getResourceAsStream("/tiles/inventory.png"));
                // weakest one: cost 6 gold, attak 1, range 3 - 4 blocks 
                tower_wood = ImageIO.read(getClass().getResourceAsStream("/tiles/weak_tower.png"));

                tower_stone = ImageIO.read(getClass().getResourceAsStream("/tiles/removed_bg_tower.png"));

                tower_magic = ImageIO.read(getClass().getResourceAsStream("/tiles/tower_no_bg_final.png"));
            } catch (IOException e) {
                e.printStackTrace();
            }

            int tileSize = 32;
            buildPath(tileSize);

            
            // step of the mouse and tower location 
            addMouseListener(new java.awt.event.MouseAdapter(){
                public void mouseClicked(MouseEvent e) {
                int mouseX = e.getX();
                int mouseY = e.getY();

                if(mouseY > App.this.HEIGHT - tileSize){
                    if(mouseX > 80 && mouseX <= 160){
                        selectedTower = 1;
                    }
                    else if(mouseX > 160 && mouseX <= 240){
                        selectedTower = 2;
                    }
                    else if(mouseX > 240 && mouseX <= 320){
                        selectedTower = 3;
                    }
                    repaint();
                    return;
                }
                
            if(count<6){
                int x = (mouseX / tileSize) * tileSize; 
                int y = (mouseY / tileSize) * tileSize;
                boolean isPath = false;
                for(Point p : pathTiles){
                    if(p.x == x && p.y == y){
                        isPath = true;
                        break;
                    }
                }
                if (isPath) {
                    System.out.println("Can't place tower on the road!");
                    return;
                    }

                towers[count][0] = x;
                towers[count][1] = y;
                towers[count][2] = selectedTower;
                count++;
                repaint();
                }
            else{
                System.out.println("OVERCAPACITY!");
            }
                }
            });
            
            // renew game loop every 300 mil 
            Timer timer = new Timer(300, e -> {
                if (characterIndex < pathTiles.size() - 1) {
                    characterIndex++;
                }else{
                    characterIndex = 0;
                    System.out.println(counter);
                    if(counter < 3){
                        switchEnemy();//call once at start
                        counter++;
                    }   
                    else{
                        System.exit(EXIT_ON_CLOSE);
                    }
                }
            repaint();
            });
        timer.start();

        Timer attackTimer = new Timer(5000, e -> {
            attackEnemies();
            repaint();
        });
        attackTimer.start();

        enemies.add(new Enemy(5, 1, 1));
        enemies.add(new Enemy(3, 1, 1));

        
    }
    // building road 
    public void buildPath(int tileSize){
            pathTiles.clear();
            int x = 32;
            int y = 288;
            for (int k = 0; k < 4; k++) {
                for (int i = 0; i < 2; i++) {
                    pathTiles.add(new Point(x, y));
                    y -= tileSize;
                }

                for (int i = 0; i < 2; i++) {
                    pathTiles.add(new Point(x, y));
                    x += 32;
                    pathTiles.add(new Point(x, y));
                }
            }
        }

        // implement some type of counter 
        public void switchEnemy(){
            Random random = new Random();
            int randomEnemy = random.nextInt(1, 4);
            boolean gameIsOver = true;
            image2 = switch (randomEnemy) {
            case 1 -> enemy1;
            case 2 -> enemy2;
            case 3 -> enemy3;
            default -> enemy1;
        };
        }
    

        public class Enemy{
            int health_mon;
            int speed; 
            int damage;
            
            public Enemy(int health_mon, int speed, int damage){
                this.health_mon = health_mon;
                this.speed = speed;
                this.damage = damage;
            }
            public boolean isAlive(){
                return health_mon > 0;
            }
        }

    @Override
    protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int originalSize = 16;
            int scale = 2;
            int tileSize = originalSize * scale;

            // draw grass background
            for (int j = 0; j < 320; j += tileSize) {
                for (int i = 0; i < 320; i += tileSize) {
                    g.drawImage(image, i, j, 32, 32, null);
                }
            }

            // draw sand path
            int x = 32;
            int y = 288;
            // THINK LATER ABOUT RANDOMLLY GENERATED IMAGE 
            for (int k = 0; k < 4; k++) {
                for (int i = 0; i < 2; i++) {
                    g.drawImage(image1, x, y, 32, 32, null);
                    y -= tileSize;
                }

                for (int i = 0; i < 2; i++) {
                    g.drawImage(image1, x, y, tileSize, tileSize, null);
                    x += 32;
                    g.drawImage(image1, x, y, tileSize, tileSize, null);
                }
            }
            for (Point p : pathTiles) {
                g.drawImage(image1, p.x, p.y, tileSize, tileSize, null);
            }

            if (!enemies.isEmpty()) {
                Point current = pathTiles.get(characterIndex);
                g.drawImage(image2, current.x, current.y, 32, 32, null);
            }

            for (int i = 0; i < count; i++) {
                int locationX = towers[i][0];
                int locationY = towers[i][1];
                int type = towers[i][2];

                BufferedImage towerImage = null;
                int rangeSize = 0;
                if (type == 1) {
                    towerImage = tower_wood;
                    rangeSize = 96;
                } else if (type == 2) {
                    towerImage = tower_stone;
                    rangeSize = 96;
                } else if (type == 3) {
                    towerImage = tower_magic;
                    rangeSize = 96;
                }

                if (towerImage != null) {
                    g.drawImage(towerImage, locationX, locationY, 32, 32, null);

                    g.drawImage(towerImage, locationX, locationY, 32, 32, null);
                    double oneScale = (double) tileSize / attackWood;
                    double hpBarValue = oneScale * health_t;

                    g.setColor(new Color(35, 35, 35));
                    g.fillRect(locationX - 1, locationY - 11, tileSize, 5);

                    g.setColor(new Color(255, 0, 30));
                    g.fillRect(locationX, locationY - 10, (int) hpBarValue, 5);

                    g.setColor(new Color(236, 231, 201));

                    int centerX = locationX + 16;
                    int centerY = locationY + 16;
                    g.drawOval(
                    centerX - rangeSize / 2,
                    centerY - rangeSize / 2,
                    rangeSize,
                    rangeSize
                    );

                }
            }

            int w = 80;
           // TEMPORARY DECISION, SHOULD MAKE STH ELEGANT
            g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 16));
            g.drawString("Choose the tower", 0, getHeight() - 40);

           // add App.this, we want to specify class where it is located not RectanglePanel and to get acess to char of class 
            g.drawImage(tower_wood, w, App.this.HEIGHT - tileSize, 32, 32, null);
            g.drawImage(tower_stone, w * 2, App.this.HEIGHT - tileSize, 32, 32, null);
            g.drawImage(tower_magic, w * 3, App.this.HEIGHT - tileSize, 32, 32, null);
        }
            
            public void attackEnemies() {
                int tileSize = 32;

                for (int i = 0; i < count; i++) {
                    int locationX = towers[i][0];
                    int locationY = towers[i][1];
                    int type = towers[i][2];
                    int rangeSize = 0;
                    
                    int damage = 0;

                    if (type == 1) {
                        rangeSize = 96;
                        damage = 1;
                    } else if (type == 2) {
                        rangeSize = 128;
                        damage = 2;
                    } else if (type == 3) {
                        rangeSize = 150;
                        damage = 3;
                    }


                    int towerCenterX = locationX + tileSize / 2;
                    int towerCenterY = locationY + tileSize / 2;

                    for (int j = enemies.size() - 1; j >= 0; j--) {
                        Enemy enemy = enemies.get(j);

                        Point current = pathTiles.get(characterIndex);

                        int enemyX = current.x + tileSize / 2;
                        int enemyY = current.y + tileSize / 2;

                        double distance = Math.sqrt(
                            Math.pow(enemyX - towerCenterX, 2) +
                            Math.pow(enemyY - towerCenterY, 2)
                        );

                        if (distance <= rangeSize) {
                            enemy.health_mon -= damage;
                            if (enemy.health_mon <= 0) {
                                enemies.remove(j);
                                System.out.println("Enemy died!");
                            }
                        }

                    }
                }
        }      
    }
}
