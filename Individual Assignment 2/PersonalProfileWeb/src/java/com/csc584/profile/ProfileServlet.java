package com.csc584.profile;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "ProfileServlet", urlPatterns = {"/ProfileServlet", "/viewProfiles"})
public class ProfileServlet extends HttpServlet {

    private static final String DB_URL = "jdbc:derby://localhost:1527/student_profiles";
    private static final String DB_USER = "app";
    private static final String DB_PASSWORD = "app";

    private Connection getConnection() throws ClassNotFoundException, SQLException {
        Class.forName("org.apache.derby.jdbc.ClientDriver");
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        String name = request.getParameter("name");
        String studentId = request.getParameter("studentId");
        String program = request.getParameter("program");
        String email = request.getParameter("email");
        String hobbies = request.getParameter("hobbies");
        String introduction = request.getParameter("introduction");

        // Kemas kini profil sedia ada
        if ("update".equals(action)) {
            String idParam = request.getParameter("id");
            int id;
            try {
                id = Integer.parseInt(idParam != null ? idParam.trim() : "");
            } catch (NumberFormatException e) {
                response.sendRedirect(request.getContextPath() + "/viewProfiles");
                return;
            }

            ProfileBean profile = new ProfileBean(
                    id, name, studentId, program, email, hobbies, introduction);

            String sql = "UPDATE profiles "
                       + "SET name = ?, student_id = ?, program = ?, email = ?, hobbies = ?, introduction = ? "
                       + "WHERE id = ?";

            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, profile.getName());
                ps.setString(2, profile.getStudentId());
                ps.setString(3, profile.getProgram());
                ps.setString(4, profile.getEmail());
                ps.setString(5, profile.getHobbies());
                ps.setString(6, profile.getIntroduction());
                ps.setInt(7, profile.getId());
                ps.executeUpdate();

                response.sendRedirect(request.getContextPath() + "/viewProfiles?status=updated");
                return;

            } catch (Exception e) {
                throw new ServletException("Database error while updating profile: " + e.getMessage(), e);
            }
        }

        // Tambah profil baharu (default dari index.html)
        ProfileBean profile = new ProfileBean(
                name, studentId, program, email, hobbies, introduction);

        String sql = "INSERT INTO profiles "
                   + "(name, student_id, program, email, hobbies, introduction) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, profile.getName());
            ps.setString(2, profile.getStudentId());
            ps.setString(3, profile.getProgram());
            ps.setString(4, profile.getEmail());
            ps.setString(5, profile.getHobbies());
            ps.setString(6, profile.getIntroduction());
            ps.executeUpdate();

            request.setAttribute("profile", profile);
            request.setAttribute("statusMessage", "Profile successfully saved to the database!");
            request.getRequestDispatcher("/profile.jsp").forward(request, response);

        } catch (Exception e) {
            throw new ServletException("Database error while saving profile: " + e.getMessage(), e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        // Buka halaman edit dengan data profil sedia ada
        if ("edit".equals(action)) {
            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.trim().isEmpty()) {
                int id;
                try {
                    id = Integer.parseInt(idParam.trim());
                } catch (NumberFormatException e) {
                    response.sendRedirect(request.getContextPath() + "/viewProfiles");
                    return;
                }

                String sql = "SELECT id, name, student_id, program, email, hobbies, introduction "
                           + "FROM profiles WHERE id = ?";

                try (Connection conn = getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            ProfileBean profile = new ProfileBean(
                                    rs.getInt("id"),
                                    rs.getString("name"),
                                    rs.getString("student_id"),
                                    rs.getString("program"),
                                    rs.getString("email"),
                                    rs.getString("hobbies"),
                                    rs.getString("introduction")
                            );
                            request.setAttribute("profile", profile);
                            request.getRequestDispatcher("/editProfile.jsp").forward(request, response);
                            return;
                        }
                    }
                } catch (Exception e) {
                    throw new ServletException("Error loading profile for edit: " + e.getMessage(), e);
                }
            }
            response.sendRedirect(request.getContextPath() + "/viewProfiles");
            return;
        }

        // Delete profile
        if ("delete".equals(action)) {
            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.trim().isEmpty()) {
                try (Connection conn = getConnection();
                     PreparedStatement ps = conn.prepareStatement("DELETE FROM profiles WHERE id = ?")) {
                    ps.setInt(1, Integer.parseInt(idParam.trim()));
                    ps.executeUpdate();
                } catch (NumberFormatException e) {
                    // Abaikan jika ID tidak sah
                } catch (Exception e) {
                    throw new ServletException("Error deleting profile: " + e.getMessage(), e);
                }
            }
            response.sendRedirect(request.getContextPath() + "/viewProfiles");
            return;
        }

        // Search (Name / Student ID) + Filter (Program)
        String keyword = request.getParameter("keyword");
        String programFilter = request.getParameter("programFilter");

        List<ProfileBean> profileList = new ArrayList<>();
        List<String> programList = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT id, name, student_id, program, email, hobbies, introduction "
              + "FROM profiles WHERE 1=1");
        List<String> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (LOWER(name) LIKE ? OR LOWER(student_id) LIKE ?)");
            String likePattern = "%" + keyword.trim().toLowerCase() + "%";
            params.add(likePattern);
            params.add(likePattern);
        }

        if (programFilter != null && !programFilter.trim().isEmpty()) {
            sql.append(" AND program = ?");
            params.add(programFilter.trim());
        }

        sql.append(" ORDER BY id DESC");

        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setString(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        profileList.add(new ProfileBean(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("student_id"),
                                rs.getString("program"),
                                rs.getString("email"),
                                rs.getString("hobbies"),
                                rs.getString("introduction")
                        ));
                    }
                }
            }

            try (PreparedStatement psProg = conn.prepareStatement(
                    "SELECT DISTINCT program FROM profiles ORDER BY program");
                 ResultSet rsProg = psProg.executeQuery()) {
                while (rsProg.next()) {
                    programList.add(rsProg.getString("program"));
                }
            }

            request.setAttribute("profileList", profileList);
            request.setAttribute("programList", programList);
            request.setAttribute("keyword", keyword != null ? keyword : "");
            request.setAttribute("programFilter", programFilter != null ? programFilter : "");
            request.getRequestDispatcher("/viewProfiles.jsp").forward(request, response);

        } catch (Exception e) {
            throw new ServletException("Database error while retrieving profiles: " + e.getMessage(), e);
        }
    }
}