//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import java.io.*;
import java.util.*;

class InventoryService implements Serializable {

    private static final long serialVersionUID = 1L;
    private HashMap<String, Integer> inventory;

    InventoryService() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 2);
    }

    HashMap<String, Integer> getInventory() {
        return inventory;
    }

    void setInventory(HashMap<String, Integer> inventory) {
        this.inventory = inventory;
    }

    void displayInventory() {
        System.out.println("\nInventory:");
        for (String type : inventory.keySet()) {
            System.out.println(type + " : " + inventory.get(type));
        }
    }
}

class BookingService implements Serializable {

    private static final long serialVersionUID = 1L;
    private Map<String, String> reservations;

    BookingService() {
        reservations = new HashMap<>();
    }

    void addBooking(String id, String roomType) {
        reservations.put(id, roomType);
    }

    Map<String, String> getReservations() {
        return reservations;
    }

    void setReservations(Map<String, String> reservations) {
        this.reservations = reservations;
    }

    void displayBookings() {
        System.out.println("\nBookings:");
        for (String id : reservations.keySet()) {
            System.out.println(id + " -> " + reservations.get(id));
        }
    }
}

class PersistenceService {

    private static final String FILE_NAME = "system_state.ser";

    static void save(InventoryService inventory, BookingService booking) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(inventory);
            oos.writeObject(booking);
            System.out.println("\nState saved successfully");
        } catch (Exception e) {
            System.out.println("\nError saving state");
        }
    }

    static Object[] load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            InventoryService inventory = (InventoryService) ois.readObject();
            BookingService booking = (BookingService) ois.readObject();
            System.out.println("\nState loaded successfully");
            return new Object[]{inventory, booking};
        } catch (Exception e) {
            System.out.println("\nNo previous state found, starting fresh");
            return null;
        }
    }
}

public class Main {

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App v12.0 =====");

        InventoryService inventory;
        BookingService booking;

        Object[] data = PersistenceService.load();

        if (data != null) {
            inventory = (InventoryService) data[0];
            booking = (BookingService) data[1];
        } else {
            inventory = new InventoryService();
            booking = new BookingService();
        }

        inventory.displayInventory();
        booking.displayBookings();

        booking.addBooking("RES101", "Single Room");
        booking.addBooking("RES102", "Double Room");

        inventory.getInventory().put("Single Room", 1);
        inventory.getInventory().put("Double Room", 1);

        System.out.println("\nAfter Updates:");
        inventory.displayInventory();
        booking.displayBookings();

        PersistenceService.save(inventory, booking);
    }
}