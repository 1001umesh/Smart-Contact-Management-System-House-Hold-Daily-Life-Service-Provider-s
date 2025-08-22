package com.scm.smartcontactmanagementsystem.dto;

import com.scm.smartcontactmanagementsystem.model.Contact;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ContactRatingDTO {

    private Contact contact;
    private double averageRating;
    private double distance; // distance from user in km

    // Overloaded constructor (without distance, defaults to 0.0)
    public ContactRatingDTO(Contact contact, double averageRating) {
        this(contact, averageRating, 0.0);
    }
}
