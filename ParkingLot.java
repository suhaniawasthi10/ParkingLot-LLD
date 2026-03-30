import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class ParkingLot {
    private List<Floor> floors;
    private Map<Integer, EntryGate> entryGates;       // gateId -> EntryGate
    private Map<SlotType, Double> hourlyRates;         // slot type -> rate per hour
    private int ticketCounter;

    public ParkingLot(List<Floor> floors, List<EntryGate> entryGates, Map<SlotType, Double> hourlyRates) {
        this.floors = floors;
        this.entryGates = new HashMap<>();
        for (EntryGate gate : entryGates) {
            this.entryGates.put(gate.getGateId(), gate);
        }
        this.hourlyRates = hourlyRates;
        this.ticketCounter = 0;
    }

    private List<SlotType> getCompatibleSlotTypes(VehicleType vehicleType) {
        switch (vehicleType) {
            case TWO_WHEELER: return Arrays.asList(SlotType.SMALL, SlotType.MEDIUM, SlotType.LARGE);
            case CAR:         return Arrays.asList(SlotType.MEDIUM, SlotType.LARGE);
            case BUS:         return Arrays.asList(SlotType.LARGE);
            default:          return Collections.emptyList();
        }
    }

    public ParkingTicket park(Vehicle vehicle, LocalDateTime entryTime, SlotType requestedSlotType, int entryGateId) {
        EntryGate gate = entryGates.get(entryGateId);
        if (gate == null) {
            System.out.println("Invalid entry gate: " + entryGateId);
            return null;
        }

        List<SlotType> compatibleTypes = getCompatibleSlotTypes(vehicle.getVehicleType());
        if (!compatibleTypes.contains(requestedSlotType)) {
            System.out.println("Vehicle type " + vehicle.getVehicleType() + " cannot park in " + requestedSlotType + " slot.");
            return null;
        }

        // Find nearest available slot: prefer lower floor first, then nearest position to gate
        ParkingSlot nearestSlot = null;
        int minFloor = Integer.MAX_VALUE;
        int minDistance = Integer.MAX_VALUE;

        for (Floor floor : floors) {
            for (ParkingSlot slot : floor.getSlots()) {
                if (!slot.isOccupied() && slot.getSlotType() == requestedSlotType) {
                    int floorDist = Math.abs(slot.getFloorNumber() - gate.getFloorNumber());
                    int posDist = Math.abs(slot.getPosition() - gate.getPosition());
                    // Primary sort: floor distance, secondary sort: position distance
                    if (floorDist < minFloor || (floorDist == minFloor && posDist < minDistance)) {
                        minFloor = floorDist;
                        minDistance = posDist;
                        nearestSlot = slot;
                    }
                }
            }
        }

        if (nearestSlot == null) {
            System.out.println("No available " + requestedSlotType + " slot.");
            return null;
        }

        nearestSlot.setOccupied(true);
        ticketCounter++;
        String ticketId = "T-" + ticketCounter;

        ParkingTicket ticket = new ParkingTicket(ticketId, vehicle, nearestSlot.getSlotNumber(),
                nearestSlot.getFloorNumber(), nearestSlot.getSlotType(), entryTime);
        System.out.println("Parked: " + ticket);
        return ticket;
    }

    public void status() {
        System.out.println("---- Parking Lot Status ----");
        for (Floor floor : floors) {
            Map<SlotType, int[]> availability = new LinkedHashMap<>();
            for (SlotType type : SlotType.values()) {
                availability.put(type, new int[]{0, 0}); // [total, available]
            }

            for (ParkingSlot slot : floor.getSlots()) {
                int[] counts = availability.get(slot.getSlotType());
                counts[0]++;
                if (!slot.isOccupied()) counts[1]++;
            }

            System.out.println("Floor " + floor.getFloorNumber() + ":");
            for (Map.Entry<SlotType, int[]> entry : availability.entrySet()) {
                if (entry.getValue()[0] > 0) {
                    System.out.println("  " + entry.getKey() + " : " + entry.getValue()[1] + " available / " + entry.getValue()[0] + " total");
                }
            }
        }
    }

    public double exit(ParkingTicket ticket, LocalDateTime exitTime) {
        // Free the slot
        for (Floor floor : floors) {
            if (floor.getFloorNumber() == ticket.getFloorNumber()) {
                for (ParkingSlot slot : floor.getSlots()) {
                    if (slot.getSlotNumber() == ticket.getSlotNumber()) {
                        slot.setOccupied(false);
                        break;
                    }
                }
                break;
            }
        }

        // Calculate bill: ceiling of hours * hourly rate for the slot type
        long minutes = Duration.between(ticket.getEntryTime(), exitTime).toMinutes();
        long hours = (long) Math.ceil(minutes / 60.0);
        if (hours == 0) hours = 1;

        double rate = hourlyRates.get(ticket.getSlotType());
        double totalAmount = hours * rate;

        System.out.println("Exit - Ticket: " + ticket.getTicketId()
                + ", Floor: " + ticket.getFloorNumber()
                + ", Duration: " + hours + " hr(s)"
                + ", SlotType: " + ticket.getSlotType()
                + ", Amount: Rs." + totalAmount);
        return totalAmount;
    }
}
