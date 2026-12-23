package com.quiz.dao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.quiz.model.User;
import com.quiz.model.UserRole;

@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<User> USER_MAPPER = (rs, rowNum) -> {
        User user = new User();
        user.setUserId(rs.getLong("user_id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setRole(UserRole.valueOf(rs.getString("role")));
        Timestamp createdAt = rs.getTimestamp("created_at");
        user.setCreatedAt(createdAt != null ? createdAt.toInstant() : null);
        return user;
    };

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long create(User user) {
        String sql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole().name());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : null;
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT user_id, name, email, password, role, created_at FROM users WHERE email = ?";
        List<User> results = jdbcTemplate.query(sql, USER_MAPPER, email);
        return results.stream().findFirst();
    }

    public Optional<User> findById(Long userId) {
        String sql = "SELECT user_id, name, email, password, role, created_at FROM users WHERE user_id = ?";
        List<User> results = jdbcTemplate.query(sql, USER_MAPPER, userId);
        return results.stream().findFirst();
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    public List<User> findAllStudents() {
        String sql = "SELECT user_id, name, email, password, role, created_at "
                   + "FROM users WHERE role = 'STUDENT' ORDER BY created_at DESC";
        List<User> students = jdbcTemplate.query(sql, USER_MAPPER);
        // Never expose password hashes beyond authentication checks
        for (User s : students) {
            s.setPassword(null);
        }
        return students;
    }

    public int countStudents() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE role = 'STUDENT'", Integer.class);
        return count != null ? count : 0;
    }
}
