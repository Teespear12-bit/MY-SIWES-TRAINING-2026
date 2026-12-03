package com.student.studentapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @NotBlank(message = "Course code is required")
    @Size(max = 20, message = "Course code must be 20 characters or fewer")
    @Column(name = "course_code", length = 20)
    private String courseCode;

    @NotBlank(message = "Course title is required")
    @Size(max = 150, message = "Course title must be 150 characters or fewer")
    @Column(name = "course_title", nullable = false, unique = true)
    private String courseTitle;

    @NotNull(message = "Credit units are required")
    @Min(value = 1, message = "Credit units must be at least 1")
    @Max(value = 6, message = "Credit units cannot exceed 6")
    @Column(name = "credit_units", nullable = false)
    private Integer creditUnits;

    @NotNull(message = "Please select a department")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id")
    private Department department;

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public Integer getCreditUnits() {
        return creditUnits;
    }

    public void setCreditUnits(Integer creditUnits) {
        this.creditUnits = creditUnits;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }
}