package com.scm.smartcontactmanagementsystem.repository;

import com.scm.smartcontactmanagementsystem.model.Contact;
import com.scm.smartcontactmanagementsystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactRepository extends JpaRepository<Contact,Integer>{
   //List<Contact>findByUserId(int id);

   @Query("SELECT c FROM Contact c WHERE c.user.id = :userId")
   Contact findByUserId(@Param("userId") int userId);
   List<Contact> findByStatus(String status);

   @Query("SELECT c FROM Contact c " +
           "WHERE c.status = 'APPROVED' " +
           "AND (LOWER(c.serviceType) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%')))")
   List<Contact> searchApprovedContactsByServiceTypeOrName(@Param("query") String query);




}
