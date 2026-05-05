package dao;

import model.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/student_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    public Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, student_code, full_name, email, major, created_at FROM students";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { students.add(mapRow(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return students;
    }

    public Student getStudentById(int id) {
        String sql = "SELECT id, student_code, full_name, email, major, created_at FROM students WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Student s = new Student();
                    s.setId(rs.getInt("id"));
                    s.setStudentCode(rs.getString("student_code"));
                    s.setFullName(rs.getString("full_name"));
                    s.setEmail(rs.getString("email"));
                    s.setMajor(rs.getString("major"));
                    s.setCreatedAt(rs.getTimestamp("created_at"));
                    return s;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Student> searchStudents(String keyword) {
        List<Student> students = new ArrayList<>();
        String searchPattern = "%" + keyword + "%";
        String sql = "SELECT id, student_code, full_name, email, major, created_at FROM students " +
                     "WHERE student_code LIKE ? OR full_name LIKE ? OR email LIKE ? " +
                     "ORDER BY id DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Student s = new Student();
                    s.setId(rs.getInt("id"));
                    s.setStudentCode(rs.getString("student_code"));
                    s.setFullName(rs.getString("full_name"));
                    s.setEmail(rs.getString("email"));
                    s.setMajor(rs.getString("major"));
                    s.setCreatedAt(rs.getTimestamp("created_at"));
                    students.add(s);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    public List<Student> getStudentsSorted(String sortBy, String order) {
        String[] validColumns = {"id", "student_code", "full_name", "email", "major"};
        String safeSortBy = "id";
        for (String col : validColumns) {
            if (col.equals(sortBy)) { safeSortBy = col; break; }
        }
        String safeOrder = "DESC".equalsIgnoreCase(order) ? "DESC" : "ASC";

        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, student_code, full_name, email, major, created_at FROM students ORDER BY "
                     + safeSortBy + " " + safeOrder;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { students.add(mapRow(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return students;
    }

    public List<Student> getStudentsByMajor(String major) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, student_code, full_name, email, major, created_at FROM students " +
                     "WHERE major = ? ORDER BY id DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, major);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { students.add(mapRow(rs)); }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return students;
    }

    public List<Student> getStudentsFiltered(String major, String sortBy, String order) {
        String[] validColumns = {"id", "student_code", "full_name", "email", "major"};
        String safeSortBy = "id";
        for (String col : validColumns) {
            if (col.equals(sortBy)) { safeSortBy = col; break; }
        }
        String safeOrder = "DESC".equalsIgnoreCase(order) ? "DESC" : "ASC";

        List<Student> students = new ArrayList<>();
        boolean filterMajor = (major != null && !major.trim().isEmpty());
        String sql = "SELECT id, student_code, full_name, email, major, created_at FROM students"
                     + (filterMajor ? " WHERE major = ?" : "")
                     + " ORDER BY " + safeSortBy + " " + safeOrder;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filterMajor) ps.setString(1, major);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { students.add(mapRow(rs)); }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return students;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setStudentCode(rs.getString("student_code"));
        s.setFullName(rs.getString("full_name"));
        s.setEmail(rs.getString("email"));
        s.setMajor(rs.getString("major"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        return s;
    }

    public int getTotalStudents() {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public List<Student> getStudentsPaginated(int offset, int limit) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, student_code, full_name, email, major, created_at FROM students " +
                     "ORDER BY id DESC LIMIT ? OFFSET ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { students.add(mapRow(rs)); }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return students;
    }

    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (student_code, full_name, email, major, created_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getStudentCode());
            ps.setString(2, student.getFullName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getMajor());
            ps.setTimestamp(5, student.getCreatedAt());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET student_code=?, full_name=?, email=?, major=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getStudentCode());
            ps.setString(2, student.getFullName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getMajor());
            ps.setInt(5, student.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
