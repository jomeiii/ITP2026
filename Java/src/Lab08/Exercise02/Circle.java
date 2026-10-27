package Lab08.Exercise02;

public class Circle extends Shape {
    private float radius;

    public Circle(float radius) {
        this.radius = radius;
    }

    @Override
    public float getArea(){
        return (float)Math.PI* radius * radius;
    }
}
