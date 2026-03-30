public class EntryGate {
    private int gateId;
    private int position;     // physical position on the floor
    private int floorNumber;  // which floor the gate is on

    public EntryGate(int gateId, int position, int floorNumber) {
        this.gateId = gateId;
        this.position = position;
        this.floorNumber = floorNumber;
    }

    public int getGateId() { return gateId; }
    public int getPosition() { return position; }
    public int getFloorNumber() { return floorNumber; }
}
