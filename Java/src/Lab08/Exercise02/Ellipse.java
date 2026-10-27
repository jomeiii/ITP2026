package Lab08.Exercise02;

public class Ellipse extends Shape{
    private float a;
    private float b;

    public Ellipse(float a, float b) {
        this.a = a;
        this.b = b;
    }

    @Override
    public float getArea() {
        return (float)Math.PI * a * b;
    }
}
