import java.awt.*;

public class Apple {

    private int x;
    private int y;
    private final Color color;
    private final int value;

    public Apple(int x, int y, Color color, int value) {
        this.x = x;
        this.y = y;
        this.color = color;
        this.value = value;
    }

    public void draw(Graphics g) {
        // jabko
        g.setColor(color);
        g.fillOval(x, y, NewSnakeGame.UNIT_SIZE, NewSnakeGame.UNIT_SIZE);

        // reflection - vlevo
        g.setColor(new Color(255, 255, 255, 180));
        g.fillOval(x + NewSnakeGame.UNIT_SIZE / 5, y + NewSnakeGame.UNIT_SIZE / 5, NewSnakeGame.UNIT_SIZE / 4, NewSnakeGame.UNIT_SIZE / 4);

        // stopka
        g.setColor(new Color(102, 51, 0));
        g.fillRect(x + NewSnakeGame.UNIT_SIZE / 2 - 2, y - 4, 4, 8);

        // listek
        g.setColor(new Color(34, 139, 34));
        g.fillOval(x + NewSnakeGame.UNIT_SIZE / 2, y - NewSnakeGame.UNIT_SIZE / 4, NewSnakeGame.UNIT_SIZE / 3, NewSnakeGame.UNIT_SIZE / 4);
    }


    public Rectangle getBounds(int unitSize) {
        return new Rectangle(x, y, unitSize, unitSize);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getValue() {
        return value;
    }
}



