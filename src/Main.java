import enigma.console.Console;
import enigma.console.TextAttributes;
import enigma.core.Enigma;

import java.awt.Color;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;

public class Main {
    /**
     * The enigma console of the game
     */
    private static Console console = Enigma.getConsole("Snakezzz", 100, 25, 24, 1);
    private static int selectedOption = 0;
    private static boolean entered = false;
    private static boolean inDifficultySelect = false;

    public static void main(String[] args) throws IOException, InterruptedException {
        KeyListener keyListener = new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {

            }

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    entered = true;
                } else if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_DOWN) {
                    selectedOption = (selectedOption + 1) % 2;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {

            }
        };
        TextAttributes highlighted = new TextAttributes(Color.BLACK, Color.WHITE);
        TextAttributes normal = new TextAttributes(Color.WHITE, Color.BLACK);
        console.getTextWindow().addKeyListener(keyListener);
        while (true) {
            Game.clearScreen(console);
            console.getTextWindow().setCursorPosition(0, 2);
            console.getTextWindow().output("    ______   __    __   ______   __    __  ________  ________  ________  ________ \n");
            console.getTextWindow().output("   /      \\ /  \\  /  | /      \\ /  |  /  |/        |/        |/        |/        |\n");
            console.getTextWindow().output("  /$$$$$$  |$$  \\ $$ |/$$$$$$  |$$ | /$$/ $$$$$$$$/ $$$$$$$$/ $$$$$$$$/ $$$$$$$$/ \n");
            console.getTextWindow().output("  $$ \\__$$/ $$$  \\$$ |$$ |__$$ |$$ |/$$/  $$ |__        /$$/      /$$/      /$$/  \n");
            console.getTextWindow().output("  $$      \\ $$$$  $$ |$$    $$ |$$  $$<   $$    |      /$$/      /$$/      /$$/   \n");
            console.getTextWindow().output("   $$$$$$  |$$ $$ $$ |$$$$$$$$ |$$$$$  \\  $$$$$/      /$$/      /$$/      /$$/    \n");
            console.getTextWindow().output("  /  \\__$$ |$$ |$$$$ |$$ |  $$ |$$ |$$  \\ $$ |_____  /$$/____  /$$/____  /$$/____ \n");
            console.getTextWindow().output("  $$    $$/ $$ | $$$ |$$ |  $$ |$$ | $$  |$$       |/$$      |/$$      |/$$      |\n");
            console.getTextWindow().output("   $$$$$$/  $$/   $$/ $$/   $$/ $$/   $$/ $$$$$$$$/ $$$$$$$$/ $$$$$$$$/ $$$$$$$$/ \n");
            console.getTextWindow().setCursorPosition(2, 14);
            console.getTextWindow().output(inDifficultySelect ? "Normal" : "Play", selectedOption == 0 ? highlighted : normal);
            console.getTextWindow().setCursorPosition(2, 15);
            console.getTextWindow().output(inDifficultySelect ? "Hard" : "Quit", selectedOption == 1 ? highlighted : normal);
            if (entered) {
                entered = false;
                if (selectedOption == 0 && !inDifficultySelect) {
                    inDifficultySelect = true;
                } else if (selectedOption == 1 && !inDifficultySelect) {
                    break;
                } else if (inDifficultySelect) {
                    console.getTextWindow().removeKeyListener(keyListener);
                    inDifficultySelect = false;
                    Snake.setSnakeTicks(selectedOption == 0 ? 4 : 2);
                    Game game = new Game(console);
                    game.run();
                    console.getTextWindow().addKeyListener(keyListener);
                }
            }
            Thread.sleep(50);
        }
        System.exit(0);
    }
}
