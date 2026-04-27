package com.evcharging;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChargingSessionDAOImp implements ChargingSessionDAO {

    private static final String URL =
        "jdbc:mysql://127.0.0.1:3306/ev_charging?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = "lily123";

    // 🔹 Common connection method
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    @Override
    public void addSession(ChargingSessionDTO session) {
        String sql = "INSERT INTO charging_session " +
                     "(vehicle_number, station_name, units_consumed, total_cost) " +
                     "VALUES (?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            System.out.println("DB Connected (INSERT)");

            pst.setString(1, session.getVehicleNumber());
            pst.setString(2, session.getStationName());
            pst.setDouble(3, session.getUnitsConsumed());
            pst.setDouble(4, session.getTotalCost());

            pst.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public ChargingSessionDTO getSessionById(int id) {
        String sql = "SELECT * FROM charging_session WHERE session_id=?";
        ChargingSessionDTO session = null;

        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                session = new ChargingSessionDTO(
                        rs.getInt("session_id"),
                        rs.getString("vehicle_number"),
                        rs.getString("station_name"),
                        rs.getDouble("units_consumed"),
                        rs.getDouble("total_cost")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return session;
    }

    @Override
    public List<ChargingSessionDTO> getAllSessions() {
        List<ChargingSessionDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM charging_session";

        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            System.out.println("DB Connected (FETCH)");

            while (rs.next()) {
                list.add(new ChargingSessionDTO(
                        rs.getInt("session_id"),
                        rs.getString("vehicle_number"),
                        rs.getString("station_name"),
                        rs.getDouble("units_consumed"),
                        rs.getDouble("total_cost")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    @Override
    public void updateSession(ChargingSessionDTO session) {
        String sql = "UPDATE charging_session SET vehicle_number=?, " +
                     "station_name=?, units_consumed=?, total_cost=? " +
                     "WHERE session_id=?";

        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, session.getVehicleNumber());
            pst.setString(2, session.getStationName());
            pst.setDouble(3, session.getUnitsConsumed());
            pst.setDouble(4, session.getTotalCost());
            pst.setInt(5, session.getSessionId());

            pst.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteSession(int id) {
        String sql = "DELETE FROM charging_session WHERE session_id=?";

        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);
            pst.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}