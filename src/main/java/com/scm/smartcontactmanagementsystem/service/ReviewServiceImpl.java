package com.scm.smartcontactmanagementsystem.service;

import com.scm.smartcontactmanagementsystem.model.Contact;
import com.scm.smartcontactmanagementsystem.model.Review;
import com.scm.smartcontactmanagementsystem.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service

public class ReviewServiceImpl implements ReviewService{
    @Autowired
    private ReviewRepository reviewRepository;
    @Override
    public void saveReview(Review review) {
        reviewRepository.save(review);

    }

    @Override
    public List<Review> getReviewsByContact(Contact contact) {
        return reviewRepository.findByContact(contact);

    }

    @Override
    public double getAverageRating(Contact contact) {
        List<Review> reviews = getReviewsByContact(contact);
        return reviews.stream()
                .mapToDouble(Review::getRating)
                .average()
                .orElse(0.0);
    }
}
