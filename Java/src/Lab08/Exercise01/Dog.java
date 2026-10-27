package Lab08.Exercise01;

public class Dog extends Animal {
    public Dog(String name, int height, int weight, String color) {
        super(name, height, weight, color);
    }

    @Override
    public void eat() {
        System.out.println("Dog eat");
    }

    @Override
    public void sleep() {
        System.out.println("Dog sleep");
    }

    @Override
    public void makeSound() {
        System.out.println("Woof");
    }
}
