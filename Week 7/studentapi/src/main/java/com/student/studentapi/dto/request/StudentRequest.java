package com.student.studentapi.dto.request;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentRequest {
 
    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "email")
    private String email;

    @Column(name = "lvl")
    private String level;

    @Column(name = "department_id")
    private Integer departmentId;

}
