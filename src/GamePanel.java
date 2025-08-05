import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.*;
import java.util.List;

public class GamePanel extends JPanel implements ActionListener {   //grid kde snake funguje Jpanel je vevnitř Jframe

    //jdeme zakomponovat snaka do gamepanelu
    private final Snake snake;

    // at se had hýbe když zapeneme hru
    private final Timer timer;
    private int score = 0;
    private final List<Integer> lastScores = new ArrayList<>();
    private int highScore = 0;
    private boolean directionChanged = false;
    private boolean gameOver = false;
    private boolean gameStarted = false;

    private final List<Apple> apples = new ArrayList<>();

    public GamePanel() {
        this.setPreferredSize(new Dimension(NewSnakeGame.SCREEN_WIDTH, NewSnakeGame.SCREEN_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);

        this.timer = new Timer(NewSnakeGame.DELAY, this);  //jak často se bude překreslovat obrazovka .listener´=.kt. třída počuva na tento timer
        this.snake = new Snake(3, NewSnakeGame.UNIT_SIZE);
        this.addKeyListener(new MyKeyAdapter()); //key je klíč na klávesnici
        //zapnuti timeru

        //this.timer.start();
        spawnApples();


    }
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(NewSnakeGame.SCREEN_WIDTH, NewSnakeGame.SCREEN_HEIGHT);
    }

    @Override
    protected void paintComponent(Graphics g) {  //okynko do ktereho mužeme kreslit
        super.paintComponent(g);
        if (!gameStarted) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 28));
            String welcomeMsg = "Welcome to Snake!";
            String instructionMsg = "Press any key to begin";
            FontMetrics metrics = g.getFontMetrics();

            int welcomeX = (NewSnakeGame.SCREEN_WIDTH - metrics.stringWidth(welcomeMsg)) / 2;
            int welcomeY = NewSnakeGame.SCREEN_HEIGHT / 2 - 20;
            int instructionX = (NewSnakeGame.SCREEN_WIDTH - metrics.stringWidth(instructionMsg)) / 2;
            int instructionY = welcomeY + 40;

            g.drawString(welcomeMsg, welcomeX, welcomeY);
            g.drawString(instructionMsg, instructionX, instructionY);
            return;
        }

        System.out.println("Snake's next step");

//vykresluju hranice
        drawBorders(g);

//vykreslení mřížky
        g.setColor(new Color(26, 25, 25)); //šedá mřížka

//kreslíme řádky a sloupce
        for (int i = 0; i < NewSnakeGame.SCREEN_WIDTH / NewSnakeGame.UNIT_SIZE; i ++) {
            g.drawLine(i * NewSnakeGame.UNIT_SIZE, 0, i * NewSnakeGame.UNIT_SIZE, NewSnakeGame.SCREEN_HEIGHT);
            g.drawLine(0, i * NewSnakeGame.UNIT_SIZE, NewSnakeGame.SCREEN_WIDTH, i * NewSnakeGame.UNIT_SIZE);
        }
// had
        this.snake.draw(g);

//vykreslim jabka
        for (Apple apple : apples) {
            apple.draw(g);
        }
//dead-o
        if (snake.isDead()) {
            g.setColor(new Color(250, 27, 27, 194)); // průhledná červená
            g.setFont(new Font("Arial", Font.BOLD, 72));
            FontMetrics metrics = g.getFontMetrics();
            String msg = "GAME OVER";
            int x = (NewSnakeGame.SCREEN_WIDTH - metrics.stringWidth(msg)) / 2;
            int y = NewSnakeGame.SCREEN_HEIGHT / 2;
            g.drawString(msg, x, y);

// score po game over
            g.setColor(new Color(255, 255, 255, 200)); // bílá s průhledností
            g.setFont(new Font("Arial", Font.BOLD, 28));
            String scoreMsg = "Score: " + score;
            int scoreX = (NewSnakeGame.SCREEN_WIDTH - g.getFontMetrics().stringWidth(scoreMsg)) / 2;
            int scoreY = y + 50;
            g.drawString(scoreMsg, scoreX, scoreY);
// highscore
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            String highScoreMsg = "Highscore: " + highScore;
            int highScoreX = (NewSnakeGame.SCREEN_WIDTH - g.getFontMetrics().stringWidth(highScoreMsg)) / 2;
            int highScoreY = scoreY + 30;
            g.drawString(highScoreMsg, highScoreX, highScoreY);


// seznam poslednich score
            int listY = highScoreY + 40;  // a až pod highscore vykreslit seznam
            g.drawString("Last 5 scores:", scoreX, listY);

            int offset = 22;
            for (int i = 0; i < lastScores.size(); i++) {
                String ordinal = (i + 1) + getOrdinal(i + 1);  // třeba "2nd", "3rd"
                String s = ordinal + " Game: " + lastScores.get(i);
                g.drawString(s, scoreX, listY + (i + 1) * offset);
            }
//restart game
            String restartMsg = "Press any key for a new game";
            g.setFont(new Font("Arial", Font.PLAIN, 12));
            int restartX = (NewSnakeGame.SCREEN_WIDTH - g.getFontMetrics().stringWidth(restartMsg)) / 2;
            int restartY = listY + (lastScores.size() + 2) * offset;
            g.drawString(restartMsg, restartX, restartY);
        }

//score tabulka
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 20));


        String scoreText = "Score: " + score;
        int textWidth = g.getFontMetrics().stringWidth(scoreText);

//vykresleni tabulky
        int borderThickness = 0;
        int x = getWidth() - textWidth - borderThickness - 105;
        int y = borderThickness + g.getFontMetrics().getAscent();

        g.drawString(scoreText, x, y);

    }

    protected void drawBorders(Graphics g) {
        g.setColor((new Color(75, 140, 123)));
        int a = NewSnakeGame.UNIT_SIZE;
        int b = NewSnakeGame.SCREEN_WIDTH;
        int c = NewSnakeGame.SCREEN_HEIGHT;
        //horní okraj, dolní, levý a pravý
        g.fillRect(0,0, b, a);
        g.fillRect(0,c - a, b, a);
        g.fillRect(0,0, a, c);
        g.fillRect(b - a, 0, a, c);
    }

//každych xms se nam vykresli znova gamepanel
    @Override
    public void actionPerformed(ActionEvent e) {
        this.snake.move();
        directionChanged = false;

        if (this.snake.checkWallCollision() || this.snake.checkSelfCollision()) {
            System.out.println("GAME OVER");
            snake.setDead(true);
            gameOver = true;
            System.out.println("isDead set to: " + snake.isDead());

            if (score > highScore) {
                highScore = score;
            }

            lastScores.add(score);
            if (lastScores.size() > 5) {
                lastScores.remove(0);
            }

            timer.stop();
            repaint();
            return;
            //konec hry
        }
        checkAppleCollision();
        repaint();
    }

    private void checkAppleCollision() {
        Set<Integer> eatenApples = new HashSet<>();

        for (int i = apples.size() - 1; i >= 0; i--) {
            Apple apple = apples.get(i);
            if (snake.getHeadX() == apple.getX() && snake.getHeadY() == apple.getY()) {
                score += apple.getValue();
                snake.grow();
                eatenApples.add(apple.getValue());
                apples.remove(i);
            }
        }

        if (!eatenApples.isEmpty()) {
            respawnEatenApples(eatenApples);
        }
    }
    private void respawnEatenApples(Set<Integer> eaten) {
        Random random = new Random();

        for (int value : eaten) {
            Color color;

            switch (value) {
                case 1:
                    color = new Color(225, 191, 7); // yellow
                    break;
                case 2:
                    color = new Color(225, 91, 7);  // orange
                    break;
                case 3:
                    color = new Color(225, 7, 65);  // red
                    break;
                default:
                    continue; // unknown value, skip
            }

            apples.add(new Apple(
                    getRandomGridCoord(random, NewSnakeGame.SCREEN_WIDTH),
                    getRandomGridCoord(random, NewSnakeGame.SCREEN_HEIGHT),
                    color,
                    value));
        }
    }

    class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) { //když se hybe had doprava mužeme ho otočit jen nahoru nebo dolu
            if (!gameStarted) {
                gameStarted = true;
                timer.start();
                repaint();
                return;
            }

            if (gameOver) {
                restartGame();
                return;
            }

            if (directionChanged) return;

            switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                        if(snake.getDirection() != Direction.RIGHT) {
                            snake.setDirection(Direction.LEFT);
                            directionChanged = true;
                        }
                        break;
                    case KeyEvent.VK_RIGHT:  //posouvám se doprava a tam můžu když se právě neposouvám doleva
                        if(snake.getDirection() != Direction.LEFT) {
                            snake.setDirection(Direction.RIGHT);
                            directionChanged = true;
                        }
                        break;
                    case KeyEvent.VK_UP:
                        if(snake.getDirection() != Direction.DOWN) {
                            snake.setDirection(Direction.UP);
                            directionChanged = true;
                        }
                        break;
                    case KeyEvent.VK_DOWN:
                        if(snake.getDirection() != Direction.UP) {
                            snake.setDirection(Direction.DOWN);
                            directionChanged = true;
                        }
                        break;
            }
        }
    }


//nahodne umistěni jablek

    private void spawnApples() {
        apples.clear();
        Random random = new Random();

//jabka- logika jejich vytvařeni
        apples.add(new Apple(
                getRandomGridCoord(random, NewSnakeGame.SCREEN_WIDTH),
                getRandomGridCoord(random, NewSnakeGame.SCREEN_HEIGHT),
                new Color(225, 191, 7), 1));

        apples.add(new Apple(
                getRandomGridCoord(random, NewSnakeGame.SCREEN_WIDTH),
                getRandomGridCoord(random, NewSnakeGame.SCREEN_HEIGHT),
                new Color(225, 91, 7), 2));

        apples.add(new Apple(
                getRandomGridCoord(random, NewSnakeGame.SCREEN_WIDTH),
                getRandomGridCoord(random, NewSnakeGame.SCREEN_HEIGHT),
                new Color(225, 7, 65), 3));
    }

//    private boolean containsAppleWithValue(int value) {
//        for (Apple apple : apples) {
//            if (apple.getValue() == value) {
//                return true;
//            }
//        }
//        return false;
//    }

    private void restartGame() {
        score = 0;
        directionChanged = false;
        gameOver = false;
        snake.reset();
        spawnApples();
        timer.start();
        repaint();
        gameStarted = false;
    }

    private int getRandomGridCoord(Random random, int limit) {
        return NewSnakeGame.UNIT_SIZE * (
                random.nextInt((limit - 2 * NewSnakeGame.UNIT_SIZE) / NewSnakeGame.UNIT_SIZE) + 1
        );

    }

//tabulka
    private String getOrdinal(int number) {
        if (number % 100 >= 11 && number % 100 <= 13) return "th";
        switch (number % 10) {
            case 1: return "st";
            case 2: return "nd";
            case 3: return "rd";
            default: return "th";
        }
    }
}


