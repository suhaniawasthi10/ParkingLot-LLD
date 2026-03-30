import java.time.LocalDateTime;

public class ParkingTicket {
    private String ticketId;
    private Vehicle vehicle;
    private int slotNumber;
    private int floorNumber;
    private SlotType slotType;
    private LocalDateTime entryTime;

    public ParkingTicket(String ticketId, Vehicle vehicle, int slotNumber, int floorNumber, SlotType slotType, LocalDateTime entryTime) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.slotNumber = slotNumber;
        this.floorNumber = floorNumber;
        this.slotType = slotType;
        this.entryTime = entryTime;
    }

    public String getTicketId() { return ticketId; }
    public Vehicle getVehicle() { return vehicle; }
    public int getSlotNumber() { return slotNumber; }
    public int getFloorNumber() { return floorNumber; }
    public SlotType getSlotType() { return slotType; }
    public LocalDateTime getEntryTime() { return entryTime; }

    @Override
    public String toString() {
        return "ParkingTicket{" +
                "ticketId='" + ticketId + '\'' +
                ", vehicle=" + vehicle.getVehicleNumber() +
                ", floor=" + floorNumber +
                ", slotNumber=" + slotNumber +
                ", slotType=" + slotType +
                ", entryTime=" + entryTime +
                '}';
    }
}
