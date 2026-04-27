package ui;

import com.evcharging.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ChargingUI extends JFrame {

    private JTextField txtVehicle, txtStation, txtUnits, txtId;
    private JTable table;

    private ChargingService service = new ChargingService();

    public ChargingUI() {

        setTitle("EV Charging Station System");
        setSize(900, 500);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 🔹 TOP PANEL (INPUTS)
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));

        panel.add(new JLabel("Session ID:"));
        txtId = new JTextField();
        panel.add(txtId);

        panel.add(new JLabel("Vehicle Number:"));
        txtVehicle = new JTextField();
        panel.add(txtVehicle);

        panel.add(new JLabel("Station Name:"));
        txtStation = new JTextField();
        panel.add(txtStation);

        panel.add(new JLabel("Units Consumed:"));
        txtUnits = new JTextField();
        panel.add(txtUnits);

        add(panel, BorderLayout.NORTH);

        // 🔹 TABLE (CENTER)
        table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // 🔹 BUTTON PANEL (BOTTOM)
        JPanel btnPanel = new JPanel();

        JButton btnAdd = new JButton("Start Charging");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnView = new JButton("View All");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnView);

        add(btnPanel, BorderLayout.SOUTH);

        // 🔹 ACTIONS
        btnAdd.addActionListener(e -> addSession());
        btnUpdate.addActionListener(e -> updateSession());
        btnDelete.addActionListener(e -> deleteSession());
        btnView.addActionListener(e -> loadTable());

        // 🔥 TABLE CLICK AUTO-FILL
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();

                txtId.setText(table.getValueAt(row, 0).toString());
                txtVehicle.setText(table.getValueAt(row, 1).toString());
                txtStation.setText(table.getValueAt(row, 2).toString());
                txtUnits.setText(table.getValueAt(row, 3).toString());
            }
        });

        // 🔥 LOAD DATA ON START
        loadTable();

        setVisible(true);
    }

    private void addSession() {
        try {
            String v = txtVehicle.getText();
            String s = txtStation.getText();
            double u = Double.parseDouble(txtUnits.getText());

            service.startCharging(v, s, u);

            JOptionPane.showMessageDialog(this, "Charging Started!");
            loadTable();
            clearFields();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Units must be a number!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateSession() {
        try {
            if (txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter Session ID");
                return;
            }

            int id = Integer.parseInt(txtId.getText());

            String v = txtVehicle.getText();
            String s = txtStation.getText();
            double u = Double.parseDouble(txtUnits.getText());

            service.updateSession(id, v, s, u);

            JOptionPane.showMessageDialog(this, "Updated!");
            loadTable();
            clearFields();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID and Units must be numbers!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteSession() {
        try {
            if (txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter Session ID");
                return;
            }

            int id = Integer.parseInt(txtId.getText());

            service.deleteSession(id);

            JOptionPane.showMessageDialog(this, "Deleted!");
            loadTable();
            clearFields();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter valid numeric ID!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void loadTable() {
        List<ChargingSessionDTO> list = service.getAllSessions();

        String[] cols = {"ID", "Vehicle", "Station", "Units", "Cost"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        for (ChargingSessionDTO cs : list) {
            model.addRow(new Object[]{
                    cs.getSessionId(),
                    cs.getVehicleNumber(),
                    cs.getStationName(),
                    cs.getUnitsConsumed(),
                    cs.getTotalCost()
            });
        }

        table.setModel(model);
    }

    private void clearFields() {
        txtId.setText("");
        txtVehicle.setText("");
        txtStation.setText("");
        txtUnits.setText("");
    }

    public static void main(String[] args) {
        new ChargingUI();
    }
}