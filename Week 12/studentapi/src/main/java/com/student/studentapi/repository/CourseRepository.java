package com.student.studentapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.student.studentapi.model.Course;

public interface CourseRepository extends JpaRepository<Course, String> {

    interface TopCourseView {
        String getCourseCode();
        String getCourseTitle();
        Integer getCreditUnits();
        Long getRegisteredCount();
    }

    interface CourseStudentRow {
        String getFirstName();
        String getLastName();
        String getEmail();
        String getLvl();
    }

    interface StudentCourseRow {
        String getCourseCode();
        String getCourseTitle();
        Integer getCreditUnits();
    }

    @Query(value = """
            SELECT c.course_code AS courseCode,
                   c.course_title AS courseTitle,
                   c.credit_units AS creditUnits,
                   COUNT(sc.course_code) AS registeredCount
            FROM courses c
            LEFT JOIN students_course sc ON sc.course_code = c.course_code
            GROUP BY c.course_code, c.course_title, c.credit_units
            ORDER BY registeredCount DESC, c.course_code ASC
            LIMIT 4
            """, nativeQuery = true)
    List<TopCourseView> findTop4PopularCourses();

    @Query(value = """
            SELECT s.first_name AS firstName,
                   s.last_name AS lastName,
                   s.email AS email,
                   s.lvl AS lvl
            FROM students_course sc
            JOIN students s ON s.student_id = sc.student_id
            WHERE sc.course_code = :courseCode
            ORDER BY s.last_name ASC, s.first_name ASC
            """, nativeQuery = true)
    List<CourseStudentRow> findStudentsByCourseCode(@Param("courseCode") String courseCode);

    @Query(value = """
            SELECT c.course_code AS courseCode,
                   c.course_title AS courseTitle,
                   c.credit_units AS creditUnits
            FROM students_course sc
            JOIN courses c ON c.course_code = sc.course_code
            WHERE sc.student_id = :studentId
            ORDER BY c.course_code ASC
            """, nativeQuery = true)
    List<StudentCourseRow> findCoursesByStudentId(@Param("studentId") Integer studentId);

    @Query(value = """
            SELECT COUNT(*)
            FROM students_course
            WHERE student_id = :studentId AND course_code = :courseCode
            """, nativeQuery = true)
    long countStudentCourseRegistration(@Param("studentId") Integer studentId,
                                      @Param("courseCode") String courseCode);

    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO students_course (student_id, course_code)
            VALUES (:studentId, :courseCode)
            """, nativeQuery = true)
    void registerStudentInCourse(@Param("studentId") Integer studentId,
                                 @Param("courseCode") String courseCode);

    @Modifying
    @Transactional
    @Query(value = """
            DELETE FROM students_course
            WHERE student_id = :studentId AND course_code = :courseCode
            """, nativeQuery = true)
    int unregisterStudentFromCourse(@Param("studentId") Integer studentId,
                                    @Param("courseCode") String courseCode);
}