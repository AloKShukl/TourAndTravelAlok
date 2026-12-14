package com.files.entites;

import com.files.config.DBConnection;
import com.files.service.PasswordService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Datadao {

    private Data mapUser(ResultSet rs) throws SQLException {
        Data user = new Data();

        user.setName(rs.getString("Name"));
        user.setEmail(rs.getString("Email"));
        user.setPhone(rs.getLong("Phone"));
        user.setAddress(rs.getString("Address"));
        user.setImageFileName(rs.getString("imageFileName"));
        user.setRole(rs.getString("role"));

        return user;
    }

    public Data checklogin(String email, String password) {

        String sql = "SELECT Name, Email, Password, Phone, Address, imageFileName, role FROM Tourdata WHERE Email=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() && PasswordService.verifyPassword(
                        password, rs.getString("Password"))) {

                    return mapUser(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public Data searchUser(String email) {

        String sql = "SELECT Name, Email, Phone, Address, "
                   + "imageFileName, role FROM Tourdata WHERE Email=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public Integer insertRecord(Data da) {

        String sql = "INSERT INTO Tourdata "
                   + "(Name, Email, Password, Phone, Address, "
                   + "imageFileName) VALUES (?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, da.getName());
            ps.setString(2, da.getEmail());
            ps.setString(3,
                PasswordService.hashPassword(da.getPassword()));
            ps.setLong(4, da.getPhone());
            ps.setString(5, da.getAddress());
            ps.setString(6, da.getImageFileName());

            return ps.executeUpdate();

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int DeleteUser(String email) {

        String sql = "DELETE FROM Tourdata WHERE Email=? AND role='USER'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int updaterecord(Data da) {

        String sql = "UPDATE Tourdata SET Name=?, Phone=?, "
                   + "Address=? WHERE Email=? AND role='USER'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, da.getName());
            ps.setLong(2, da.getPhone());
            ps.setString(3, da.getAddress());
            ps.setString(4, da.getEmail());

            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public List<Data> getRecords(int start, int total) {

        List<Data> users = new ArrayList<>();

        String sql = "SELECT Name, Email, Phone, Address, "
                   + "imageFileName, role FROM Tourdata "
                   + "ORDER BY Email LIMIT ?,?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, start);
            ps.setInt(2, total);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return users;
    }

    public int countRecords() {

        String sql = "SELECT COUNT(*) FROM Tourdata";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int UpdatePass(String pass, String email) {

        String sql = "UPDATE Tourdata SET Password=? WHERE Email=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, PasswordService.hashPassword(pass));
            ps.setString(2, email);

            return ps.executeUpdate();

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int UploadImage(String email, String imageFileName) {

        String sql = "UPDATE Tourdata SET imageFileName=? WHERE Email=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, imageFileName);
            ps.setString(2, email);

            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
}
