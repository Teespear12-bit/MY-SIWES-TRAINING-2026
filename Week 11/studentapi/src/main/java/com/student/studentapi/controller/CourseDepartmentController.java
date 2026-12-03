package com.student.studentapi.controller;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.student.studentapi.model.Course;
import com.student.studentapi.model.Department;
import com.student.studentapi.repository.CourseRepository;
import com.student.studentapi.repository.DepartmentRepository;

import jakarta.validation.Valid;

// controller for department and course pages under /AETSS/studentMG
@Controller
@RequestMapping("/AETSS/studentMG")
public class CourseDepartmentController {

    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    // bring in the repos so we can talk to the db
    public CourseDepartmentController(
            DepartmentRepository departmentRepository,
            CourseRepository courseRepository) {
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    //DEPARTMENTS

    // show all departments
    @GetMapping("/departments")
    public String listDepartments(Model model) {
        model.addAttribute("departments", departmentRepository.findAll());
        return "departments";
    }

    // show one department and the students inside it
    @GetMapping("/departments/{id}")
    public String viewDepartmentDetails(@PathVariable("id") Integer id,
                                        Model model,
                                        RedirectAttributes redirectAttributes) {
        return departmentRepository.findById(id)
                .map(dept -> {
                    List<DepartmentRepository.DeptStudentRow> students =
                            departmentRepository.findStudentsByDepartmentId(id);
                    model.addAttribute("department", dept);
                    model.addAttribute("enrolledStudents", students);
                    model.addAttribute("studentCount", students.size());
                    return "departmentdetails";
                })
                // go back to list with error if id does not exist
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Department ID " + id + " was not found.");
                    return "redirect:/AETSS/studentMG/departments";
                });
    }

    // open add department form
    @GetMapping("/departments/add")
    public String showAddDepartmentForm(Model model) {
        if (!model.containsAttribute("department")) {
            model.addAttribute("department", new Department());
        }
        return "adddepartment";
    }

    // save new or edited department
    @PostMapping("/departments/save")
    public String saveDepartment(@Valid @ModelAttribute("department") Department department,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        // clean extra spaces before saving
        if (department.getDeptName() != null) {
            department.setDeptName(department.getDeptName().trim());
        }
        if (department.getFaculty() != null) {
            department.setFaculty(department.getFaculty().trim());
        }

        // if validation failed, send back to add or edit form
        if (result.hasErrors()) {
            return department.getDeptId() == null ? "adddepartment" : "editdepartment";
        }

        try {
            departmentRepository.save(department);
            redirectAttributes.addFlashAttribute("successMessage", "Department saved successfully!");
            return "redirect:/AETSS/studentMG/departments";
        } catch (DataIntegrityViolationException ex) {
            // catch duplicate name error from db
            result.rejectValue("deptName", "duplicate", "A department with that name already exists");
            return department.getDeptId() == null ? "adddepartment" : "editdepartment";
        }
    }

    // load department into edit form
    @GetMapping("/departments/edit/{id}")
    public String showEditDepartmentForm(@PathVariable("id") Integer id,
                                         Model model,
                                         RedirectAttributes redirectAttributes) {
        return departmentRepository.findById(id)
                .map(dept -> {
                    model.addAttribute("department", dept);
                    return "editdepartment";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Department ID " + id + " was not found.");
                    return "redirect:/AETSS/studentMG/departments";
                });
    }

    // delete department by id
    @GetMapping("/departments/delete/{id}")
    public String deleteDepartment(@PathVariable("id") Integer id,
                                   RedirectAttributes redirectAttributes) {
        try {
            departmentRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Department deleted successfully!");
        } catch (DataIntegrityViolationException ex) {
            // block delete if students or courses still link to it
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Cannot delete department #" + id + " because courses or students are still assigned to it."
            );
        }
        return "redirect:/AETSS/studentMG/departments";
    }

    //COURSES 

    // show all courses and departments for filtering/display
    @GetMapping("/courses")
    public String listCourses(Model model) {
        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("departments", departmentRepository.findAll());
        return "courses";
    }

    // show one course and students registered for it
    @GetMapping("/courses/{code}")
    public String viewCourseDetails(@PathVariable("code") String code,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        return courseRepository.findById(code)
                .map(course -> {
                    List<CourseRepository.CourseStudentRow> students =
                            courseRepository.findStudentsByCourseCode(code);
                    model.addAttribute("course", course);
                    model.addAttribute("registeredStudents", students);
                    model.addAttribute("studentCount", students.size());
                    return "coursedetails";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Course '" + code + "' was not found.");
                    return "redirect:/AETSS/studentMG/courses";
                });
    }

    // open add course form with department options
    @GetMapping("/courses/add")
    public String showAddCourseForm(Model model) {
        if (!model.containsAttribute("course")) {
            model.addAttribute("course", new Course());
        }
        model.addAttribute("departments", departmentRepository.findAll());
        return "addcourse";
    }

    // save new or edited course
    @PostMapping("/courses/save")
    public String saveCourse(@Valid @ModelAttribute("course") Course course,
                             BindingResult result,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        // clean course code and title
        if (course.getCourseCode() != null) {
            course.setCourseCode(course.getCourseCode().trim().toUpperCase());
        }
        if (course.getCourseTitle() != null) {
            course.setCourseTitle(course.getCourseTitle().trim());
        }

        // check if we are editing an existing course or adding a new one
        boolean isExistingCourse = course.getCourseCode() != null
                && !course.getCourseCode().isEmpty()
                && courseRepository.existsById(course.getCourseCode());
        String formView = isExistingCourse ? "editcourse" : "addcourse";

        // check that the chosen department actually exists
        Department managedDept = null;
        if (course.getDepartment() != null && course.getDepartment().getDeptId() != null) {
            managedDept = departmentRepository.findById(course.getDepartment().getDeptId()).orElse(null);
            if (managedDept == null) {
                result.rejectValue("department.deptId", "invalid", "Selected department does not exist");
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("departments", departmentRepository.findAll());
            return formView;
        }

        course.setDepartment(managedDept);

        try {
            courseRepository.save(course);
            redirectAttributes.addFlashAttribute("successMessage", "Course saved successfully!");
            return "redirect:/AETSS/studentMG/courses";
        } catch (DataIntegrityViolationException ex) {
            result.rejectValue("courseTitle", "duplicate", "A course with that code or title already exists");
            model.addAttribute("departments", departmentRepository.findAll());
            return formView;
        }
    }

    // load course into edit form
    @GetMapping("/courses/edit/{code}")
    public String showEditCourseForm(@PathVariable("code") String code,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        return courseRepository.findById(code)
                .map(course -> {
                    model.addAttribute("course", course);
                    model.addAttribute("departments", departmentRepository.findAll());
                    return "editcourse";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Course '" + code + "' was not found.");
                    return "redirect:/AETSS/studentMG/courses";
                });
    }

    // delete course by code
    @GetMapping("/courses/delete/{code}")
    public String deleteCourse(@PathVariable("code") String code,
                               RedirectAttributes redirectAttributes) {
        try {
            courseRepository.deleteById(code);
            redirectAttributes.addFlashAttribute("successMessage", "Course deleted successfully!");
        } catch (DataIntegrityViolationException ex) {
            // block delete if other records still reference this course
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Cannot delete course '" + code + "' because it is referenced by other records."
            );
        }
        return "redirect:/AETSS/studentMG/courses";
    }
}