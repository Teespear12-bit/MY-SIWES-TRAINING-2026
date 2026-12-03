package com.student.studentapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.student.studentapi.model.Department;

public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    interface TopDepartmentView {
        Integer getDeptId();
        String getDeptName();
        String getFaculty();
        Long getStudentCount();
    }

    interface DeptStudentRow {
        String getFirstName();
        String getLastName();
        String getEmail();
        String getLvl();
        Integer getDepartmentId();
    }

    @Query(value = """
            SELECT d.department_id AS deptId,
                   d.department AS deptName,
                   d.faculty AS faculty,
                   COUNT(s.department_id) AS studentCount
            FROM departments d
            LEFT JOIN students s ON s.department_id = d.department_id
            GROUP BY d.department_id, d.department, d.faculty
            ORDER BY studentCount DESC, d.department ASC
            LIMIT 4
            """, nativeQuery = true)
    List<TopDepartmentView> findTop4DepartmentsByEnrollment();

    @Query(value = """
            SELECT s.first_name AS firstName,
                   s.last_name AS lastName,
                   s.email AS email,
                   s.lvl AS lvl,
                   s.department_id AS departmentId
            FROM students s
            WHERE s.department_id = :deptId
            ORDER BY s.last_name ASC, s.first_name ASC
            """, nativeQuery = true)
    List<DeptStudentRow> findStudentsByDepartmentId(@Param("deptId") Integer deptId);
}