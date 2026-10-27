package Lab08.Exercise02;

public class Rectangle extends Shape{
    private float width;
    private float height;

    public Rectangle(float width, float height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public float getArea() {
        return width * height;
    }
}
