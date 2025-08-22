package com.scm.smartcontactmanagementsystem.repository;

import com.scm.smartcontactmanagementsystem.model.Contact;
import com.scm.smartcontactmanagementsystem.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface ReviewRepository extends JpaRepository<Review,Long> {
    List<Review> findByContact(Contact contact);

    @Query("SELECT r.contact.id, AVG(r.rating) FROM Review r GROUP BY r.contact.id ORDER BY AVG(r.rating) DESC")
    List<Object[]> findContactsByAverageRatingDesc();

    @Query("SELECT r.contact.id, AVG(r.rating) FROM Review r WHERE r.contact.serviceType = :serviceType GROUP BY r.contact.id ORDER BY AVG(r.rating) DESC")
    List<Object[]> findContactIdsByServiceTypeOrderByAverageRatingDesc(@Param("serviceType") String serviceType);

}
