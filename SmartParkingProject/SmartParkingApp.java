import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// ==========================================
// 1. EXCEPTION HANDLING (Custom Exception)
// ==========================================
class ParkingException extends Exception {
    public ParkingException(String message) {
        super(message);
    }
}

// ==========================================
// 2. INTERFACE (Contract for Billing)
// ==========================================
interface Billable {
    String generateReceipt(int hoursParked);
}

// ==========================================
// 3. ABSTRACTION & ENCAPSULATION
// ==========================================
abstract class Vehicle implements Billable {
    private String plateNumber; // Encapsulated (private)
    private String entryTime;

    public Vehicle(String plateNumber) {
        this.plateNumber = plateNumber.toUpperCase();
        this.entryTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
    }

    // Public Getters
    public String getPlateNumber() { return plateNumber; }
    public String getEntryTime() { return entryTime; }

    // Abstract methods (must be implemented by child classes)
    public abstract double calculateFee(int hours);
    public abstract String getType();

    @Override
    public String generateReceipt(int hoursParked) {
        double total = calculateFee(hoursParked); // Polymorphism in action!
        return "=== SMART CITY PARKING RECEIPT ===\n" +
               "Vehicle No   : " + plateNumber + "\n" +
               "Vehicle Type : " + getType() + "\n" +
               "Entry Time   : " + entryTime + "\n" +
               "Duration     : " + hoursParked + " Hour(s)\n" +
               "Total Amount : Rs. " + total + "\n" +
               "==================================";
    }
}

// ==========================================
// 4. INHERITANCE & POLYMORPHISM (Overriding)
// ==========================================
class TwoWheeler extends Vehicle {
    public TwoWheeler(String plateNumber) {
        super(plateNumber);
    }

    @Override
    public double calculateFee(int hours) {
        return hours * 20.0; // Rs. 20 per hour
    }

    @Override
    public String getType() {
        return "Two-Wheeler";
    }
}

class FourWheeler extends Vehicle {
    public FourWheeler(String plateNumber) {
        super(plateNumber);
    }

    @Override
    public double calculateFee(int hours) {
        return hours * 50.0; // Rs. 50 per hour
    }

    @Override
    public String getType() {
        return "Four-Wheeler";
    }
}

class ElectricVehicle extends Vehicle {
    private boolean fastCharging;

    public ElectricVehicle(String plateNumber, boolean fastCharging) {
        super(plateNumber);
        this.fastCharging = fastCharging;
    }

    @Override
    public double calculateFee(int hours) {
        double base = hours * 40.0; // Rs. 40 per hour
        return fastCharging ? base + 60.0 : base; // +Rs. 60 flat charging fee
    }

    @Override
    public String getType() {
        return fastCharging ? "EV (With Charging)" : "EV (Parking Only)";
    }
}

// ==========================================
// 5. FRONTEND GUI (Java Swing)
// ==========================================
public class SmartParkingApp extends JFrame {
    private static final int TOTAL_SLOTS = 8;
    private Vehicle[] parkedVehicles = new Vehicle[TOTAL_SLOTS]; // Array of Objects
    private JButton[] slotButtons = new JButton[TOTAL_SLOTS];

    private JTextField plateField;
    private JComboBox<String> typeBox;
    private JCheckBox chargingCheck;
    private JLabel statusLabel;
    private double totalRevenue = 0.0;

    public SmartParkingApp() {
        setTitle("Smart City - Parking Management System");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- TOP PANEL: Dashboard Status ---
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(30, 41, 59));
        statusLabel = new JLabel("Available Slots: 8 / 8  |  Total Revenue: Rs. 0.0");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.setBorder(new EmptyBorder(12, 10, 12, 10));
        topPanel.add(statusLabel);
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER PANEL: Visual Parking Grid ---
        JPanel gridPanel = new JPanel(new GridLayout(2, 4, 15, 15));
        gridPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        for (int i = 0; i < TOTAL_SLOTS; i++) {
            final int slotIndex = i;
            slotButtons[i] = new JButton("<html><center>SLOT S" + (i + 1) + "<br><b>AVAILABLE</b></center></html>");
            slotButtons[i].setBackground(new Color(34, 197, 94)); // Green
            slotButtons[i].setForeground(Color.WHITE);
            slotButtons[i].setFont(new Font("Arial", Font.PLAIN, 13));
            slotButtons[i].setFocusPainted(false);

            // Clicking an occupied slot checks out the vehicle
            slotButtons[i].addActionListener(e -> handleSlotClick(slotIndex));
            gridPanel.add(slotButtons[i]);
        }
        add(gridPanel, BorderLayout.CENTER);

        // --- BOTTOM PANEL: Vehicle Entry Controls ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Vehicle Check-In"));

        bottomPanel.add(new JLabel("Plate No:"));
        plateField = new JTextField(10);
        bottomPanel.add(plateField);

        bottomPanel.add(new JLabel("Type:"));
        String[] types = {"Two-Wheeler", "Four-Wheeler", "Electric Vehicle"};
        typeBox = new JComboBox<>(types);
        bottomPanel.add(typeBox);

        chargingCheck = new JCheckBox("EV Fast Charge (+Rs.60)");
        chargingCheck.setEnabled(false);
        bottomPanel.add(chargingCheck);

        // Enable charging checkbox only when Electric Vehicle is chosen
        typeBox.addActionListener(e -> {
            boolean isEV = typeBox.getSelectedItem().equals("Electric Vehicle");
            chargingCheck.setEnabled(isEV);
            if (!isEV) chargingCheck.setSelected(false);
        });

        JButton parkBtn = new JButton("Park Vehicle");
        parkBtn.setBackground(new Color(37, 99, 235));
        parkBtn.setForeground(Color.WHITE);
        parkBtn.addActionListener(e -> parkVehicle());
        bottomPanel.add(parkBtn);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Method Overloading Example 1: Auto-assign nearest free slot
    private void parkVehicle() {
        try {
            String plate = plateField.getText().trim();
            if (plate.isEmpty()) {
                throw new ParkingException("Please enter a valid Vehicle Plate Number!");
            }

            // Find first empty slot
            int freeSlot = -1;
            for (int i = 0; i < TOTAL_SLOTS; i++) {
                if (parkedVehicles[i] == null) {
                    freeSlot = i;
                    break;
                }
            }

            if (freeSlot == -1) {
                throw new ParkingException("Parking Lot is FULL! No slots available.");
            }

            // Create specific subclass object based on user choice
            String selectedType = (String) typeBox.getSelectedItem();
            Vehicle v;
            if (selectedType.equals("Two-Wheeler")) {
                v = new TwoWheeler(plate);
            } else if (selectedType.equals("Four-Wheeler")) {
                v = new FourWheeler(plate);
            } else {
                v = new ElectricVehicle(plate, chargingCheck.isSelected());
            }

            parkVehicle(v, freeSlot); // Calls overloaded method below

        } catch (ParkingException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Method Overloading Example 2: Assign vehicle to a specific slot index
    private void parkVehicle(Vehicle v, int slotIndex) {
        parkedVehicles[slotIndex] = v;
        slotButtons[slotIndex].setBackground(new Color(239, 68, 68)); // Red
        slotButtons[slotIndex].setText("<html><center>SLOT S" + (slotIndex + 1) +
                "<br><b>" + v.getPlateNumber() + "</b><br>(" + v.getType() + ")</center></html>");

        plateField.setText("");
        updateDashboard();
    }

    // Handle Check-Out when clicking a slot
    private void handleSlotClick(int slotIndex) {
        Vehicle v = parkedVehicles[slotIndex];
        if (v == null) {
            JOptionPane.showMessageDialog(this, "Slot S" + (slotIndex + 1) + " is currently empty. Use the bottom bar to park a vehicle.");
            return;
        }

        // Ask hours parked for easy live demo
        String input = JOptionPane.showInputDialog(this,
                "Checkout for " + v.getPlateNumber() + "\nEnter hours parked (e.g., 1, 2, 3):", "1");

        if (input != null) {
            try {
                int hours = Integer.parseInt(input.trim());
                if (hours <= 0) throw new NumberFormatException();

                double fee = v.calculateFee(hours);
                totalRevenue += fee;
                String receipt = v.generateReceipt(hours);

                // Save receipt to a local log file (File Handling)
                saveToLogFile(receipt);

                // Show receipt popup
                JOptionPane.showMessageDialog(this, receipt, "Payment & Receipt", JOptionPane.INFORMATION_MESSAGE);

                // Free the slot
                parkedVehicles[slotIndex] = null;
                slotButtons[slotIndex].setBackground(new Color(34, 197, 94)); // Back to Green
                slotButtons[slotIndex].setText("<html><center>SLOT S" + (slotIndex + 1) + "<br><b>AVAILABLE</b></center></html>");
                updateDashboard();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid positive number of hours!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateDashboard() {
        int available = 0;
        for (Vehicle v : parkedVehicles) {
            if (v == null) available++;
        }
        statusLabel.setText("Available Slots: " + available + " / " + TOTAL_SLOTS +
                "  |  Total Revenue: Rs. " + totalRevenue);
    }

    private void saveToLogFile(String receipt) {
        try (FileWriter writer = new FileWriter("parking_history.txt", true)) {
            writer.write(receipt + "\n\n");
        } catch (IOException e) {
            System.out.println("Could not save log: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SmartParkingApp().setVisible(true);
        });
    }
}