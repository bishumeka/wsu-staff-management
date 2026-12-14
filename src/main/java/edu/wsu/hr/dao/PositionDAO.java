package edu.wsu.hr.dao;

import edu.wsu.hr.model.Position;
import edu.wsu.hr.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PositionDAO implements GenericDAO<Position> {

    @Override
    public boolean insert(Position pos) throws SQLException {
        String sql = "INSERT INTO positions (position_title, base_salary, employment_type, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pos.getPositionTitle());
            ps.setBigDecimal(2, pos.getBaseSalary());
            ps.setString(3, pos.getEmploymentType());
            ps.setString(4, pos.getDescription());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Position> findById(int id) throws SQLException {
        String sql = "SELECT * FROM positions WHERE position_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Position> findAll() throws SQLException {
        String sql = "SELECT * FROM positions ORDER BY position_title ASC";
        List<Position> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Position> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM positions WHERE position_title LIKE ? OR employment_type LIKE ? ORDER BY position_title ASC";
        String pattern = "%" + keyword.trim() + "%";
        List<Position> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public boolean update(Position pos) throws SQLException {
        String sql = "UPDATE positions SET position_title = ?, base_salary = ?, employment_type = ?, description = ? WHERE position_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pos.getPositionTitle());
            ps.setBigDecimal(2, pos.getBaseSalary());
            ps.setString(3, pos.getEmploymentType());
            ps.setString(4, pos.getDescription());
            ps.setInt(5, pos.getPositionId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM positions WHERE position_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Position mapRow(ResultSet rs) throws SQLException {
        Position p = new Position();
        p.setPositionId(rs.getInt("position_id"));
        p.setPositionTitle(rs.getString("position_title"));
        p.setBaseSalary(rs.getBigDecimal("base_salary"));
        p.setEmploymentType(rs.getString("employment_type"));
        p.setDescription(rs.getString("description"));
        return p;
    }
}