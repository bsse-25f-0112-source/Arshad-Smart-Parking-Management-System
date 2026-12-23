package smartparking;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

/**
 * Data structures used:
 *  1. Array      -> slots (fixed size 5)
 *  2. HashMap    -> plate number -> slot index (fast search)
 *  3. Queue      -> waiting cars (FIFO: add at back, poll from front)
 *  4. Stack      -> history of actions for Undo (LIFO)
 */
public class ParkingLot {
    public static final int SIZE = 5;
    // one row of the car history table
    public static class Record {
        public String plate;
        public int slot;          // 0 = not parked yet
        public int hours;
        public long inAt;         // 0 = not parked yet
        public long outAt;        // 0 = still here
        public String status;     // Parked, Left or Waiting
    }
    private static class Action {
        String type;              // park, queue, exit
        int slot;
        Car car, promoted;
        Record rec, promotedRec;
    }
    private final Car[] slots = new Car[SIZE];                              // Array
    private final HashMap<String, Integer> plateToSlot = new HashMap<>();   // HashMap
    private final LinkedList<Car> waiting = new LinkedList<>();             // Queue
    private final Stack<Action> history = new Stack<>();                    // Stack
    private final ArrayList<Record> records = new ArrayList<>();            // full history
    // ---------- helpers ----------
    private int firstFree() {
        for (int i = 0; i < SIZE; i++) if (slots[i] == null) return i;
        return -1;
    }

    private Record findRecord(String plate, String status) {
        for (int i = records.size() - 1; i >= 0; i--) {
            Record r = records.get(i);
            if (r.plate.equals(plate) && r.status.equals(status)) return r;
        }
        return null;
    }

    private boolean inQueue(String plate) {
        for (Car c : waiting) if (c.getPlate().equals(plate)) return true;
        return false;
    }

    private void place(int i, Car c) {
        slots[i] = c;
        plateToSlot.put(c.getPlate(), i);
    }

    private Car remove(int i) {
        Car c = slots[i];
        slots[i] = null;
        plateToSlot.remove(c.getPlate());
        return c;
    }

    // ---------- main operations ----------
    public String carEnter(String plate, int hours) {
        if (plateToSlot.containsKey(plate) || inQueue(plate)) {
            return "This car is already in the system.";
        }
        Car car = new Car(plate, hours);
        Action a = new Action();
        Record r = new Record();
        r.plate = plate;
        r.hours = hours;
        int i = firstFree();
        a.car = car;
        a.rec = r;
        if (i >= 0) {
            place(i, car);
            r.slot = i + 1;
            r.inAt = System.currentTimeMillis();
            r.status = "Parked";
            a.type = "park";
            a.slot = i;
            records.add(r);
            history.push(a);
            return plate + " parked in slot " + (i + 1) + ". Package: " + hours + " hours, Rs " + car.getPrice() + ".";
        }
        r.status = "Waiting";
        a.type = "queue";
        waiting.add(car);
        records.add(r);
        history.push(a);
        return "Lot is full. " + plate + " is number " + waiting.size() + " in the queue.";
    }

    public String carExit(int slot) {
        if (slots[slot] == null) return "This slot is already free.";
        Car car = remove(slot);
        Record rec = findRecord(car.getPlate(), "Parked");
        rec.outAt = System.currentTimeMillis();
        rec.status = "Left";
        String msg = car.getPlate() + " left. Fee: Rs " + car.getPrice() + " (" + car.getHours() + " hour package).";
        if (car.millisLeft() < 0) {
            msg += " Overtime: " + (-car.millisLeft() / 60000 + 1) + " min.";
        }
        Action a = new Action();
        a.type = "exit";
        a.slot = slot;
        a.car = car;
        a.rec = rec;
        Car next = waiting.poll();                  // Queue: first in, first out
        if (next != null) {
            next.startNow();
            place(slot, next);
            Record nr = findRecord(next.getPlate(), "Waiting");
            nr.status = "Parked";
            nr.slot = slot + 1;
            nr.inAt = System.currentTimeMillis();
            a.promoted = next;
            a.promotedRec = nr;
            msg += " " + next.getPlate() + " moved from the queue into slot " + (slot + 1) + ".";
        }
        history.push(a);
        return msg;
    }

    public String findCar(String plate) {
        if (plateToSlot.containsKey(plate)) {
            return plate + " is in slot " + (plateToSlot.get(plate) + 1) + ".";
        }
        int n = 1;
        for (Car c : waiting) {
            if (c.getPlate().equals(plate)) return plate + " is waiting, number " + n + " in the queue.";
            n++;
        }
        return plate + " is not in the lot.";
    }

    public String undo() {
        if (history.isEmpty()) return "Nothing to undo.";
        Action a = history.pop();                   // Stack: last action first
        if (a.type.equals("park")) {
            remove(a.slot);
            records.remove(a.rec);
        } else if (a.type.equals("queue")) {
            waiting.remove(a.car);
            records.remove(a.rec);
        } else {
            if (a.promoted != null) {
                remove(a.slot);
                waiting.addFirst(a.promoted);
                a.promotedRec.status = "Waiting";
                a.promotedRec.slot = 0;
                a.promotedRec.inAt = 0;
            }
            place(a.slot, a.car);
            a.rec.status = "Parked";
            a.rec.outAt = 0;
        }
        return "Last action undone.";
    }

    // ---------- information for the screen ----------
    public Car getSlot(int i)           { return slots[i]; }
    public List<Car> getWaiting()       { return waiting; }
    public List<Record> getRecords()    { return records; }

    public int freeCount() {
        int n = 0;
        for (Car c : slots) if (c == null) n++;
        return n;
    }

    public int enteredCount() {
        int n = 0;
        for (Record r : records) if (!r.status.equals("Waiting")) n++;
        return n;
    }

    public String freeSlotsText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SIZE; i++) {
            if (slots[i] == null) sb.append(sb.length() > 0 ? ", " : "").append(i + 1);
        }
        return sb.length() == 0 ? "No free slot. New cars will wait in the queue." : "Free slots: " + sb;
    }
}