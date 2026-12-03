package com.student.studentapi.controller;

import com.student.studentapi.dto.CreateStudentRequest;
import com.student.studentapi.dto.StudentResponse;
import com.student.studentapi.execption.DuplicateEmail;
import com.student.studentapi.execption.StudentNotFound;
import com.student.studentapi.model.Department;
import com.student.studentapi.repository.CourseRepository;
import com.student.studentapi.repository.DepartmentRepository;
import com.student.studentapi.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Handles browser page requests under /AETSS and returns Thymeleaf HTML views
@Controller
@RequestMapping("/AETSS")
public class StudentViewController {

    private final StudentService studentService;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    // Inject services and repositories needed by the view pages
    public StudentViewController(StudentService studentService,
                                 DepartmentRepository departmentRepository,
                                 CourseRepository courseRepository) {
        this.studentService = studentService;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    // Look up the department name from departmentId so pages show the name instead of only a number
    private String resolveDepartmentName(Integer departmentId) {
        if (departmentId == null) {
            return "Unassigned";
        }
        return departmentRepository.findById(departmentId)
                .map(Department::getDeptName)
                .orElse("Department #" + departmentId);
    }

    // Build a map of departmentId -> departmentName for table displays
    private Map<Integer, String> getDepartmentNameMap() {
        return departmentRepository.findAll().stream()
                .collect(Collectors.toMap(
                        Department::getDeptId,
                        Department::getDeptName,
                        (existing, replacement) -> existing
                ));
    }

    // Show the main landing page
    @GetMapping
    public String showHomePage() {
        return "home";
    }

    // Load counts, recent students, and top departments/courses for the dashboard
    @GetMapping("/dashboard")
    public String dashBoard(Model model) {
        model.addAttribute("totalStudents", studentService.getAllStudents().size());
        model.addAttribute("count100", studentService.countByLevel("100LVL"));
        model.addAttribute("count200", studentService.countByLevel("200LVL"));
        model.addAttribute("count300", studentService.countByLevel("300LVL"));
        model.addAttribute("count400", studentService.countByLevel("400LVL"));
        model.addAttribute("count500", studentService.countByLevel("500LVL"));
        model.addAttribute("students", studentService.getRecentStudents());
        model.addAttribute("topDepartments", departmentRepository.findTop4DepartmentsByEnrollment());
        model.addAttribute("topCourses", courseRepository.findTop4PopularCourses());
        return "Dashboard";
    }

    // Show the student management operations menu
    @GetMapping("/studentMG")
    public String showMenu() {
        return "operations";
    }

    // Show all students in a table with dynamic department names
    @GetMapping("/studentMG/students")
    public String listStudents(Model model) {
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("departmentNames", getDepartmentNameMap());
        return "viewstudents";
    }

    // Show the search form page
    @GetMapping("/studentMG/students/search-page")
    public String showSearchPage() {
        return "searchstudent";
    }

    // Search by ID, name, or department ID; go straight to details if only one match is found
    @GetMapping("/studentMG/students/search")
    public String searchStudent(@RequestParam(value = "query", required = false) String query,
                                @RequestParam(value = "id", required = false) String idFallback,
                                Model model,
                                RedirectAttributes redirectAttributes) {

        String searchText = (query != null && !query.trim().isEmpty()) ? query.trim() :
                (idFallback != null ? idFallback.trim() : null);

        if (searchText == null || searchText.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter a Student ID, Name, or Department ID.");
            return "redirect:/AETSS/studentMG/students/search-page";
        }

        List<StudentResponse> results = studentService.searchStudents(searchText);

        if (results.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "No student found matching: " + searchText);
            return "redirect:/AETSS/studentMG/students/search-page";
        }

        if (results.size() == 1) {
            return "redirect:/AETSS/studentMG/students/" + results.get(0).getId();
        }

        model.addAttribute("results", results);
        return "searchstudent";
    }

    // Show one student's details, department name, registered courses, and course count
    @GetMapping("/studentMG/students/{id}")
    public String viewStudentDetails(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        try {
            StudentResponse student = studentService.getStudentById(id);
            List<CourseRepository.StudentCourseRow> registeredCourses = courseRepository.findCoursesByStudentId(id);
            model.addAttribute("student", student);
            model.addAttribute("departmentName", resolveDepartmentName(student.getDepartmentId()));
            model.addAttribute("registeredCourses", registeredCourses);
            model.addAttribute("courseCount", registeredCourses.size());
            return "studentdetails";
        } catch (StudentNotFound ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "No student found with ID: " + id);
            return "redirect:/AETSS/studentMG/students/search-page";
        }
    }

    // Show the page that asks for a Student ID before editing
    @GetMapping("/studentMG/students/update-page")
    public String showUpdateLookupPage() {
        return "updatestudent";
    }

    // Redirect to the edit form for the entered Student ID
    @GetMapping("/studentMG/students/update-search")
    public String updateStudentRedirect(@RequestParam(value = "id", required = false) Integer id,
                                        RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter a valid Student ID.");
            return "redirect:/AETSS/studentMG/students/update-page";
        }
        return "redirect:/AETSS/studentMG/students/edit/" + id;
    }

    // Show the page that asks for a Student ID before deleting
    @GetMapping("/studentMG/students/delete-page")
    public String showDeleteLookupPage() {
        return "removestudent";
    }

    // Redirect to delete the entered Student ID
    @GetMapping("/studentMG/students/delete-search")
    public String deleteStudentRedirect(@RequestParam(value = "id", required = false) Integer id,
                                        RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter a valid Student ID.");
            return "redirect:/AETSS/studentMG/students/delete-page";
        }
        return "redirect:/AETSS/studentMG/students/delete/" + id;
    }

    // Step 1 for course registration: show the page asking for Student ID
    @GetMapping("/studentMG/students/register-course-page")
    public String showRegisterCourseLookupPage(Model model) {
        if (!model.containsAttribute("enteredId")) {
            model.addAttribute("enteredId", "");
        }
        return "registercourselookup";
    }

    // Check if the entered Student ID exists before opening the registration screen
    @GetMapping("/studentMG/students/register-course-search")
    public String registerCourseLookupRedirect(@RequestParam(value = "id", required = false) Integer id,
                                               RedirectAttributes redirectAttributes) {
        if (id == null || id <= 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter a valid positive Student ID.");
            redirectAttributes.addFlashAttribute("enteredId", id != null ? id : "");
            return "redirect:/AETSS/studentMG/students/register-course-page";
        }
        try {
            studentService.getStudentById(id);
            return "redirect:/AETSS/studentMG/students/" + id + "/register-course";
        } catch (StudentNotFound ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Student with ID " + id + " does not exist.");
            redirectAttributes.addFlashAttribute("enteredId", id);
            return "redirect:/AETSS/studentMG/students/register-course-page";
        }
    }

    // Step 2 for course registration: show student info, course dropdown, and current courses
    @GetMapping("/studentMG/students/{id}/register-course")
    public String showRegisterCoursePage(@PathVariable("id") Integer id,
                                         Model model,
                                         RedirectAttributes redirectAttributes) {
        if (id == null || id <= 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter a valid positive Student ID.");
            return "redirect:/AETSS/studentMG/students/register-course-page";
        }
        try {
            StudentResponse student = studentService.getStudentById(id);
            List<CourseRepository.StudentCourseRow> registeredCourses = courseRepository.findCoursesByStudentId(id);
            model.addAttribute("student", student);
            model.addAttribute("departmentName", resolveDepartmentName(student.getDepartmentId()));
            model.addAttribute("allCourses", courseRepository.findAll());
            model.addAttribute("registeredCourses", registeredCourses);
            model.addAttribute("courseCount", registeredCourses.size());
            return "registercourse";
        } catch (StudentNotFound ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Student with ID " + id + " does not exist.");
            redirectAttributes.addFlashAttribute("enteredId", id);
            return "redirect:/AETSS/studentMG/students/register-course-page";
        }
    }

    // Save a new student-course link into students_course after checking duplicates and validity
    @PostMapping("/studentMG/students/{id}/register-course")
    public String registerCourseForStudent(@PathVariable("id") Integer id,
                                           @RequestParam(value = "courseCode", required = false) String courseCode,
                                           RedirectAttributes redirectAttributes) {
        try {
            studentService.getStudentById(id);
        } catch (StudentNotFound ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Student with ID " + id + " does not exist.");
            redirectAttributes.addFlashAttribute("enteredId", id);
            return "redirect:/AETSS/studentMG/students/register-course-page";
        }

        String cleanCode = (courseCode != null) ? courseCode.trim().toUpperCase() : "";
        if (cleanCode.isEmpty() || !courseRepository.existsById(cleanCode)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid course.");
            return "redirect:/AETSS/studentMG/students/" + id + "/register-course";
        }

        if (courseRepository.countStudentCourseRegistration(id, cleanCode) > 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Student is already registered for " + cleanCode + ".");
            return "redirect:/AETSS/studentMG/students/" + id + "/register-course";
        }

        try {
            courseRepository.registerStudentInCourse(id, cleanCode);
            redirectAttributes.addFlashAttribute("successMessage", "Registered " + cleanCode + " successfully!");
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not register " + cleanCode + " due to a database constraint.");
        }

        return "redirect:/AETSS/studentMG/students/" + id + "/register-course";
    }

    // Remove a registered course for the student from students_course
    @PostMapping("/studentMG/students/{id}/unregister-course")
    public String unregisterCourseForStudent(@PathVariable("id") Integer id,
                                             @RequestParam(value = "courseCode", required = false) String courseCode,
                                             RedirectAttributes redirectAttributes) {
        try {
            studentService.getStudentById(id);
        } catch (StudentNotFound ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Student with ID " + id + " does not exist.");
            redirectAttributes.addFlashAttribute("enteredId", id);
            return "redirect:/AETSS/studentMG/students/register-course-page";
        }

        String cleanCode = (courseCode != null) ? courseCode.trim().toUpperCase() : "";
        int deleted = courseRepository.unregisterStudentFromCourse(id, cleanCode);
        if (deleted > 0) {
            redirectAttributes.addFlashAttribute("successMessage", "Removed " + cleanCode + " from student's courses.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Course registration not found.");
        }
        return "redirect:/AETSS/studentMG/students/" + id + "/register-course";
    }

    // Show the form to add a new student
    @GetMapping("/studentMG/students/new")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("student")) {
            model.addAttribute("student", new CreateStudentRequest());
        }
        model.addAttribute("departments", departmentRepository.findAll());
        return "addstudents";
    }

    // Validate and save a new student record
    @PostMapping("/studentMG/students/new")
    public String createStudent(@Valid @ModelAttribute("student") CreateStudentRequest request,
                                BindingResult result,
                                RedirectAttributes redirectAttributes,
                                Model model) {

        if (result.hasErrors()) {
            model.addAttribute("departments", departmentRepository.findAll());
            return "addstudents";
        }

        try {
            studentService.createStudent(request);
            redirectAttributes.addFlashAttribute("successMessage", "Student created successfully!");
            return "redirect:/AETSS/studentMG/students/new";
        } catch (DuplicateEmail ex) {
            result.rejectValue("email", "duplicate", "A student with this email already exists");
            model.addAttribute("departments", departmentRepository.findAll());
            return "addstudents";
        } catch (DataIntegrityViolationException ex) {
            result.rejectValue("departmentId", "missing", "That department does not exist");
            model.addAttribute("departments", departmentRepository.findAll());
            return "addstudents";
        }
    }

    // Load an existing student and all departments into the edit form
    @GetMapping("/studentMG/students/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        try {
            StudentResponse student = studentService.getStudentById(id);

            CreateStudentRequest request = new CreateStudentRequest();
            request.setFirstName(student.getFirstName());
            request.setLastName(student.getLastName());
            request.setEmail(student.getEmail());
            request.setLevel(student.getLevel());
            request.setDepartmentId(student.getDepartmentId());

            model.addAttribute("student", request);
            model.addAttribute("studentId", id);
            model.addAttribute("departments", departmentRepository.findAll());
            return "editstudentsdet";
        } catch (StudentNotFound ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot edit: Student with ID " + id + " does not exist.");
            return "redirect:/AETSS/studentMG/students/update-page";
        }
    }

    // Validate and save changes to an existing student
    @PostMapping("/studentMG/students/edit/{id}")
    public String updateStudent(@PathVariable Integer id,
                                @Valid @ModelAttribute("student") CreateStudentRequest request,
                                BindingResult result,
                                RedirectAttributes redirectAttributes,
                                Model model) {

        if (result.hasErrors()) {
            model.addAttribute("studentId", id);
            model.addAttribute("departments", departmentRepository.findAll());
            return "editstudentsdet";
        }

        try {
            studentService.updateStudent(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Student updated successfully!");
            return "redirect:/AETSS/studentMG/students/edit/" + id;
        } catch (DuplicateEmail ex) {
            result.rejectValue("email", "duplicate", "Email already in use by another student");
            model.addAttribute("studentId", id);
            model.addAttribute("departments", departmentRepository.findAll());
            return "editstudentsdet";
        } catch (DataIntegrityViolationException ex) {
            result.rejectValue("departmentId", "missing", "That department does not exist");
            model.addAttribute("studentId", id);
            model.addAttribute("departments", departmentRepository.findAll());
            return "editstudentsdet";
        }
    }

    // Delete a student by ID and return to the student list or delete lookup page
    @GetMapping("/studentMG/students/delete/{id}")
    public String deleteStudent(@PathVariable Integer id,
                                @RequestParam(value = "from", required = false) String from,
                                RedirectAttributes redirectAttributes) {
        try {
            studentService.deleteStudent(id);
            redirectAttributes.addFlashAttribute("successMessage", "Student has been removed successfully!");
        } catch (StudentNotFound ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Student with ID " + id + " does not exist.");
        }

        if ("list".equals(from)) {
            return "redirect:/AETSS/studentMG/students";
        }
        return "redirect:/AETSS/studentMG/students/delete-page";
    }
}