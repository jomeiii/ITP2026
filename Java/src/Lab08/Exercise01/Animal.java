package Lab08.Exercise01;

public class Animal {
    private String name;
    private int height;
    private int weight;
    private String color;

    public Animal(String name, int height, int weight, String color) {
        this.name = name;
        this.height = height;
        this.weight = weight;
        this.color = color;
    }

    public void eat() {
        System.out.println("Animal eat");
    }

    public void sleep() {
        System.out.println("Animal sleep");
    }

    public void makeSound() {
        System.out.println("Animal make sound");
    }
}
