import java.time.LocalDateTime;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        // Setup hourly rates
        Map<SlotType, Double> rates = new HashMap<>();
        rates.put(SlotType.SMALL, 10.0);
        rates.put(SlotType.MEDIUM, 20.0);
        rates.put(SlotType.LARGE, 30.0);

        // Floor 1: 2 small, 2 medium slots
        List<ParkingSlot> floor1Slots = Arrays.asList(
            new ParkingSlot(1, SlotType.SMALL, 1, 1),
            new ParkingSlot(2, SlotType.SMALL, 2, 1),
            new ParkingSlot(3, SlotType.MEDIUM, 3, 1),
            new ParkingSlot(4, SlotType.MEDIUM, 4, 1)
        );

        // Floor 2: 2 medium, 2 large slots
        List<ParkingSlot> floor2Slots = Arrays.asList(
            new ParkingSlot(5, SlotType.MEDIUM, 1, 2),
            new ParkingSlot(6, SlotType.MEDIUM, 2, 2),
            new ParkingSlot(7, SlotType.LARGE, 3, 2),
            new ParkingSlot(8, SlotType.LARGE, 4, 2)
        );

        // Floor 3: 2 large slots
        List<ParkingSlot> floor3Slots = Arrays.asList(
            new ParkingSlot(9, SlotType.LARGE, 1, 3),
            new ParkingSlot(10, SlotType.LARGE, 2, 3)
        );

        List<Floor> floors = Arrays.asList(
            new Floor(1, floor1Slots),
            new Floor(2, floor2Slots),
            new Floor(3, floor3Slots)
        );

        // Entry gates on floor 1
        List<EntryGate> gates = Arrays.asList(
            new EntryGate(1, 0, 1),  // gate 1 at floor 1, position 0
            new EntryGate(2, 5, 1)   // gate 2 at floor 1, position 5
        );

        ParkingLot lot = new ParkingLot(floors, gates, rates);

        // --- Demo ---
        System.out.println("=== Initial Status ===");
        lot.status();

        LocalDateTime now = LocalDateTime.of(2026, 3, 30, 10, 0);

        // Park a bike from gate 1 -> nearest small slot on floor 1 (slot 1)
        Vehicle bike = new Vehicle("KA-01-1234", VehicleType.TWO_WHEELER);
        ParkingTicket ticket1 = lot.park(bike, now, SlotType.SMALL, 1);

        // Park a car from gate 2 -> nearest medium slot on floor 1 (slot 4, closer to gate 2)
        Vehicle car = new Vehicle("KA-02-5678", VehicleType.CAR);
        ParkingTicket ticket2 = lot.park(car, now, SlotType.MEDIUM, 2);

        // Park a bus from gate 1 -> nearest large slot on floor 2 (slot 7)
        Vehicle bus = new Vehicle("KA-03-9999", VehicleType.BUS);
        ParkingTicket ticket3 = lot.park(bus, now, SlotType.LARGE, 1);

        // Bike parking in medium slot (allowed) -> floor 1 slot 3
        Vehicle bike2 = new Vehicle("KA-04-0000", VehicleType.TWO_WHEELER);
        ParkingTicket ticket4 = lot.park(bike2, now, SlotType.MEDIUM, 1);

        System.out.println("\n=== Status After Parking ===");
        lot.status();

        // Exit bike after 3 hours -> billed at SMALL rate
        System.out.println("\n=== Exits ===");
        LocalDateTime exitTime = now.plusHours(3);
        lot.exit(ticket1, exitTime);

        // Exit car after 1.5 hours -> billed at MEDIUM rate (ceiling = 2 hrs)
        lot.exit(ticket2, now.plusMinutes(90));

        // Exit bike2 after 2 hours -> billed at MEDIUM rate (parked in medium slot)
        lot.exit(ticket4, now.plusHours(2));

        System.out.println("\n=== Final Status ===");
        lot.status();
    }
}
