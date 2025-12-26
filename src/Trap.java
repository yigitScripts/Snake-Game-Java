public class Trap {
    Vector2D position;
    byte trapTicks = 0;

    Trap(Vector2D pos) {
        position = pos;
    }

    public void incrementTick() {
        trapTicks++;
    }

    public byte getTrapTicks() {
        return trapTicks;
    }

    public void setTrapTicks(byte trapTicks) {
        this.trapTicks = trapTicks;
    }

    public Vector2D getPosition() {
        return position;
    }

    public void setPosition(Vector2D position) {
        this.position = position;
    }
}
