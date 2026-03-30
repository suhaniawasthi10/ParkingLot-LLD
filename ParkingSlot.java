public class ParkingSlot {
    private int slotNumber;
    private SlotType slotType;
    private boolean occupied;
    private int position;    // position within the floor
    private int floorNumber; // which floor this slot is on

    public ParkingSlot(int slotNumber, SlotType slotType, int position, int floorNumber) {
        this.slotNumber = slotNumber;
        this.slotType = slotType;
        this.occupied = false;
        this.position = position;
        this.floorNumber = floorNumber;
    }

    public int getSlotNumber() { return slotNumber; }
    public SlotType getSlotType() { return slotType; }
    public boolean isOccupied() { return occupied; }
    public void setOccupied(boolean occupied) { this.occupied = occupied; }
    public int getPosition() { return position; }
    public int getFloorNumber() { return floorNumber; }
}
