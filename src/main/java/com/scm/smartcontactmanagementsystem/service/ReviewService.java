package com.scm.smartcontactmanagementsystem.service;

import com.scm.smartcontactmanagementsystem.model.Contact;
import com.scm.smartcontactmanagementsystem.model.Review;

import java.util.List;

public interface ReviewService {
    void saveReview(Review review);

    List<Review> getReviewsByContact(Contact contact);

    double getAverageRating(Contact contact);


}
