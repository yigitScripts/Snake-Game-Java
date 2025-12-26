public class SnakeCollision {
    private Snake snake;
    private Snake.SnakePart part;

    public SnakeCollision(Snake snake, Snake.SnakePart part) {
        this.snake = snake;
        this.part = part;
    }

    public Snake getSnake() {
        return snake;
    }

    public void setSnake(Snake snake) {
        this.snake = snake;
    }

    public Snake.SnakePart getPart() {
        return part;
    }

    public void setPart(Snake.SnakePart part) {
        this.part = part;
    }
}
