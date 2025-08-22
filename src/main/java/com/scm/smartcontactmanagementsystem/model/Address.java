package com.scm.smartcontactmanagementsystem.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "address_tbl")
@Getter
@Setter
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String street;
    private String city;
    private String state;
    private String postcode;
    private String country;
    private Double latitude;
    private Double longitude;

    @OneToOne
    @JoinColumn(name = "contact_id")
    private Contact contact;
}
