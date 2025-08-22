package com.scm.smartcontactmanagementsystem.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "relationship_tbl")
@Getter
@Setter
public class Relationship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String relationship;
    private String customRelationship;
    private String groupType;
    private String customGroup;

    @OneToOne
    @JoinColumn(name = "contact_id")
    private Contact contact;
}
