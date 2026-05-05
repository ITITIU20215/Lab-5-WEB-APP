package controller;

import dao.StudentDAO;
import model.Student;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;

@WebServlet("/student")
public class StudentController extends HttpServlet {

    private StudentDAO studentDAO;

    @Override
    public void init() {
        studentDAO = new StudentDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "list":
                listStudents(request, response);
                break;
            case "new":
                showNewForm(request, response);
                break;
            case "edit":
                showEditForm(request, response);
                break;
            case "delete":
                deleteStudent(request, response);
                break;
            case "search":
                searchStudents(request, response);
                break;
            case "sort":
                sortStudents(request, response);
                break;
            case "filter":
                filterStudents(request, response);
                break;
            default:
                listStudents(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        switch (action) {
            case "insert":
                insertStudent(request, response);
                break;
            case "update":
                updateStudent(request, response);
                break;
            default:
                listStudents(request, response);
        }
    }

    private void listStudents(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int recordsPerPage = 10;

        String pageParam = request.getParameter("page");
        int currentPage = (pageParam != null) ? Integer.parseInt(pageParam) : 1;

        int totalRecords = studentDAO.getTotalStudents();
        int totalPages   = (int) Math.ceil((double) totalRecords / recordsPerPage);
        if (totalPages < 1) totalPages = 1;

        // Clamp page bounds
        if (currentPage < 1) currentPage = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int offset = (currentPage - 1) * recordsPerPage;
        List<Student> students = studentDAO.getStudentsPaginated(offset, recordsPerPage);

        // Window of 5 page numbers around current
        int startPage = Math.max(1, currentPage - 2);
        int endPage   = Math.min(totalPages, currentPage + 2);
        if (endPage - startPage < 4) {
            if (startPage == 1) endPage   = Math.min(totalPages, startPage + 4);
            else                startPage = Math.max(1, endPage - 4);
        }

        // Record range for display
        int recordStart = totalRecords == 0 ? 0 : offset + 1;
        int recordEnd   = Math.min(offset + recordsPerPage, totalRecords);

        request.setAttribute("studentList",  students);
        request.setAttribute("currentPage",  currentPage);
        request.setAttribute("totalPages",   totalPages);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("recordStart",  recordStart);
        request.setAttribute("recordEnd",    recordEnd);
        request.setAttribute("startPage",    startPage);
        request.setAttribute("endPage",      endPage);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/views/student-list.jsp");
        dispatcher.forward(request, response);
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/views/student-form.jsp");
        dispatcher.forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        Student student = studentDAO.getStudentById(id);
        request.setAttribute("student", student);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/views/student-form.jsp");
        dispatcher.forward(request, response);
    }

    private void insertStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String studentCode = request.getParameter("studentCode");
        String fullName    = request.getParameter("fullName");
        String email       = request.getParameter("email");
        String major       = request.getParameter("major");

        Student student = new Student(studentCode, fullName, email, major, new Timestamp(System.currentTimeMillis()));

        if (!validateStudent(student, request)) {
            request.setAttribute("student", student);
            RequestDispatcher dispatcher = request.getRequestDispatcher("/views/student-form.jsp");
            dispatcher.forward(request, response);
            return;
        }

        boolean success = studentDAO.addStudent(student);
        String msg = success ? "message=Student+added+successfully" : "error=Failed+to+add+student";
        response.sendRedirect(request.getContextPath() + "/student?action=list&" + msg);
    }

    private void updateStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id             = Integer.parseInt(request.getParameter("id"));
        String studentCode = request.getParameter("studentCode");
        String fullName    = request.getParameter("fullName");
        String email       = request.getParameter("email");
        String major       = request.getParameter("major");

        Student student = new Student(studentCode, fullName, email, major, null);
        student.setId(id);

        if (!validateStudent(student, request)) {
            request.setAttribute("student", student);
            RequestDispatcher dispatcher = request.getRequestDispatcher("/views/student-form.jsp");
            dispatcher.forward(request, response);
            return;
        }

        boolean success = studentDAO.updateStudent(student);
        String msg = success ? "message=Student+updated+successfully" : "error=Failed+to+update+student";
        response.sendRedirect(request.getContextPath() + "/student?action=list&" + msg);
    }

    private boolean validateStudent(Student student, HttpServletRequest request) {
        boolean isValid = true;

        // Validate student code
        String code = student.getStudentCode();
        if (code == null || code.trim().isEmpty()) {
            request.setAttribute("errorCode", "Student code is required");
            isValid = false;
        } else if (!code.matches("[A-Z]{2}[0-9]{3,}")) {
            request.setAttribute("errorCode", "Invalid format. Use 2 letters + 3+ digits (e.g., SV001)");
            isValid = false;
        }

        // Validate full name
        String name = student.getFullName();
        if (name == null || name.trim().isEmpty()) {
            request.setAttribute("errorName", "Full name is required");
            isValid = false;
        } else if (name.trim().length() < 2) {
            request.setAttribute("errorName", "Full name must be at least 2 characters");
            isValid = false;
        }

        // Validate email (only if provided)
        String email = student.getEmail();
        if (email != null && !email.trim().isEmpty()) {
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                request.setAttribute("errorEmail", "Invalid email format");
                isValid = false;
            }
        }

        // Validate major
        String major = student.getMajor();
        if (major == null || major.trim().isEmpty()) {
            request.setAttribute("errorMajor", "Major is required");
            isValid = false;
        }

        return isValid;
    }

    private void deleteStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        boolean success = studentDAO.deleteStudent(id);
        String msg = success ? "message=Student+deleted+successfully" : "error=Failed+to+delete+student";
        response.sendRedirect(request.getContextPath() + "/student?action=list&" + msg);
    }

    private void sortStudents(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String sortBy        = request.getParameter("sortBy");
        String order         = request.getParameter("order");
        String selectedMajor = request.getParameter("selectedMajor");

        List<Student> students = studentDAO.getStudentsFiltered(selectedMajor, sortBy, order);

        request.setAttribute("studentList", students);
        request.setAttribute("sortBy", sortBy);
        request.setAttribute("order", order);
        request.setAttribute("selectedMajor", selectedMajor);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/views/student-list.jsp");
        dispatcher.forward(request, response);
    }

    private void filterStudents(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String selectedMajor = request.getParameter("major");
        String sortBy        = request.getParameter("sortBy");
        String order         = request.getParameter("order");

        List<Student> students = studentDAO.getStudentsFiltered(selectedMajor, sortBy, order);

        request.setAttribute("studentList", students);
        request.setAttribute("selectedMajor", selectedMajor);
        request.setAttribute("sortBy", sortBy != null ? sortBy : "id");
        request.setAttribute("order", order != null ? order : "asc");
        RequestDispatcher dispatcher = request.getRequestDispatcher("/views/student-list.jsp");
        dispatcher.forward(request, response);
    }

    private void searchStudents(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("keyword");
        List<Student> students;

        if (keyword == null || keyword.trim().isEmpty()) {
            students = studentDAO.getAllStudents();
            keyword = "";
        } else {
            students = studentDAO.searchStudents(keyword.trim());
        }

        request.setAttribute("studentList", students);
        request.setAttribute("keyword", keyword);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/views/student-list.jsp");
        dispatcher.forward(request, response);
    }
}
