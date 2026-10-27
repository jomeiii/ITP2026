package Lab08.Exercise01;

public class Cat extends Animal {
    public Cat(String name, int height, int weight, String color) {
        super(name, height, weight, color);
    }

    @Override
    public void eat() {
        System.out.println("Cat eat");
    }

    @Override
    public void sleep() {
        System.out.println("Cat sleep");
    }

    @Override
    public void makeSound() {
        System.out.println("Meow");
    }
}
