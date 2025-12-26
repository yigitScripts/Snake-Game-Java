import enigma.console.Console;
import enigma.console.TextAttributes;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.*;

public class Game {
    public static final int DIR_UP = 0;      // > These 4 are used to keep track of the direction
    public static final int DIR_DOWN = 1;    // >
    public static final int DIR_LEFT = 2;    // >
    public static final int DIR_RIGHT = 3;   // >

    /**
     * The maze after being loaded from maze.txt (loaded by the constructor)
     */
    private final char[][] maze = new char[23][55];
    /**
     * Whether the game is running or has stopped/hasn't begun yet.
     */
    private boolean running = false;
    /**
     * The key listener used by the game
     */
    private final KeyListener keyListener;
    /**
     * The enigma console of the game
     */
    private Console console;
    /**
     * The player
     */
    private final Player player;
    /**
     * The computer C player (not the snakes)
     */
    private final Computer computer;
    /**
     * The input queue
     */
    private final CircularQueue inputQueue = new CircularQueue(15);
    /**
     * The snake list
     */
    private final SingleLinkedList snakes = new SingleLinkedList();

    private final CircularQueue traps = new CircularQueue(23 * 55);
    private static final byte TRAP_LIFETIME = 100;
    private long ticks = 0;
    private int nextSnakeId = 0;

    public Game(Console console) throws IOException {
        this.console = console;
        BufferedReader mazeReader = new BufferedReader(new FileReader("resources/maze.txt"));
        for (int i = 0; i < maze.length; i++) {
            for (int j = 0; j < maze[i].length; j++) {
                int ch = mazeReader.read();
                // If end of stream reached, before filling the maze, default to filling with spaces
                if (ch == -1) {
                    maze[i][j] = ' ';
                } else {
                    maze[i][j] = (char) ch;
                }
            }
            // Use readLine to skip to the next line
            mazeReader.readLine();
        }
        mazeReader.close();
        Game game = this;

        keyListener = new KeyListener() {
            public void keyTyped(KeyEvent e) {
            }

            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_Q) {
                    running = false;
                }

                if (e.getKeyCode() == KeyEvent.VK_UP) {
                    player.compelToMove(DIR_UP);
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    player.compelToMove(DIR_DOWN);
                } else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                    player.compelToMove(DIR_LEFT);
                } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    player.compelToMove(DIR_RIGHT);
                } else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    // When space is pressed, place a trap at player's current position
                    player.placeTrap(game, maze, player.getPosition(), player, ticks);
                }

            }

            public void keyReleased(KeyEvent e) {
            }
        };

        // Create the player
        player = new Player(getRandomEmptyPosition());
        computer = new Computer(getRandomEmptyPosition());

        // Put 30 random items in the maze
        for (int i = 0; i < 30; i++) {
            Vector2D position = getRandomEmptyPosition();
            char item = generateRandomItem();
            if (item != 'S') {
                maze[position.getY()][position.getX()] = item;
            } else {
                snakes.addFirst(new Snake(this, position));
            }
        }

        // Fill the input queue with random items
        while (!inputQueue.isFull()) {
            inputQueue.enqueue(generateRandomItem());
        }
    }

    /**
     * Generates an item randomly with the following probabilities:
     * - 50% probability to return '1'
     * - 25% probability to return '2'
     * - 13% probability to return '3'
     * - 9% probability to return '@'
     * - 3% probability to return 'S'
     *
     * @return The generated item
     */
    private char generateRandomItem() {
        int random = (int) (Math.random() * 100);
        if (random < 50) {
            return '1';
        } else if (random < 75) {
            return '2';
        } else if (random < 88) {
            return '3';
        } else if (random < 97) {
            return '@';
        } else {
            return 'S';
        }
    }

    /**
     * Generates and returns a new Vector2D with random xy-coordinates.
     *
     * @return The generated vector
     * @implNote This function will keep generating random coordinates until it finds an empty one.
     */
    private Vector2D getRandomEmptyPosition() {
        Vector2D position;
        do {
            position = Vector2D.withRandomCoordinates(maze[0].length, maze.length);
        } while (!isEmptyPosition(position));
        return position;
    }

    private boolean isEmptyPosition(Vector2D position) {
        SingleLinkedListNode temp = snakes.getHead();
        while (temp != null) {
            Snake tempSnake = (Snake) temp.getData();
            if (tempSnake == null) {
                temp = temp.getLink();
                continue;
            }
            if (tempSnake.getHead().equals(position)) {
                return false;
            }
            SingleLinkedListNode tempSnakePart = tempSnake.getParts().getHead();
            while (tempSnakePart != null) {
                if (((Snake.SnakePart) tempSnakePart.getData()).getPosition().equals(position)) {
                    return false;
                }
                tempSnakePart = tempSnakePart.getLink();
            }
            temp = temp.getLink();
        }
        if (maze[position.getY()][position.getX()] != ' ') return false;
        if (position.equals(player != null ? player.getPosition() : null)) return false;
        if (position.equals(computer != null ? computer.getPosition() : null)) return false;
        return true;
    }

    public char[][] getMaze() {
        return maze;
    }

    public void run() throws InterruptedException {
        running = true;
        console.getTextWindow().addKeyListener(keyListener);

        long prevTime = System.currentTimeMillis();
        while (running) {
            long delta = System.currentTimeMillis() - prevTime;
            clearScreen(console);

            console.getTextWindow().setCursorPosition(0, 0);
            console.getTextWindow().output(String.format("∆t=%-3d", delta));
            prevTime += delta;

            // Print Maze
            for (int i = 0; i < maze.length; i++) {
                for (int j = 0; j < maze[i].length; j++) {
                    switch (maze[i][j]) {
                        case '#':
                            console.getTextWindow()
                                    .output(j, i + 1, maze[i][j], new TextAttributes(Color.BLACK, Color.WHITE));
                            break;
                        default:
                            console.getTextWindow().output(j, i + 1, maze[i][j]);
                            break;
                    }
                }
            }

            console.getTextWindow().setCursorPosition(maze[0].length + 1, 1);
            console.getTextWindow().output("Input");
            console.getTextWindow().setCursorPosition(maze[0].length + 1, 2);
            console.getTextWindow().output("<<<<<<<<<<<<<<<", new TextAttributes(Color.BLACK, Color.WHITE));
            console.getTextWindow().setCursorPosition(maze[0].length + 1, 3);
            for (int i = 0; i < inputQueue.size(); i++) {
                console.getTextWindow().output((char) inputQueue.peek());
                inputQueue.enqueue(inputQueue.dequeue());
            }
            console.getTextWindow().setCursorPosition(maze[0].length + 1, 4);
            console.getTextWindow().output("<<<<<<<<<<<<<<<", new TextAttributes(Color.BLACK, Color.WHITE));

            console.getTextWindow().setCursorPosition(maze[0].length + 1, 6);
            console.getTextWindow().output(String.format("Time    : %5d", ticks / 10));

            console.getTextWindow().setCursorPosition(maze[0].length + 1, 8);
            console.getTextWindow().output("--- Player ---");
            console.getTextWindow().setCursorPosition(maze[0].length + 1, 9);
            console.getTextWindow().output(String.format(" Energy :%5d", player.getEnergy()));
            console.getTextWindow().setCursorPosition(maze[0].length + 1, 10);
            console.getTextWindow().output(String.format(" Life   :%5d", player.getLife()));
            console.getTextWindow().setCursorPosition(maze[0].length + 1, 11);
            console.getTextWindow().output(String.format(" Trap   :%5d", player.getTrapCount()));
            console.getTextWindow().setCursorPosition(maze[0].length + 1, 12);
            console.getTextWindow().output(String.format(" Score  :%5d", player.getScore()));
            console.getTextWindow().setCursorPosition(maze[0].length + 1, 14);
            console.getTextWindow().output("---Computer---");
            console.getTextWindow().setCursorPosition(maze[0].length + 1, 15);
            console.getTextWindow().output(String.format(" S Robot:%5d", snakes.size()));
            console.getTextWindow().setCursorPosition(maze[0].length + 1, 16);
            console.getTextWindow().output(String.format(" Score  :%5d", computer.getScore()));
            // Print Player
            console.getTextWindow().output(
                    player.getPosition().getX(),
                    player.getPosition().getY() + 1,
                    'P',
                    new TextAttributes(Color.CYAN, Color.BLACK)
            );

            // Print Computer
            console.getTextWindow().output(
                    computer.getPosition().getX(),
                    computer.getPosition().getY() + 1,
                    'C',
                    new TextAttributes(Color.ORANGE, Color.BLACK)
            );

            // Print Snakes
            SingleLinkedListNode temp = snakes.getHead();
            while (temp != null) {
                Snake snake = (Snake) temp.getData();
                if (snake == null) {
                    temp = temp.getLink();
                    continue;
                }
                snake.display(console);
                temp = temp.getLink();
            }

            // Do Game Updates
            player.gameUpdate(this, ticks);
            computer.gameUpdate(this, ticks);
            temp = snakes.getHead();
            while (temp != null) {
                Snake snake = (Snake) temp.getData();
                if (snake == null) {
                    temp = temp.getLink();
                    continue;
                }
                snake.gameUpdate(this, ticks);
                temp = temp.getLink();
            }

            // Clean up after snakes set to null every 50 ticks
            if (ticks % 50 == 0) {
                snakes.removeAll(null);
            }

            // Use input queue
            if (ticks % 20 == 0) {
                char input = (char) inputQueue.dequeue();
                Vector2D position = getRandomEmptyPosition();
                inputQueue.enqueue(generateRandomItem());
                if (input != 'S') {
                    maze[position.getY()][position.getX()] = input;
                } else {
                    snakes.addFirst(new Snake(this, position));
                }
            }

            // Update trap timers and remove expired traps
            updateTraps();

            // ... rest of game loop ...
            ticks++;
            // Why 98ms? Because our game loop takes around 2ms, so this makes it around 100ms

            Thread.sleep(98);
        }
        console.getTextWindow().removeKeyListener(keyListener);
        console = null;
    }


    public void addTrap(Vector2D position) {
        traps.enqueue(new Trap(position));
    }

    private void updateTraps() {
        int initialSize = traps.size();
        for (int i = 0; i < initialSize; i++) {
            Trap trap = (Trap) traps.dequeue();
            // Check if this trap has expired
            if (trap.getTrapTicks() > TRAP_LIFETIME) {
                // This trap has expired, remove it if it's still there
                Vector2D pos = trap.getPosition();
                if (maze[pos.getY()][pos.getX()] == '=') {
                    maze[pos.getY()][pos.getX()] = ' ';
                }
                continue;
            }
            trap.incrementTick();
            traps.enqueue(trap);
        }
    }

    /**
     * Clears the screen by filling it with spaces
     */
    public static void clearScreen(Console console) {
        for (int i = 0; i < console.getTextWindow().getRows(); i++) {
            for (int j = 0; j < console.getTextWindow().getColumns(); j++) {
                console.getTextWindow().output(j, i, ' ', new TextAttributes(Color.WHITE, Color.BLACK));
            }
        }
    }

    /**
     * Picks a random treasure from the maze to target and returns its coordinates
     *
     * @return The coordinates of the target treasure
     */
    public Vector2D pickTargetTreasure() {
        Stack treasures = new Stack(maze.length * maze[0].length);
        for (int i = 0; i < maze.length; i++) {
            for (int j = 0; j < maze[i].length; j++) {
                if ('1' <= maze[i][j] && maze[i][j] <= '3' || maze[i][j] == '@') {
                    treasures.push(new Vector2D(j, i));
                }
            }
        }
        int index = (int) (Math.random() * treasures.size());
        while (index > 0) {
            treasures.pop();
            index--;
        }
        return (Vector2D) treasures.pop();
    }

    public Computer getComputer() {
        return computer;
    }

    public Player getPlayer() {
        return player;
    }

    public SingleLinkedList getSnakes() {
        return snakes;
    }

    public SnakeCollision snakeAt(Vector2D move) {
        SingleLinkedListNode temp = snakes.getHead();
        while (temp != null) {
            Snake snake = (Snake) temp.getData();
            if (snake == null) {
                temp = temp.getLink();
                continue;
            }
            if (snake.getHead().equals(move)) {
                return new SnakeCollision(snake, null);
            }
            SingleLinkedList parts = snake.getParts();
            SingleLinkedListNode tempPart = parts.getHead();
            while (tempPart != null) {
                Snake.SnakePart snakePart = (Snake.SnakePart) tempPart.getData();
                if (snakePart.getPosition().equals(move)) {
                    return new SnakeCollision(snake, snakePart);
                }
                tempPart = tempPart.getLink();
            }
            temp = temp.getLink();
        }
        return null;
    }

    public int nextId() {
        return nextSnakeId++;
    }


    public void removeSnake(Snake snake) {
        SingleLinkedListNode temp = snakes.getHead();
        if (temp == null) {
            return;
        }
        while (temp != null) {
            Snake tempSnake = (Snake) temp.getData();
            if (tempSnake == null) {
                temp = temp.getLink();
                continue;
            }
            if (tempSnake.getUniqueId() == snake.getUniqueId()) {
                temp.setData(null);
                return;
            }
            temp = temp.getLink();
        }
    }

    public void gameOver() {
        running = false;
        clearScreen(console);
        OrderedDoubleLinkedList highScores = readHighScores();
        console.getTextWindow().setCursorPosition(0, 0);
        console.getTextWindow().output("Game Over");
        console.getTextWindow().setCursorPosition(0, 1);
        console.getTextWindow().output("Your score is: " + player.getScore());
        console.getTextWindow().setCursorPosition(0, 2);
        console.getTextWindow().output("High Scores:");
        OrderedDoubleLinkedListNode temp = highScores.getHead();
        int i;
        for (i = 3; temp != null; i++) {
            Score data = (Score) temp.getData();
            console.getTextWindow().setCursorPosition(0, i);
            console.getTextWindow().output(data.getPlayerName() + ":\t" + data.getScore());
            temp = temp.getNext();
        }
        console.getTextWindow().setCursorPosition(0, i);
        console.getTextWindow().output("Your name: ");
        String playerName = console.readLine();
        highScores.add(new OrderedDoubleLinkedListNode(player.getScore(), new Score(player.getScore(), playerName)));
        clearScreen(console);
        console.getTextWindow().setCursorPosition(0, 0);
        console.getTextWindow().output("High Scores:");
        temp = highScores.getHead();
        for (i = 1; temp != null; i++) {
            Score data = (Score) temp.getData();
            console.getTextWindow().setCursorPosition(0, i);
            console.getTextWindow().output(data.getPlayerName() + ":\t" + data.getScore());
            temp = temp.getNext();
        }
        console.readLine();
        writeHighScores(highScores);
    }

    private void writeHighScores(OrderedDoubleLinkedList highScores) {
        BufferedWriter writer;
        try {
            writer = new BufferedWriter(new FileWriter("resources/highscore.txt"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        OrderedDoubleLinkedListNode temp = highScores.getHead();
        while (temp != null) {
            Score score = (Score) temp.getData();
            try {
                writer.write(score.getPlayerName());
                writer.write("\t");
                writer.write(String.valueOf(score.getScore()));
                writer.newLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            temp = temp.getNext();
        }
        try {
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private OrderedDoubleLinkedList readHighScores() {
        OrderedDoubleLinkedList highScores = new OrderedDoubleLinkedList();
        //noinspection ForwardCompatibility
        try {
            BufferedReader reader = new BufferedReader(new FileReader("resources/highscore.txt"));
            String line;
            while ((line = reader.readLine()) != null) {
                int tabIndex = line.lastIndexOf('\t');
                if (tabIndex == -1) {
                    continue;
                }
                String name = line.substring(0, tabIndex);
                int score = Integer.parseInt(line.substring(tabIndex + 1));
                highScores.add(new OrderedDoubleLinkedListNode(score, new Score(score, name)));
            }
        } catch (IOException _) {
            try {
                //noinspection ResultOfMethodCallIgnored
                new File("resources/highscore.txt").createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return readHighScores();
        }
        return highScores;
    }
}
