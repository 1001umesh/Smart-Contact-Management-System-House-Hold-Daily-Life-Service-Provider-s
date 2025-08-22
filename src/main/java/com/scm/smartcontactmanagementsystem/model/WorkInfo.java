package com.scm.smartcontactmanagementsystem.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "work_info_tbl")
@Getter
@Setter
public class WorkInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String jobTitle;
    private String jobPosition;
    private String salary;
    private String department;
    private String company;

    @OneToOne
    @JoinColumn(name = "contact_id")
    private Contact contact;
}
