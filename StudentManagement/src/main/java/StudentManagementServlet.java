import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.example.model.Student;
import com.example.security.Passwords;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * One servlet for the whole application. The "action" parameter selects what to do:
 * POST signUp, signIn, logout, addStudent, deleteStudent, updateStudent;
 * GET listStudents, listTop10Students.
 */
@WebServlet("/StudentManagementServlet")
public class StudentManagementServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private String dbUrl;

    /**
     * The database file is set by the "db.path" context parameter in web.xml. When it is not
     * set, student.db in the user's home folder is used. SQLite creates the file if needed.
     */
    @Override
    public void init() throws ServletException {
        super.init();
        String configured = getServletContext().getInitParameter("db.path");
        Path dbFile = (configured == null || configured.isBlank())
                ? Paths.get(System.getProperty("user.home"), "student.db")
                : Paths.get(configured);
        dbUrl = "jdbc:sqlite:" + dbFile.toAbsolutePath();
        log("Using database " + dbFile.toAbsolutePath());

        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new ServletException("sqlite-jdbc is missing from WEB-INF/lib", e);
        }

        try (Connection connection = connect();
             Statement stmt = connection.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "username TEXT UNIQUE NOT NULL, "
                    + "password TEXT NOT NULL)");
            stmt.execute("CREATE TABLE IF NOT EXISTS students ("
                    + "student_number INTEGER PRIMARY KEY, "
                    + "name TEXT NOT NULL, "
                    + "surname TEXT NOT NULL, "
                    + "score REAL NOT NULL)");
        } catch (SQLException e) {
            throw new ServletException("Database initialization failed", e);
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            switch (action == null ? "" : action) {
                case "signUp" -> signUp(request, response);
                case "signIn" -> signIn(request, response);
                case "logout" -> logout(request, response);
                case "addStudent" -> addStudent(request, response);
                case "deleteStudent" -> deleteStudent(request, response);
                case "updateStudent" -> updateStudent(request, response);
                default -> response.sendRedirect("index.jsp");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            switch (action == null ? "" : action) {
                case "listStudents" -> listStudents(request, response, false);
                case "listTop10Students" -> listStudents(request, response, true);
                default -> response.sendRedirect("dashboard.jsp");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private static void redirect(HttpServletResponse response, String page, String key, String text)
            throws IOException {
        response.sendRedirect(page + "?" + key + "=" + URLEncoder.encode(text, StandardCharsets.UTF_8));
    }

    private void signUp(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        if (username == null || username.isBlank() || password == null || password.length() < 6) {
            redirect(response, "signUp.jsp", "error", "Choose a username and a password of at least 6 characters");
            return;
        }
        try (Connection connection = connect();
             PreparedStatement ps = connection.prepareStatement(
                     "INSERT INTO users (username, password) VALUES (?, ?)")) {
            ps.setString(1, username.trim());
            ps.setString(2, Passwords.hash(password));
            ps.executeUpdate();
            redirect(response, "index.jsp", "message", "Sign up successful, you can sign in now");
        } catch (SQLException e) {
            redirect(response, "signUp.jsp", "error", "This username is already taken");
        }
    }

    private void signIn(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        try (Connection connection = connect();
             PreparedStatement ps = connection.prepareStatement(
                     "SELECT password FROM users WHERE username = ?")) {
            ps.setString(1, username == null ? "" : username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (password != null && rs.next() && Passwords.verify(password, rs.getString("password"))) {
                    HttpSession old = request.getSession(false);
                    if (old != null) {
                        old.invalidate(); // new session id after sign-in
                    }
                    request.getSession(true).setAttribute("username", username.trim());
                    response.sendRedirect("dashboard.jsp");
                } else {
                    redirect(response, "index.jsp", "error", "Invalid username or password");
                }
            }
        }
    }

    private void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        redirect(response, "index.jsp", "message", "You have signed out");
    }

    /** Reads the student form; returns null and redirects with an error when a field is wrong. */
    private Student readStudent(HttpServletRequest request, HttpServletResponse response, String page)
            throws IOException {
        String name = request.getParameter("name");
        String surname = request.getParameter("surname");
        try {
            int number = Integer.parseInt(request.getParameter("studentNumber").trim());
            double score = Double.parseDouble(request.getParameter("score").trim());
            if (number <= 0 || name == null || name.isBlank() || surname == null || surname.isBlank()
                    || score < 0 || score > 100) {
                throw new IllegalArgumentException();
            }
            return new Student(String.valueOf(number), name.trim(), surname.trim(), score);
        } catch (RuntimeException e) {
            redirect(response, page, "error",
                    "Enter a positive student number, a name, a surname and a score from 0 to 100");
            return null;
        }
    }

    private void addStudent(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Student s = readStudent(request, response, "addStudent.jsp");
        if (s == null) {
            return;
        }
        try (Connection connection = connect();
             PreparedStatement ps = connection.prepareStatement(
                     "INSERT INTO students (student_number, name, surname, score) VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, Integer.parseInt(s.getStudentNumber()));
            ps.setString(2, s.getName());
            ps.setString(3, s.getSurname());
            ps.setDouble(4, s.getScore());
            ps.executeUpdate();
            redirect(response, "dashboard.jsp", "message", "Student added");
        } catch (SQLException e) {
            redirect(response, "addStudent.jsp", "error",
                    "A student with number " + s.getStudentNumber() + " already exists");
        }
    }

    private void deleteStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException {
        int studentNumber;
        try {
            studentNumber = Integer.parseInt(request.getParameter("studentNumber"));
        } catch (RuntimeException e) {
            redirect(response, "dashboard.jsp", "error", "Unknown student");
            return;
        }
        try (Connection connection = connect();
             PreparedStatement ps = connection.prepareStatement(
                     "DELETE FROM students WHERE student_number = ?")) {
            ps.setInt(1, studentNumber);
            ps.executeUpdate();
        }
        response.sendRedirect("StudentManagementServlet?action=listStudents");
    }

    private void updateStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException {
        Student s = readStudent(request, response, "dashboard.jsp");
        if (s == null) {
            return;
        }
        try (Connection connection = connect();
             PreparedStatement ps = connection.prepareStatement(
                     "UPDATE students SET name = ?, surname = ?, score = ? WHERE student_number = ?")) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getSurname());
            ps.setDouble(3, s.getScore());
            ps.setInt(4, Integer.parseInt(s.getStudentNumber()));
            ps.executeUpdate();
        }
        response.sendRedirect("StudentManagementServlet?action=listStudents");
    }

    private void listStudents(HttpServletRequest request, HttpServletResponse response, boolean top10)
            throws ServletException, IOException, SQLException {
        String sql = top10
                ? "SELECT * FROM students ORDER BY score DESC LIMIT 10"
                : "SELECT * FROM students ORDER BY student_number";
        List<Student> students = new ArrayList<>();
        try (Connection connection = connect();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                students.add(new Student(rs.getString("student_number"), rs.getString("name"),
                        rs.getString("surname"), rs.getDouble("score")));
            }
        }
        request.setAttribute(top10 ? "topStudents" : "students", students);
        request.getRequestDispatcher(top10 ? "topStudents.jsp" : "students.jsp").forward(request, response);
    }
}
