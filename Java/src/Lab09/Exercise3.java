package Lab09;

public class Exercise3 {
    public static void main(String[] args) {
        Living[] creatures = {
                new Duck(),
                new Penguin()
        };

        for (Living creature : creatures) {
            creature.live();
        }

        System.out.println();

        Duck duck = new Duck();
        Penguin penguin = new Penguin();
        Submarine submarine = new Submarine();

        duck.swim();
        duck.stopSwimming();
        duck.fly();
        duck.stopFlying();

        penguin.swim();
        penguin.stopSwimming();

        submarine.swim();
        submarine.stopSwimming();

        System.out.println();

        // Submarine cannot be added to Living[]
        // because it does not implement Living.
    }
}

interface Living {
    default void live() {
        System.out.println(getClass().getSimpleName() + " lives");
    }
}

interface Flyable {
    void fly();
    void stopFlying();
}

interface Swimmable {
    void swim();
    void stopSwimming();
}

class Duck implements Living, Flyable, Swimmable {
    private boolean flying = false;
    private boolean swimming = false;

    @Override
    public void fly() {
        flying = true;
        System.out.println("Duck is flying");
    }

    @Override
    public void stopFlying() {
        if (flying) {
            flying = false;
            System.out.println("Duck stopped flying");
        }
    }

    @Override
    public void swim() {
        swimming = true;
        System.out.println("Duck is swimming");
    }

    @Override
    public void stopSwimming() {
        if (swimming) {
            swimming = false;
            System.out.println("Duck stopped swimming");
        }
    }
}

class Penguin implements Living, Swimmable {
    private boolean swimming = false;

    @Override
    public void swim() {
        swimming = true;
        System.out.println("Penguin is swimming");
    }

    @Override
    public void stopSwimming() {
        if (swimming) {
            swimming = false;
            System.out.println("Penguin stopped swimming");
        }
    }
}

class Submarine implements Swimmable {
    private boolean swimming = false;

    @Override
    public void swim() {
        swimming = true;
        System.out.println("Submarine is swimming");
    }

    @Override
    public void stopSwimming() {
        if (swimming) {
            swimming = false;
            System.out.println("Submarine stopped swimming");
        }
    }
}
