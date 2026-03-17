//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import java.util.*;

class InventoryService {

    private HashMap<String, Integer> inventory;

    InventoryService() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 2);
    }

    public synchronized boolean bookRoom(String roomType) {
        int available = inventory.getOrDefault(roomType, 0);
        if (available > 0) {
            inventory.put(roomType, available - 1);
            return true;
        }
        return false;
    }

    public synchronized void displayInventory() {
        System.out.println("\nFinal Inventory:");
        for (String type : inventory.keySet()) {
            System.out.println(type + " : " + inventory.get(type));
        }
    }
}

class Reservation {
    String guestName;
    String roomType;

    Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }
}

class BookingQueue {

    private Queue<Reservation> queue = new LinkedList<>();

    public synchronized void addRequest(Reservation r) {
        queue.add(r);
        System.out.println(r.guestName + " requested " + r.roomType);
    }

    public synchronized Reservation getRequest() {
        return queue.poll();
    }
}

class BookingProcessor extends Thread {

    private BookingQueue queue;
    private InventoryService inventory;

    BookingProcessor(BookingQueue queue, InventoryService inventory) {
        this.queue = queue;
        this.inventory = inventory;
    }

    public void run() {
        while (true) {
            Reservation r;
            synchronized (queue) {
                r = queue.getRequest();
            }

            if (r == null) break;

            boolean success = inventory.bookRoom(r.roomType);

            if (success) {
                System.out.println(Thread.currentThread().getName() +
                        " SUCCESS → " + r.guestName +
                        " booked " + r.roomType);
            } else {
                System.out.println(Thread.currentThread().getName() +
                        " FAILED → No rooms for " + r.guestName);
            }
        }
    }
}

public class Main{

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App v11.0 =====");

        InventoryService inventory = new InventoryService();
        BookingQueue queue = new BookingQueue();

        queue.addRequest(new Reservation("disha", "Single Room"));
        queue.addRequest(new Reservation("bavya", "Single Room"));
        queue.addRequest(new Reservation("thanya", "Single Room"));
        queue.addRequest(new Reservation("kundana", "Double Room"));
        queue.addRequest(new Reservation("diya", "Double Room"));

        BookingProcessor t1 = new BookingProcessor(queue, inventory);
        BookingProcessor t2 = new BookingProcessor(queue, inventory);

        t1.setName("Thread-1");
        t2.setName("Thread-2");

        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        inventory.displayInventory();
    }
}