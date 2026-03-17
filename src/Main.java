//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import java.util.*;
class InvalidBookingException extends Exception {
    InvalidBookingException(String message) {
        super(message);
    }
}
class InventoryService {
    private HashMap<String, Integer> inventory;
    InventoryService() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 1);
        inventory.put("Suite Room", 0);
    }
    boolean isValidRoomType(String roomType) {
        return inventory.containsKey(roomType);
    }
    int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }
    void decrementRoom(String roomType) throws InvalidBookingException {
        int available = getAvailability(roomType);
        if (available <= 0) {
            throw new InvalidBookingException("No rooms available for " + roomType);
        }
        inventory.put(roomType, available - 1);
    }
}
class BookingValidator {
    static void validate(String guestName, String roomType, InventoryService inventory)
            throws InvalidBookingException {
        if (guestName == null || guestName.trim().isEmpty()) {
            throw new InvalidBookingException("Guest name cannot be empty");
        }
        if (!inventory.isValidRoomType(roomType)) {
            throw new InvalidBookingException("Invalid room type: " + roomType);
        }
        if (inventory.getAvailability(roomType) <= 0) {
            throw new InvalidBookingException("Room not available: " + roomType);
        }
    }
}
class BookingService {
    private InventoryService inventory;
    BookingService(InventoryService inventory) {
        this.inventory = inventory;
    }
    void bookRoom(String guestName, String roomType) {
        try {
            BookingValidator.validate(guestName, roomType, inventory);
            inventory.decrementRoom(roomType);
            String reservationId = "RES-" + (int)(Math.random() * 1000);
            System.out.println("Booking successful!");
            System.out.println("Reservation ID: " + reservationId +
                    " | Guest: " + guestName +
                    " | Room: " + roomType);

        } catch (InvalidBookingException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }
}
public class Main{
    public static void main(String[] args) {
        System.out.println("Book My Stay App  ");
        InventoryService inventory = new InventoryService();
        BookingService bookingService = new BookingService(inventory);
        bookingService.bookRoom("disha", "Single Room");     // valid
        bookingService.bookRoom("", "Double Room");          // invalid name
        bookingService.bookRoom("bavya", "Luxury Room");       // invalid type
        bookingService.bookRoom("kundana", "Suite Room");    // no availability
    }
}