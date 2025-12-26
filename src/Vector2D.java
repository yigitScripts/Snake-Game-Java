/**
 * Vector2D class represents a 2D vector with integer coordinates.
 * <p>
 * It provides methods for vector arithmetic, including addition, subtraction,
 * multiplication, division, and dot product. It also includes static
 * constants for common directions (UP, DOWN, LEFT, RIGHT) and unit vectors (I, J).
 * </p>
 */
public class Vector2D {
    private int x;
    private int y;

    public static final Vector2D ZERO = new Vector2D(0, 0);

    public static final Vector2D UP = new Vector2D(0, -1);
    public static final Vector2D DOWN = new Vector2D(0, 1);
    public static final Vector2D LEFT = new Vector2D(-1, 0);
    public static final Vector2D RIGHT = new Vector2D(1, 0);

    public static final Vector2D I = new Vector2D(1, 0);
    public static final Vector2D J = new Vector2D(0, 1);

    Vector2D(int x, int y) {
        this.x = x;
        this.y = y;
    }

    int getX() {
        return x;
    }

    int getY() {
        return y;
    }

    void setX(int n) {
        this.x = n;
    }

    void setY(int n) {
        this.y = n;
    }

    /**
     * Generates and returns a new Vector2D with random xy-coordinates.
     *
     * @param maxX The maximum value for the x-coordinate
     * @param maxY The maximum value for the y-coordinate
     * @return The generated vector
     */
    static Vector2D withRandomCoordinates(int maxX, int maxY) {
        int x = (int) (Math.random() * maxX);
        int y = (int) (Math.random() * maxY);

        return new Vector2D(x, y);
    }

    /**
     * Adds a scalar to the vector
     *
     * @param a The scalar to add
     * @return The vector with the scalar added
     */
    public Vector2D add(int a) {
        return new Vector2D(x + a, y + a);
    }

    /**
     * Subtracts a scalar from the vector.
     *
     * @param a The scalar to subtract.
     * @return A new Vector2D with the scalar subtracted.
     */
    public Vector2D sub(int a) {
        return new Vector2D(x - a, y - a);
    }

    /**
     * Multiplies the vector by a scalar.
     *
     * @param a The scalar to multiply by.
     * @return A new Vector2D with the scalar multiplied.
     */
    public Vector2D mul(int a) {
        return new Vector2D(x * a, y * a);
    }

    /**
     * Divides the vector by a scalar.
     *
     * @param a The scalar to divide by.
     * @return A new Vector2D with the scalar divided.
     * @throws ArithmeticException if the scalar is zero.
     */
    public Vector2D div(int a) {
        return new Vector2D(x / a, y / a);
    }

    /**
     * Adds another vector to this vector.
     *
     * @param v The vector to add.
     * @return A new Vector2D representing the sum of the two vectors.
     */
    public Vector2D add(Vector2D v) {
        return new Vector2D(x + v.x, y + v.y);
    }

    /**
     * Subtracts another vector from this vector.
     *
     * @param v The vector to subtract.
     * @return A new Vector2D representing the difference of the two vectors.
     */
    public Vector2D sub(Vector2D v) {
        return new Vector2D(x - v.x, y - v.y);
    }

    /**
     * Computes the dot product of this vector and another vector.
     *
     * @param v The vector to compute the dot product with.
     * @return The dot product of the two vectors.
     */
    public int dot(Vector2D v) {
        return x * v.x + y * v.y;
    }

    /**
     * Computes the cross product of this vector and another vector.
     *
     * @param v The vector to compute the cross product with.
     * @return A new Vector2D representing the cross product.
     */
    public Vector2D cross(Vector2D v) {
        return new Vector2D(y * v.y - x * v.x, x * v.y - y * v.x);
    }

    /**
     * Returns a vector with the absolute values of the coordinates.
     *
     * @return A new Vector2D with absolute values of the coordinates.
     */
    public Vector2D abs() {
        return new Vector2D(Math.abs(x), Math.abs(y));
    }

    /**
     * Computes the length (magnitude) of the vector.
     *
     * @return The length of the vector.
     */
    public double length() {
        return Math.sqrt(x * x + y * y);
    }

    /**
     * Creates a copy of this vector.
     *
     * @return A new Vector2D with the same coordinates as this vector.
     */
    public Vector2D copy() {
        return new Vector2D(x, y);
    }

    public Vector2D normalize() {
        int retX = x;
        int retY = y;
        if (x != 0) {
            retX /= Math.abs(x);
        }
        if (y != 0) {
            retY /= Math.abs(y);
        }
        return new Vector2D(retX, retY);
    }

    /**
     * Returns whether the vector is equal to the given vector.
     * @param other The vector to compare with.
     * @return true if the vectors are equal, false otherwise.
     */
    public boolean equals(Vector2D other) {
        if (other == null) {
            return false;
        }
        return x == other.x && y == other.y;
    }
}