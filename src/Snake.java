import enigma.console.Console;
import enigma.console.TextAttributes;

import java.awt.*;

public class Snake {
    private static long snakeTicks = 4;

    public static void setSnakeTicks(long snakeTicks) {
        Snake.snakeTicks = snakeTicks;
    }

    public static long getSnakeTicks() {
        return snakeTicks;
    }

    public static class SnakePart {
        private Snake snake;
        private char treasureKind;
        private Vector2D position;

        public SnakePart(char treasureKind, Vector2D position, Snake snake) {
            this.treasureKind = treasureKind;
            this.position = position;
            this.snake = snake;
        }

        public Vector2D getPosition() {
            return position;
        }

        public void setPosition(Vector2D position) {
            this.position = position;
        }

        public char getTreasureKind() {
            return treasureKind;
        }

        public void setTreasureKind(char treasureKind) {
            this.treasureKind = treasureKind;
        }

        public Snake getSnake() {
            return snake;
        }

        public void setSnake(Snake snake) {
            this.snake = snake;
        }

        public SingleLinkedListNode getContainingNode() {
            SingleLinkedListNode node = snake.getParts().getHead();
            while (node != null) {
                SnakePart part = (SnakePart) node.getData();
                if (part == this) {
                    return node;
                }
                node = node.getLink();
            }
            return null;
        }
    }

    private Vector2D head;
    private SingleLinkedList parts = new SingleLinkedList();
    private Vector2D target;
    private int randomTries;
    private Vector2D direction;
    private final int uniqueId;

    public Snake(Game game, Vector2D initialPosition) {
        head = initialPosition;
        uniqueId = game.nextId();
        target = game.pickTargetTreasure();
        direction = Vector2D.UP.copy();
    }

    public boolean hasNeighboringTrap(char[][] maze, Vector2D position) {
        for (int i = -1; i <= 1; i++) {
            if (position.getY() + i < 0 || position.getY() + i >= maze.length) continue;
            for (int j = -1; j <= 1; j++) {
                if (position.getX() + j < 0 || position.getX() + j >= maze[0].length) continue;
                if (maze[position.getY() + i][position.getX() + j] == '=') {
                    maze[position.getY() + i][position.getX() + j] = ' ';
                    return true;
                }
            }
        }
        return false;
    }

    public void gameUpdate(Game game, long ticks) {
        if (hasNeighboringTrap(game.getMaze(), head)) {
            game.getPlayer().setScore(game.getPlayer().getScore() + 200);
            game.getPlayer().setEnergy(game.getPlayer().getEnergy() + 500);
            game.removeSnake(this);
            return;
        }
        SingleLinkedListNode temp = parts.getHead();
        while (temp != null) {
            SnakePart part = (SnakePart) temp.getData();
            if (hasNeighboringTrap(game.getMaze(), part.getPosition())) {
                game.getPlayer().setScore(game.getPlayer().getScore() + 200);
                game.getPlayer().setEnergy(game.getPlayer().getEnergy() + 500);
                game.removeSnake(this);
                return;
            }
            temp = temp.getLink();
        }

        if (ticks % Snake.snakeTicks != 0) {
            return;
        }

        Stack possibleMoves = new Stack(4);

        if (randomTries > 0) {
            randomTries--;
            // If we can still move, and we did not hit the 20% chance
            if (canMoveTo(game, head.add(direction)) && Math.random() >= 0.2) {
                makeMove(game, head.add(direction));
                return;
            }

            // Check if any moves are possible
            if (canMoveTo(game, head.add(Vector2D.LEFT))) {
                possibleMoves.push(Vector2D.LEFT);
            }
            if (canMoveTo(game, head.add(Vector2D.RIGHT))) {
                possibleMoves.push(Vector2D.RIGHT);
            }
            if (canMoveTo(game, head.add(Vector2D.UP))) {
                possibleMoves.push(Vector2D.UP);
            }
            if (canMoveTo(game, head.add(Vector2D.DOWN))) {
                possibleMoves.push(Vector2D.DOWN);
            }

            // If there aren't any possible moves
            if (possibleMoves.isEmpty()) {
                // Reverse the snake
                reverseSnake();
                return;
            }

            int randomIndex = (int) (Math.random() * possibleMoves.size());
            // Skip over randomIndex moves
            for (int i = 0; i < randomIndex; i++) {
                possibleMoves.pop();
            }
            direction = (Vector2D) possibleMoves.pop();
            makeMove(game, head.add(direction));
        } else {
            // Take the difference of the target from the head
            Vector2D difference = target.sub(head).normalize();
            // Set short term targets
            Vector2D xDiff = new Vector2D(difference.getX(), 0);
            Vector2D yDiff = new Vector2D(0, difference.getY());
            if (!xDiff.equals(Vector2D.ZERO) && canMoveTo(game, head.add(xDiff))) {
                possibleMoves.push(head.add(xDiff));
            }
            if (!yDiff.equals(Vector2D.ZERO) && canMoveTo(game, head.add(yDiff))) {
                possibleMoves.push(head.add(yDiff));
            }
            // No possible moves, move randomly
            if (possibleMoves.isEmpty()) {
                // Do a random move immediately
                randomTries = 25;
                gameUpdate(game, ticks);
                return;
            }
            int randomIndex = (int) (Math.random() * possibleMoves.size());
            // Skip randomIndex elements
            for (int i = 0; i < randomIndex; i++) {
                possibleMoves.pop();
            }
            // Make move
            makeMove(game, (Vector2D) possibleMoves.pop());
        }
    }

    private void makeMove(Game game, Vector2D move) {
        SnakeCollision other = game.snakeAt(move);
        if (other != null) {
            // Head-to-head collision, (if we didn't collide with a part, we collided with the head)
            if (other.getPart() == null) {
                game.removeSnake(other.getSnake());
                game.removeSnake(this);
                return;
            }
            // Collision with a 1, 2, or 3
            SnakePart part = other.getPart();
            SingleLinkedListNode otherCollidedNode = part.getContainingNode();
            if (part.getTreasureKind() == '1') {
                // Collided with a 1
                while (!parts.isEmpty() && other.getSnake() != null) {
                    //if there is trap ahead
                    if (hasNeighboringTrap(game.getMaze(), other.getSnake().getHead().add(other.getSnake().getDirection()))) {
                        game.removeSnake(other.getSnake());
                        game.getPlayer().setScore(game.getPlayer().getScore() + 200);
                        continue;
                    }
                    //moving parts that in front of collision and the part that collided
                    if (canMoveTo(game, other.getSnake().getHead().add(other.getSnake().getDirection()))) {
                        //there is two makeMoves because after making a move we cannot check he got a treasure or not
                        if (isTreasure(game.getMaze()
                                [other.getSnake().getHead().add(other.getSnake().getDirection()).getY()]
                                [other.getSnake().getHead().add(other.getSnake().getDirection()).getX()])) {
                            //first the movement of head
                            makeMove(game, other.getSnake().getHead().add(other.getSnake().getDirection()));
                            // there is no insertion in this cycle collision one would have 1 more step
                        } else {
                            //first the movement of the head
                            makeMove(game, other.getSnake().getHead().add(other.getSnake().getDirection()));
                            //then adding the new part CARE FOR OTHER SNAKE!!
                            SingleLinkedListNode temp = other.getSnake().getParts().getHead();
                            //temp == part
                            while (temp.getData() != part) {
                                temp = temp.getLink();
                            }
                            SnakePart temppart = (SnakePart) temp.getLink().getData();
                            //adding new part
                            temp.insertList(parts.removeFirst());
                            //setting position of new part
                            SnakePart insertedpart = (SnakePart) temp.getLink().getData();
                            insertedpart.setPosition(temppart.getPosition());
                            //indexing nodes next to them
                            temp = temp.getLink();
                            //loop for putting the next nodes to their old places
                            while (temp != null) {
                                temp = temp.getLink();
                                if (temp != null) {
                                    SnakePart parttocarry = (SnakePart) temp.getData();
                                    parttocarry.setPosition(parttocarry.getPosition().add
                                            (other.getSnake().getDirection().mul(-1)));
                                }
                            }
                        }
                    } else {
                        //reverse and set direction to other side
                        other.getSnake().reverseSnake();
                        other.getSnake().setDirection(other.getSnake().getDirection().mul(-1));
                        // after that the process is same

                        //first the movement of the head
                        makeMove(game, other.getSnake().getHead().add(other.getSnake().getDirection()));
                        //then adding the new part CARE FOR OTHER SNAKE!!
                        SingleLinkedListNode temp = other.getSnake().getParts().getHead();
                        //temp == part
                        while (temp.getData() != part) {
                            temp = temp.getLink();
                        }
                        if (temp.getLink() != null) {
                            SnakePart temppart = (SnakePart) temp.getLink().getData();
                            //adding new part
                            temp.insertList(parts.removeFirst());
                            //setting position of new part
                            SnakePart insertedpart = (SnakePart) temp.getLink().getData();
                            insertedpart.setPosition(temppart.getPosition());
                            //indexing nodes next to them
                            temp = temp.getLink();
                            //loop for putting the next nodes to their old places
                            while (temp != null) {
                                temp = temp.getLink();
                                if (temp != null) {
                                    SnakePart parttocarry = (SnakePart) temp.getData();
                                    parttocarry.setPosition(parttocarry.getPosition().add
                                            (other.getSnake().getDirection().mul(-1)));
                                }
                            }

                        }
                    }
                }
                //didn't delete cuz it can be still need polishing a bit
                // TODO: Unclear behaviour other than us getting removed

                game.removeSnake(this);
            } else {
                // Collided with a 2 or 3
                Snake newSnake = new Snake(game, ((SnakePart) other.getSnake().getParts().getLast()).getPosition());
                SingleLinkedList otherParts = other.getSnake().getParts();
                while (!otherParts.isEmpty()) {
                    SnakePart otherPartTemp = (SnakePart) otherParts.removeLast();
                    if (otherPartTemp == part) {
                        otherParts.addLast(otherPartTemp);
                        break;
                    }
                    otherPartTemp.setSnake(newSnake);
                    newSnake.getParts().addLast(otherPartTemp);
                }
                reverseSnake();
                game.getSnakes().addLast(newSnake);
            }
            return;
        }
        if (isTreasure(game.getMaze()[move.getY()][move.getX()])) {
            parts.addFirst(new SnakePart(game.getMaze()[move.getY()][move.getX()], head, this));
            game.getMaze()[move.getY()][move.getX()] = ' ';
            target = game.pickTargetTreasure();
            head = move;
        } else {
            // Move every part
            movePartsTowardsHead();
            head = move;
        }
    }

    private void reverseSnake() {
        Vector2D expectedHeadPosition = ((SnakePart) parts.getLast()).getPosition().copy();
        // Move every part
        movePartsTowardsHead();
        head = expectedHeadPosition;
        SingleLinkedList newParts = new SingleLinkedList();
        while (!parts.isEmpty()) {
            newParts.addFirst(parts.removeFirst());
        }
        parts = newParts;
    }

    private boolean isTreasure(char c) {
        return '1' <= c && c <= '3';
    }

    private void movePartsTowardsHead() {
        SingleLinkedListNode temp = parts.getHead();
        Vector2D tempPosition = head;
        while (temp != null) {
            Vector2D temporierPosition = ((SnakePart) temp.getData()).getPosition();
            ((SnakePart) temp.getData()).setPosition(tempPosition);
            tempPosition = temporierPosition;
            temp = temp.getLink();
        }
    }

    /**
     * Checks if the snake can move to the given position
     *
     * @param game     The game state
     * @param position The position to check
     * @return True if the snake can move to the position, false otherwise
     */
    private boolean canMoveTo(Game game, Vector2D position) {
        char[][] maze = game.getMaze();
        if (position.equals(this.head)) {
            return false; // Can't move to the same position
        }
        if (game.getPlayer().getPosition().equals(position)) {
            return false;
        }
        if (game.getComputer().getPosition().equals(position)) {
            return false;
        }
//        SingleLinkedList snakes = game.getSnakes();
//        SingleLinkedListNode temp = snakes.getHead();
//        while (temp != null) {
//            Snake snake = (Snake) temp.getData();
//            if (snake.getHead().equals(position)) {
//                return false;
//            }
//            SingleLinkedList parts = snake.getParts();
//            SingleLinkedListNode tempPart = parts.getHead();
//            while (tempPart != null) {
//                SnakePart part = (SnakePart) tempPart.getData();
//                if (part.getPosition().equals(position)) {
//                    return false;
//                }
//                tempPart = tempPart.getLink();
//            }
//            temp = temp.getLink();
//        }
        // Check if it collides with itself
        SingleLinkedListNode tempPart = parts.getHead();
        while (tempPart != null) {
            SnakePart part = (SnakePart) tempPart.getData();
            if (part.getPosition().equals(position)) {
                return false;
            }
            tempPart = tempPart.getLink();
        }
        // Can't move to places out of the maze
        if (0 > position.getY() || maze.length <= position.getY() || 0 > position.getX() || maze[0].length <= position.getX()) {
            return false;
        }
        char cell = maze[position.getY()][position.getX()];
        return (cell == ' ') || (('1' <= cell) && (cell <= '3')) || (cell == '.');
    }

    public void display(Console console) {
        console.getTextWindow().output(head.getX(), head.getY() + 1, 'S', new TextAttributes(Color.WHITE, Color.RED));
        SingleLinkedListNode temp = parts.getHead();
        while (temp != null) {
            SnakePart part = (SnakePart) temp.getData();
            console.getTextWindow().output(
                    part.getPosition().getX(),
                    part.getPosition().getY() + 1,
                    part.getTreasureKind(),
                    new TextAttributes(Color.RED)
            );
            temp = temp.getLink();
        }
    }

    public Vector2D getHead() {
        return head;
    }

    public void setHead(Vector2D head) {
        this.head = head;
    }

    public SingleLinkedList getParts() {
        return parts;
    }

    public void setParts(SingleLinkedList parts) {
        this.parts = parts;
    }

    public int getUniqueId() {
        return uniqueId;
    }

    public Vector2D getDirection() {
        return direction;
    }

    public void setDirection(Vector2D direction) {
        this.direction = direction;
    }
}
