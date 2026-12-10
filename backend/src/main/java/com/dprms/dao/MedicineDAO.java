package com.dprms.dao;

import com.dprms.model.Medicine;
import com.dprms.util.DBUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the medicines table.
 */
public class MedicineDAO {

    /**
     * Lists all medicines prescribed to a patient, newest start date first.
     */
    public List<Medicine> findByPatientId(int patientId) throws SQLException {
        String sql = "SELECT id, patient_id, name, dose, start_date "
                + "FROM medicines WHERE patient_id = ? ORDER BY start_date DESC, id DESC";
        List<Medicine> medicines = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Medicine m = new Medicine();
                    m.setId(rs.getInt("id"));
                    m.setPatientId(rs.getInt("patient_id"));
                    m.setName(rs.getString("name"));
                    m.setDose(rs.getString("dose"));
                    Date d = rs.getDate("start_date");
                    if (d != null) {
                        m.setStartDate(d.toLocalDate());
                    }
                    medicines.add(m);
                }
            }
        }
        return medicines;
    }

    /**
     * Inserts a new medicine prescription for a patient.
     */
    public void insert(Medicine medicine) throws SQLException {
        String sql = "INSERT INTO medicines (patient_id, name, dose, start_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicine.getPatientId());
            ps.setString(2, medicine.getName());
            ps.setString(3, medicine.getDose());
            ps.setDate(4, Date.valueOf(medicine.getStartDate()));
            ps.executeUpdate();
        }
    }
}
