package smartparking;
public class Car {
    private final String plate;
    private final int hours;      // package: 2, 4 or 12
    private long since;           // time the car started parking
    public Car(String plate, int hours) {
        this.plate = plate;
        this.hours = hours;
        this.since = System.currentTimeMillis();
    }
    public static int priceFor(int hours) {
        switch (hours) {
            case 2:  return 100;
            case 4:  return 200;
            case 12: return 1000;
            default: return 0;
        }
    }
    public String getPlate() { return plate; }
    public int getHours()    { return hours; }
    public int getPrice()    { return priceFor(hours); }
    public long getSince()   { return since; }
    public void startNow()   { since = System.currentTimeMillis(); }
    public long millisLeft() {
        return since + hours * 3600000L - System.currentTimeMillis();
    }
    public String timeLeftText() {
        long left = millisLeft();
        long m = Math.abs(left) / 60000;
        String t = (m / 60) + "h " + (m % 60) + "m";
        return left >= 0 ? t + " left" : "Overtime " + t;
    }
}