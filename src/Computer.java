/**
 * Responsible for keeping track of computer
 */
public class Computer {
    private Vector2D position;
    // The path to the targeted treasure
    private Stack targetPath;
    private int score;
    private Vector2D destination;
    // Haven't thought about more of its fields yet

    public Computer(Vector2D position) {
        this.position = position;
        targetPath = new Stack(0);
    }

    private boolean isTreasure(char c) {
        return ('1' <= c && c <= '3') || c == '@';
    }

    /**
     * Called with each game tick (~100ms) by {@link Game} to ensure that the computer runs with the clock
     *
     * @param game  The game instance which has called the method. Can be used to lookup information.
     * @param ticks How many ticks (~100ms) have passed since the game started.
     */
    void gameUpdate(Game game, long ticks) {
        if (ticks % Snake.getSnakeTicks() == 0) {
            // If the target path is empty, we need to choose a new target
            if (targetPath.isEmpty()) {
                chooseNewTarget(game);
            }
            Vector2D newPosition = (Vector2D) targetPath.pop();
            if (!canMoveTo(game, newPosition) || !isTreasure(game.getMaze()[destination.getY()][destination.getX()])) {
                // Empty previous targets
                targetPath.push(newPosition);
                while (!targetPath.isEmpty()) {
                    newPosition = (Vector2D) targetPath.pop();
                    if (game.getMaze()[newPosition.getY()][newPosition.getX()] == '.') {
                        game.getMaze()[newPosition.getY()][newPosition.getX()] = ' ';
                    }
                }
                chooseNewTarget(game);
                // Intentionally wait a turn
                return;
            }
            position = newPosition;
            if (game.getMaze()[position.getY()][position.getX()] == '1') {
                score++;
            }
            if (game.getMaze()[position.getY()][position.getX()] == '2') {
                score += 4;
            }
            if (game.getMaze()[position.getY()][position.getX()] == '3') {
                score += 16;
            }
            if (game.getMaze()[position.getY()][position.getX()] == '@') {
                score += 50;
            }
            game.getMaze()[position.getY()][position.getX()] = ' ';
        }
    }

    private void chooseNewTarget(Game game) {
        boolean[][] visited = new boolean[game.getMaze().length][game.getMaze()[0].length];
        // Fill visitability/visited matrix
        for (int i = 0; i < game.getMaze().length; i++) {
            for (int j = 0; j < game.getMaze()[0].length; j++) {
                visited[i][j] = game.getMaze()[i][j] == '#'; // Mark walls as visited
            }
        }
        destination = game.pickTargetTreasure();

        // Implement BFS
        CircularQueue queue = new CircularQueue(visited.length * visited[0].length);
        Stack way = new Stack(1);
        way.push(position);
        queue.enqueue(way);
        visited[position.getY()][position.getX()] = true;
        while (!queue.isEmpty()) {
            Stack currentPath = (Stack) queue.dequeue();
            Vector2D currentPosition = (Vector2D) currentPath.peek();
            if (currentPosition.equals(destination)) {
                // We have found the target
                way = currentPath;
                break;
            }
            // Pick next positions to visit
            while (true) {
                Vector2D nextPosition = pickNextPosition(visited, currentPosition);
                if (nextPosition == null) break;
                Stack temp = copyStack(currentPath, currentPath.size() + 1);
                temp.push(nextPosition);
                queue.enqueue(temp);
                visited[nextPosition.getY()][nextPosition.getX()] = true;
            }
        }

        targetPath = new Stack(way.size());
        while (!way.isEmpty()) {
            Vector2D position = (Vector2D) way.pop();
            if (!position.equals(this.position) && game.getMaze()[position.getY()][position.getX()] == ' ') {
                game.getMaze()[position.getY()][position.getX()] = '.';
            }
            targetPath.push(position);
        }
        // Remove the first node because we are already there
        targetPath.pop();
        if (((Vector2D) targetPath.peek()).equals(this.position)) {
            chooseNewTarget(game);
        }
    }

    /**
     * Copies a stack and returns it
     * @param stack The stack to copy
     * @param capacity The capacity of the new stack
     * @return The copied stack
     */
    private Stack copyStack(Stack stack, int capacity) {
        Stack temp = new Stack(stack.size());
        while (!stack.isEmpty()) {
            temp.push(stack.pop());
        }
        Stack copied = new Stack(capacity);
        while (!temp.isEmpty()) {
            Object position = temp.pop();
            copied.push(position);
            stack.push(position);
        }
        return copied;
    }

    /**
     * Picks a random unvisited position from the given position
     *
     * @implNote This method is used to pick the next position to visit in the BFS algorithm.
     * @param visited  The visited matrix
     * @param position The current position
     * @return A random unvisited position or null if there are no unvisited positions
     */
    private Vector2D pickNextPosition(boolean[][] visited, Vector2D position) {
        Stack unvisitedList = new Stack(4);
        if (position.getX() > 0 && !visited[position.getY()][position.getX() - 1]) {
            unvisitedList.push(position.add(Vector2D.LEFT));
        }
        if (position.getX() + 1 < visited[0].length && !visited[position.getY()][position.getX() + 1]) {
            unvisitedList.push(position.add(Vector2D.RIGHT));
        }
        if (position.getY() > 0 && !visited[position.getY() - 1][position.getX()]) {
            unvisitedList.push(position.add(Vector2D.UP));
        }
        if (position.getY() + 1 < visited.length && !visited[position.getY() + 1][position.getX()]) {
            unvisitedList.push(position.add(Vector2D.DOWN));
        }
        if (unvisitedList.isEmpty()) return null;
        int randomIndex = (int)(Math.random() * unvisitedList.size());
        while (randomIndex > 0) {
            unvisitedList.pop();
            randomIndex--;
        }
        return (Vector2D) unvisitedList.pop();
    }

    public Vector2D getPosition() {
        return position;
    }

    /**
     * Checks if the computer can move to the given position
     *
     * @param game     The game state
     * @param position The position to check
     * @return True if the player can move to the position, false otherwise
     */
    private boolean canMoveTo(Game game, Vector2D position) {
        char[][] maze = game.getMaze();

        // Don't collide with the computer
        if (game.getPlayer().getPosition().equals(position)) {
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

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
