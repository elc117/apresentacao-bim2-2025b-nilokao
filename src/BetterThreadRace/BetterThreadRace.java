abstract class AnimalRunner implements Runnable {
    protected String name;

    public AnimalRunner(String name) {
        this.name = name;
    }

    protected abstract void runAnimal();

    public void run() {
        System.out.println(name + " is at the start of the race!");
        for (int pos = 10; pos > 0; pos--) {
            runAnimal();
            System.out.println(name + " is at position " + pos);
        }
        System.out.println(name + " finished the race!");
    }
}

class Rabbit extends AnimalRunner {
    public Rabbit(String name) {
        super(name);
    }

    protected void runAnimal() {
        System.out.println(name + " is running fast!");
    }
}

class Turtle extends AnimalRunner {
    public Turtle(String name) {
        super(name);
    }

    protected void runAnimal() {
        System.out.println(name + " is running slow!");
    }
}

class Goat extends  AnimalRunner {
    public Goat(String name) {
        super(name);
    }

    protected void runAnimal() {
        System.out.println(name + " is running fast! BEHHHHHH");
    }
}

public class BetterThreadRace {
    public static void main(String[] args) {
        Thread r = new Thread(new Rabbit("Snowball"));
        Thread t = new Thread(new Turtle("Donatello"));
        Thread g = new Thread(new Goat("Bodão"));

        r.start();
        t.start();
        g.start();
    }
}
