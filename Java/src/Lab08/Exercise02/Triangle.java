package Lab08.Exercise02;

public class Triangle extends Shape {
    private float a;
    private float b;
    private float c;

    public Triangle(float a, float b, float c) {
        if (a <= 0 || b <= 0 || c <= 0 || a + b <= c || a + c <= b || b + c <= a) {
            throw new IllegalArgumentException("Invalid triangle sides");
        }

        this.a = a;
        this.b = b;
        this.c = c;
    }

    @Override
    public float getArea() {
        float p = (a + b + c) / 2f;
        return (float) Math.sqrt((p * (p - a) * (p - b) * (p - c)));
    }
}
