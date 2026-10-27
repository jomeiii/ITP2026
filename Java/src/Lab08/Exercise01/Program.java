package Lab08.Exercise01;

public class Program {
    public static void main(String[] args){
        Animal[] animals = new Animal[3];
        animals[0] = new Cow("COW", 100, 70, "White&Black");
        animals[1] = new Cat("Muska", 30, 20, "Gray");
        animals[2] = new Dog("Yasha",25, 15, "Black");

        for (Animal animal: animals){
            animal.makeSound();
        }
    }
}
