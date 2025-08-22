package com.scm.smartcontactmanagementsystem.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "important_date_tbl")
@Getter
@Setter
public class ImportantDate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String birthday;
    private String anniversary;
    private String customDate;
    private String customDateLabel;

    @ManyToOne
    @JoinColumn(name = "contact_id")
    private Contact contact;
}
