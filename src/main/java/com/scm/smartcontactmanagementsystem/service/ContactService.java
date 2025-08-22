package com.scm.smartcontactmanagementsystem.service;

import com.scm.smartcontactmanagementsystem.dto.ContactRatingDTO;
import com.scm.smartcontactmanagementsystem.model.Contact;
import com.scm.smartcontactmanagementsystem.model.User;

import java.util.List;

public interface ContactService {
    void addContact(Contact c);
    void deleteContact(int id);
    void updateContact(Contact c);
    Contact getContactById(int id);
    List<Contact> searchContact(int id,String name,String email,String phoneNumber);
    List<Contact> getAllContact();
   // List<Contact> getByUserId(int id);
    List<ContactRatingDTO> getAllContactsSortedByRating();
    List<Contact> getContactsByServiceTypeSortedByRating(String serviceType);
    Contact findByUserId(int id);
    List<Contact> getContactsByStatus(String status);
    void approveContact(int id);
    void rejectContact(int id);
    Contact updateContactStatus(int id, String status);
    List<Contact> searchAndRecommend(String query, Double userLat, Double userLon);





}
