package Lab09;


import java.util.ArrayList;

public class Exercise1And2 {
    public static void main(String[] args) {
        Human human = new Human("John");
        Dog dog = new Dog("Buddy");
        Alien alien = new Alien("Zorg");

        ArrayList<Creature> creatures = new ArrayList<>();

        creatures.add(human);
        creatures.add(dog);
        creatures.add(alien);

        for (Creature creature : creatures) {
            creature.bear();
        }

        dog.bark();

        System.out.println();

        for (Creature creature : creatures) {
            creature.shoutName();
        }

        System.out.println();

        for (Creature creature : creatures) {
            creature.die();
        }
    }
}

abstract class Creature {
    private String name = null;
    private boolean isAlive = false;
    private String birthName;

    public Creature(String birthName) {
        this.birthName = birthName;
    }

    protected String getBirthName() {
        return birthName;
    }

    protected void setName(String name) {
        this.name = name;
    }

    protected void setAlive(boolean isAlive) {
        this.isAlive = isAlive;
    }

    public abstract void bear();

    public abstract void die();

    public void shoutName() {
        if (name != null) {
            System.out.println(name);
        } else {
            System.out.println("Error: name is null");
        }
    }
}

abstract class Animal extends Creature {
    public Animal(String name) {
        super(name);
    }
}

final class Human extends Animal {
    public Human(String name) {
        super(name);
    }

    @Override
    public void bear() {
        setName(getBirthName());
        setAlive(true);
        System.out.println("The Human " + getBirthName() + " was born");
    }

    @Override
    public void die() {
        setAlive(false);
        System.out.println("The Human " + getBirthName() + " has died");
    }
}

final class Dog extends Animal {
    public Dog(String name) {
        super(name);
    }

    @Override
    public void bear() {
        setName(getBirthName());
        setAlive(true);
        System.out.println("The Dog " + getBirthName() + " was born");
    }

    @Override
    public void die() {
        setAlive(false);
        System.out.println("The Dog " + getBirthName() + " has died");
    }

    public void bark() {
        System.out.println("Woof! Woof!");
    }
}

class Alien extends Creature {
    public Alien(String name) {
        super(name);
    }

    @Override
    public void bear() {
        setName(getBirthName());
        setAlive(true);
        System.out.println("The Alien " + getBirthName() + " was born");
    }

    @Override
    public void die() {
        setAlive(false);
        System.out.println("The Alien " + getBirthName() + " has died");
    }
}
