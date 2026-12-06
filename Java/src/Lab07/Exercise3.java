package Lab07;


public class Exercise3 {
    public static void main(String[] args) {

        TimeCreator creator = new TimeCreator();

        Time t1 = creator.createTime(10);
        Time t2 = creator.createTime(12, 30);
        Time t3 = creator.createTime(14, 25, 45);

        System.out.println("Time 1: " + t1);
        System.out.println("Time 2: " + t2);
        System.out.println("Time 3: " + t3);

        Time first = creator.createTime(10, 30, 20);
        Time second = creator.createTime(12, 15, 40);

        System.out.println("Difference: " + first.difference(second) + " seconds");
        Time t = creator.createTime(23, 59, 58);
        t.inc().inc().inc();
        System.out.println("After increment: " + t);
    }
}

class Time {
    private int hours;
    private int minutes;
    private int seconds;

    public Time(int hours) {
        this(hours, 0, 0);
    }

    public Time(int hours, int minutes) {
        this(hours, minutes, 0);
    }

    public Time(int hours, int minutes, int seconds) {
        if (hours < 0 || hours > 23
                || minutes < 0 || minutes > 59
                || seconds < 0 || seconds > 59) {
            throw new IllegalArgumentException("Invalid time");
        }

        this.hours = hours;
        this.minutes = minutes;
        this.seconds = seconds;
    }

    public Time inc() {
        seconds++;

        if (seconds == 60) {
            seconds = 0;
            minutes++;
        }

        if (minutes == 60) {
            minutes = 0;
            hours++;
        }

        if (hours == 24) {
            hours = 0;
        }

        return this;
    }

    public int difference(Time other) {
        int firstTime = hours * 3600
                + minutes * 60 + seconds;

        int secondTime = other.hours * 3600
                + other.minutes * 60 + other.seconds;

        return Math.abs(firstTime - secondTime);
    }

    @Override
    public String toString() {
        return String.format("%02d:%02d:%02d",
                hours, minutes, seconds);
    }
}

class TimeCreator {
    public Time createTime(int hours) {
        return new Time(hours);
    }

    public Time createTime(int hours, int minutes) {
        return new Time(hours, minutes);
    }

    public Time createTime(int hours, int minutes, int seconds) {
        return new Time(hours, minutes, seconds);
    }
}
