import java.awt.*;

public class Snake {
    //tělo hada je definovane x a y souřadnicemi
    private final int[] x;
    private final int[] y;
    private int bodyParts;
    private Direction direction;  //jakými směry se pohybuje
    private final int unitSize; //jak je velká 1 část jeho těla
    private final int initialSize;

    //konstanta pro maximální počet segementů hada
    private static final int GAME_UNIT = 300;

    public Snake(int initialSize, int unitSize) {
        this.unitSize = unitSize;
        this.initialSize = initialSize;
        this.direction = Direction.RIGHT; //počatečni pozice hlavy kam se dívá
        this.x = new int[GAME_UNIT];
        this.y = new int[GAME_UNIT];
        this.bodyParts = initialSize;

        //inicializujeme počateční pozici hada
        for (int i = 0; i < bodyParts; i++) { //hlava i tělo dokupy
            this.x[i] = 100 - i * this.unitSize;
            this.y[i] = 100; //takto mame nejdřiv hlavu a pak tělo
        }

    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    //dead-o snake
    private boolean isDead = false;

    public void setDead(boolean dead) {
        this.isDead = dead;
    }

    public boolean isDead() {
        return isDead;
    }


//v game panel vykreslujeme přes graphics
    public void draw(Graphics g) {
//tělo
        for (int i = 1; i < this.bodyParts; i++) {
            int greenValue = Math.max(0, 217 - i * 6);
            g.setColor(new Color(101, greenValue, 165));
            g.fillRect(this.x[i], this.y[i], this.unitSize, this.unitSize);
        }
//hlava
        g.setColor(new Color(101, 217, 165));
        //00 jsou hlava, unit size 1 políčko těla
        g.fillRect(this.x[0], this.y[0], this.unitSize, this.unitSize);

//oci
        if (!isDead) {
            g.setColor(Color.BLACK);
            //prave oko
            g.fillRect(x[0] + this.unitSize / 4, y[0] + this.unitSize / 4, this.unitSize / 8, this.unitSize / 8);
            //leve oko
            g.fillRect(x[0] + this.unitSize * 3 / 4 - this.unitSize / 8, y[0] + this.unitSize / 4, this.unitSize / 8, this.unitSize / 8);
        } else {
            g.setColor(Color.RED);
            int eyeSize = unitSize / 4;
            int eyeX1 = x[0] + unitSize / 4;
            int eyeY1 = y[0] + unitSize / 4;
            int eyeX2 = x[0] + unitSize * 3 / 4 - eyeSize;
            int eyeY2 = eyeY1;

            // první X
            g.drawLine(eyeX1, eyeY1, eyeX1 + eyeSize, eyeY1 + eyeSize);
            g.drawLine(eyeX1 + eyeSize, eyeY1, eyeX1, eyeY1 + eyeSize);

            // druhé X
            g.drawLine(eyeX2, eyeY2, eyeX2 + eyeSize, eyeY2 + eyeSize);
            g.drawLine(eyeX2 + eyeSize, eyeY2, eyeX2, eyeY2 + eyeSize);
        }

//jazyk
        g.setColor(Color.RED);
        int tongueSize = unitSize / 8;
        for (int i = 0; i < 4; i++) {
            int tongueX = 0;
            int tongueY = 0;

            switch (direction) {
                case UP:
                    tongueX = x[0] + unitSize / 2 - tongueSize / 2;
                    tongueY = y[0] - (i + 1) * tongueSize;
                    break;
                case DOWN:
                    tongueX = x[0] + unitSize / 2 - tongueSize / 2;
                    tongueY = y[0] + unitSize + i * tongueSize;
                    break;
                case LEFT:
                    tongueX = x[0] - (i + 1) * tongueSize;
                    tongueY = y[0] + unitSize / 2 - tongueSize / 2;
                    break;
                case RIGHT:
                    tongueX = x[0] + unitSize + i * tongueSize;
                    tongueY = y[0] + unitSize / 2 - tongueSize / 2;
                    break;
            }
            g.fillRect(tongueX, tongueY, tongueSize, tongueSize);
        }
    }

    public void move() {
        // aby se had nehybal, když je mrtvý
        if (isDead) {
            return;
        }
// Ochrana proti překročení velikosti pole
        if (bodyParts >= x.length - 1) {
            System.out.println("SNAKE IS TOO LONG!");
            return;
        }
// posun těla
        for (int i = this.bodyParts; i > 0; i--) {
            this.x[i] = this.x[i - 1];
            this.y[i] = this.y[i - 1];
        }
// posun hlavy podle směru
        switch (this.direction) {
            case UP:
                y[0] -= this.unitSize;
                break;
            case DOWN:
                y[0] += this.unitSize;
                break;
            case LEFT:
                x[0] -= this.unitSize;
                break;
            case RIGHT:
                x[0] += this.unitSize;
                break;
        }
    }

    public void grow() {
        bodyParts++;
    }

    public boolean checkWallCollision() {
        return  x[0] < NewSnakeGame.UNIT_SIZE ||
                x[0] >= NewSnakeGame.SCREEN_WIDTH - NewSnakeGame.UNIT_SIZE ||
                y[0] < NewSnakeGame.UNIT_SIZE ||
                y[0] >= NewSnakeGame.SCREEN_HEIGHT - NewSnakeGame.UNIT_SIZE;
    }

    public boolean checkSelfCollision() {
        for (int i = 1; i < bodyParts; i++) {
            if (x[0] == x[i] && y[0] == y[i]) {
                return true;
            }
        }
        return false;
    }

    public int getHeadX() {
        return x[0];
    }

    public int getHeadY() {
        return y[0];
    }

    //reset hry
    public void reset() {
        this.bodyParts = initialSize;
        this.direction = Direction.RIGHT;
        this.isDead = false;

        // Nastav počáteční pozici těla
        for (int i = 0; i < bodyParts; i++) {
            this.x[i] = 100 - i * this.unitSize;
            this.y[i] = 100;
        }
    }
}

