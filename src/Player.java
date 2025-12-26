/**
 * Responsible for keeping track of player,
 * NO input-taking, just methods for what inputs should do
 */
public class Player {
    private Vector2D position;
    private int life = 1000;
    private int energy = 500;
    private int trapCount = 0;
    private int score = 0;

    Player(Vector2D position) {
        this.position = position;
    }

    /**
     * The direction to go when we can move
     */
    private Vector2D projectedDirection = new Vector2D(0, 0);

    /**
     * Tries to move to the given direction on the next game update
     *
     * @param direction The direction to move in
     */
    public void compelToMove(int direction) {
        switch (direction) {
            case Game.DIR_UP:
                projectedDirection = Vector2D.UP;
                break;
            case Game.DIR_DOWN:
                projectedDirection = Vector2D.DOWN;
                break;
            case Game.DIR_LEFT:
                projectedDirection = Vector2D.LEFT;
                break;
            case Game.DIR_RIGHT:
                projectedDirection = Vector2D.RIGHT;
                break;
        }
    }

    /**
     * Called with each game tick (~100ms) by {@link Game} to ensure that the player runs with the clock
     *
     * @param game  The game instance which has called the method. Can be used to lookup information.
     * @param ticks How many ticks (~100ms) have passed since the game started.
     */
    public void gameUpdate(Game game, long ticks) {
        // First check if player is on a trap and collect it
        collect(game.getMaze());

        // Do harm
        if (game.snakeAt(position.add(Vector2D.UP)) != null) {
            life -= 1;
        }
        if (game.snakeAt(position.add(Vector2D.DOWN)) != null) {
            life -= 1;
        }
        if (game.snakeAt(position.add(Vector2D.LEFT)) != null) {
            life -= 1;
        }
        if (game.snakeAt(position.add(Vector2D.RIGHT)) != null) {
            life -= 1;
        }
        if (game.getComputer().getPosition().sub(position).length() == 1) {
            life -= 30;
        }
        if (life <= 0) {
            game.gameOver();
        }

        Vector2D newPosition = position.add(projectedDirection);
        // Check if the player can move in the projected direction
        boolean resetDirection = true;
        if (canMoveTo(game, newPosition)) {
            if (energy > 0) {
                // Move the player
                position = newPosition;
                energy--;
            } else if (ticks % 2 == 0) {
                // If the player is out of energy, they can only move every 2 ticks
                position = newPosition;
            } else {
                resetDirection = false;
            }
        }
        if (resetDirection) {
            projectedDirection = new Vector2D(0, 0);
        }

        // Check again after movement
        collect(game.getMaze());
    }

    /**
     * Checks if the player can move to the given position
     *
     * @param game     The game state
     * @param position The position to check
     * @return True if the player can move to the position, false otherwise
     */
    private boolean canMoveTo(Game game, Vector2D position) {
        char[][] maze = game.getMaze();
        if (position.equals(this.position)) {
            return false; // Can't move to the same position
        }
        // Don't collide with the computer
        if (game.getComputer().getPosition().equals(position)) {
            return false;
        }
        // Don't collide with any snakes
        SingleLinkedList snakes = game.getSnakes();
        SingleLinkedListNode temp = snakes.getHead();
        while (temp != null) {
            Snake snake = (Snake) temp.getData();
            if (snake == null) {
                temp = temp.getLink();
                continue;
            }
            if (snake.getHead().equals(position)) {
                return false;
            }
            SingleLinkedList parts = snake.getParts();
            SingleLinkedListNode tempPart = parts.getHead();
            while (tempPart != null) {
                Snake.SnakePart part = (Snake.SnakePart) tempPart.getData();
                if (part.getPosition().equals(position)) {
                    return false;
                }
                tempPart = tempPart.getLink();
            }
            temp = temp.getLink();
        }

        char cell = maze[position.getY()][position.getX()];
        return (cell == ' ') || (('1' <= cell) && (cell <= '3')) || (cell == '@') || (cell == '.');
    }

    public void collect(char[][] maze) {
        if (maze[position.getY()][position.getX()] == '@') {
            trapCount++;
            setTrapCount(trapCount);
            maze[position.getY()][position.getX()] = ' ';
        }
        if (maze[position.getY()][position.getX()] == '1') {
            score += 1;
            energy += 50;
            maze[position.getY()][position.getX()] = ' ';
        }
        if (maze[position.getY()][position.getX()] == '2') {
            score += 4;
            energy += 150;
            maze[position.getY()][position.getX()] = ' ';
        }
        if (maze[position.getY()][position.getX()] == '3') {
            score += 16;
            energy += 250;
            maze[position.getY()][position.getX()] = ' ';
        }
    }

    public void placeTrap(Game game, char[][] maze, Vector2D position, Player p, long ticks) {
        int count = p.getTrapCount();
        if (maze[position.getY()][position.getX()] == ' ' && count >= 1) {
            maze[position.getY()][position.getX()] = '=';
            count--;
            p.setTrapCount(count);

            // Add this trap to the game's trap tracking arrays
            // We need to access the Game instance to do this
            // Add the trap to tracking arrays
            game.addTrap(position);
        }
    }

    public int getLife() {
        return life;
    }

    public void setLife(int life) {
        this.life = life;
    }

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    public int getTrapCount() {
        return trapCount;
    }

    public void setTrapCount(int trapCount) {
        this.trapCount = trapCount;
    }

    public Vector2D getPosition() {
        return position;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
