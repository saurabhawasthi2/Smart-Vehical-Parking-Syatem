import java.util.*;

// 🔹 Vehicle Abstract Class
abstract class Vehicle {
    private String regNo;
    private String vehicleNo;

    public Vehicle(String regNo, String vehicleNo) {
        this.regNo = regNo;
        this.vehicleNo = vehicleNo;
    }

    public String getRegNo() {
        return regNo;
    }

    public String getVehicleNo() {
        return vehicleNo;
    }

    abstract public String getType();
}

// 🔹 Bike Class
class Bike extends Vehicle {
    public Bike(String regNo, String vehicleNo) {
        super(regNo, vehicleNo);
    }
    public String getType() { return "Bike"; }
}

// 🔹 Car Class
class Car extends Vehicle {
    public Car(String regNo, String vehicleNo) {
        super(regNo, vehicleNo);
    }
    public String getType() { return "Car"; }
}

// 🔹 Truck Class
class Truck extends Vehicle {
    public Truck(String regNo, String vehicleNo) {
        super(regNo, vehicleNo);
    }
    public String getType() { return "Truck"; }
}

// 🔹 Parking Slot
class ParkingSlot {
    private int slotId;
    private boolean isOccupied;
    private Vehicle vehicle;

    public ParkingSlot(int slotId) {
        this.slotId = slotId;
        this.isOccupied = false; // initially empty
    }

    public boolean isOccupied() {
        return isOccupied;
    }

    public void assignVehicle(Vehicle v) {
        if (!isOccupied) {
            this.vehicle = v;
            this.isOccupied = true;
            System.out.println(v.getType() + " parked in Slot " + slotId);
        } else {
            System.out.println(" Parking Slot " + slotId + " already occupied!");
        }
    }

    public void removeVehicle() {
        if (isOccupied) {
            System.out.println(vehicle.getType() + " with Reg: " + vehicle.getRegNo() +
                    " & VehicleNo: " + vehicle.getVehicleNo() + " left Slot " + slotId);
            this.vehicle = null;
            this.isOccupied = false;
        } else {
            System.out.println(" Slot " + slotId + " is already empty!");
        }
    }

    public Vehicle getVehicle() { return vehicle; }
    public int getSlotId() { return slotId; }
}

// 🔹 Payment Interface
interface Payment {
    void pay(double amount);
}

class CashPayment implements Payment {
    public void pay(double amount) { System.out.println("💰 Paid ₹" + amount + " in Cash."); }
}

class CardPayment implements Payment {
    public void pay(double amount) { System.out.println("💳 Paid ₹" + amount + " by Card."); }
}

class UPIPayment implements Payment {
    public void pay(double amount) { System.out.println("📱 Paid ₹" + amount + " via UPI."); }
}

// 🔹 Fee Calculator
class FeeCalculator {
    public double calculateFee(Vehicle v, int hours) {
        switch (v.getType()) {
            case "Car": return hours * 20.0;
            case "Bike": return hours * 10.0;
            case "Truck": return hours * 50.0;
            default: return hours * 15.0;
        }
    }
}

// 🔹 Parking Lot
class ParkingLot {
    private List<ParkingSlot> slots = new ArrayList<>();
    private FeeCalculator feeCalc = new FeeCalculator();

    public ParkingLot(int capacity) {
        for (int i = 1; i <= capacity; i++) {
            slots.add(new ParkingSlot(i));
        }
    }

    public void parkVehicle(Vehicle v) throws Exception {
        for (ParkingSlot slot : slots) {
            if (!slot.isOccupied()) {
                slot.assignVehicle(v);
                return;
            }
        }
        throw new Exception(" Parking Full! Cannot park " + v.getType());
    }

    public void leaveVehicle(int slotId, int hours, Payment payment) {
        ParkingSlot slot = slots.get(slotId - 1);
        if (slot.isOccupied()) {
            double fee = feeCalc.calculateFee(slot.getVehicle(), hours);
            payment.pay(fee);
            slot.removeVehicle();
        } else {
            System.out.println(" Slot " + slotId + " is already empty!");
        }
    }

    public void displayStatus() {
        System.out.println("\n--- Parking Lot Status ---");
        for (ParkingSlot slot : slots) {
            if (slot.isOccupied())
                System.out.println("Slot " + slot.getSlotId() + " -> " + slot.getVehicle().getType() +
                        " (" + slot.getVehicle().getRegNo() + ")");
            else
                System.out.println("Slot " + slot.getSlotId() + " -> Empty");
        }
    }
}

// 🔹 Main Driver with Menu
public class SmartParkingSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ParkingLot lot = new ParkingLot(5); // capacity = 5 slots

        while (true) {
            System.out.println("\n===== SMART PARKING MENU =====");
            System.out.println("1. Park Vehicle");
            System.out.println("2. Leave Parking");
            System.out.println("3. Display Status");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter Vehicle Type (1.Car 2.Bike 3.Truck): ");
                    int type = sc.nextInt();
                    System.out.print("Enter Reg No: ");
                    String reg = sc.next();
                    System.out.print("Enter Vehicle No: ");
                    String vno = sc.next();

                    Vehicle v = null;
                    if (type == 1) v = new Car(reg, vno);
                    else if (type == 2) v = new Bike(reg, vno);
                    else if (type == 3) v = new Truck(reg, vno);
                    else {
                        System.out.println(" Invalid type!");
                        break;
                    }

                    try {
                        lot.parkVehicle(v);
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 2:
                    System.out.print("Enter Slot ID: ");
                    int slotId = sc.nextInt();
                    System.out.print("Enter hours parked: ");
                    int hours = sc.nextInt();
                    System.out.print("Choose Payment (1.Cash 2.Card 3.UPI): ");
                    int payType = sc.nextInt();

                    Payment payment = null;
                    switch (payType) {
                        case 1: payment = new CashPayment(); break;
                        case 2: payment = new CardPayment(); break;
                        case 3: payment = new UPIPayment(); break;
                        default: System.out.println(" Invalid Payment method!"); break;
                    }

                    if (payment != null) {
                        lot.leaveVehicle(slotId, hours, payment);
                    }
                    break;

                case 3:
                    lot.displayStatus();
                    break;

                case 4:
                    System.out.println(" Exiting... Thank you!");
                    sc.close();
                    System.exit(0);

                default:
                    System.out.println(" Invalid Choice!");
            }
        }
    }
}
