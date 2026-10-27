package Lab08.Exercise01;

public class Cow extends Animal {
    public Cow(String name, int height, int weight, String color) {
        super(name, height, weight, color);
    }

    @Override
    public void eat() {
        System.out.println("Cow eat");
    }

    @Override
    public void sleep() {
        System.out.println("Cow sleep");
    }

    @Override
    public void makeSound() {
        System.out.println("Moo");
    }
}
