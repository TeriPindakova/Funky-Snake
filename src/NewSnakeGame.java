import javax.swing.*;

public class NewSnakeGame extends JFrame {

    public static final int SCREEN_WIDTH = 600;
    public static final int SCREEN_HEIGHT = 600;
    public static final int UNIT_SIZE = 20;
    public static final int DELAY = 110;   //milisekund - rychlost hada

    public NewSnakeGame() {
        this.setTitle("Funky Snake Game");//nadefinujeme okýnko
        GamePanel gamePanel = new GamePanel();
        this.add(gamePanel);
        this.pack();
        this.setVisible(true);
        this.setLocationRelativeTo(null); // bude ve středě okna
        this.setResizable(false); //user nebude měnit velikost okna
        this.setDefaultCloseOperation(EXIT_ON_CLOSE); // ukončení aplikace
    }

    public static void main(String[] args) {
        //zadáme aby se nám nestalo že se objeví bílé okno
        SwingUtilities.invokeLater(NewSnakeGame::new);
    }
}
