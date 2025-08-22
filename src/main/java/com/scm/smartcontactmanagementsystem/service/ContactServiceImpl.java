package com.scm.smartcontactmanagementsystem.service;

import com.scm.smartcontactmanagementsystem.dto.ContactRatingDTO;
import com.scm.smartcontactmanagementsystem.model.Address;
import com.scm.smartcontactmanagementsystem.model.Contact;
import com.scm.smartcontactmanagementsystem.repository.ContactRepository;
import com.scm.smartcontactmanagementsystem.repository.ReviewRepository;
import com.scm.smartcontactmanagementsystem.util.CalculateDistance;
import com.scm.smartcontactmanagementsystem.util.CosineSimilarityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Collections;
import java.util.*;
@Service
public class ContactServiceImpl implements  ContactService{
    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ContactRepository contactRepo;
    @Autowired
    private CalculateDistance calculateDistance;

    @Override
    public void addContact(Contact c) {
        contactRepo.save(c);

    }

    @Override
    public void deleteContact(int id) {
       contactRepo.deleteById(id);

    }

    @Override
    public void updateContact(Contact c) {
        contactRepo.save(c);

    }

    @Override
    public Contact getContactById(int id) {
        return contactRepo.findById(id).orElse(null);
    }


    @Override
    public List<Contact> searchContact(int id, String name, String email, String phoneNumber) {
        return List.of();
    }

    @Override
    public List<Contact> getAllContact() {
        return contactRepo.findByStatus("APPROVED");
    }

//    @Override
//    public List<Contact> getByUserId(int id) {
//        return contactRepo.findByUserId(id);
//    }

//    @Override
//    public List<ContactRatingDTO> getAllContactsSortedByRating() {
//        List<Object[]> ratedContacts = reviewRepository.findContactsByAverageRatingDesc();
//
//        List<ContactRatingDTO> sortedContacts = new ArrayList<>();
//
//        Set<Integer> ratedContactIds = new HashSet<>();
//
//        for (Object[] obj : ratedContacts) {
//            Integer contactId = (Integer) obj[0];
//            Double avgRating = (Double) obj[1];
//
//            Contact contact = contactRepo.findById(contactId).orElse(null);
//            if (contact != null) {
//                sortedContacts.add(new ContactRatingDTO(contact, avgRating));
//                ratedContactIds.add(contactId);
//            }
//        }
//
//        // Add remaining unrated contacts at the end
//        List<Contact> allContacts = contactRepo.findAll();
//        for (Contact c : allContacts) {
//            if (!ratedContactIds.contains((int) c.getId())) {
//                sortedContacts.add(new ContactRatingDTO(c, 0.0)); // 0.0 rating
//            }
//        }
//
//        return sortedContacts;
//
//    }

    @Override
    public List<ContactRatingDTO> getAllContactsSortedByRating() {
        List<Object[]> ratedContacts = reviewRepository.findContactsByAverageRatingDesc();

        List<ContactRatingDTO> sortedContacts = new ArrayList<>();
        Set<Integer> ratedContactIds = new HashSet<>();

        for (Object[] obj : ratedContacts) {
            Integer contactId = (Integer) obj[0];
            Double avgRating = (Double) obj[1];

            Contact contact = contactRepo.findById(contactId).orElse(null);
            if (contact != null && "APPROVED".equalsIgnoreCase(contact.getStatus())) {   // ✅ filter
                sortedContacts.add(new ContactRatingDTO(contact, avgRating));
                ratedContactIds.add(contactId);
            }
        }

        // Add remaining unrated but approved contacts at the end
        List<Contact> allContacts = contactRepo.findByStatus("APPROVED");
        for (Contact c : allContacts) {
            if (!ratedContactIds.contains(c.getId())) {
                sortedContacts.add(new ContactRatingDTO(c, 0.0));
            }
        }

        return sortedContacts;
    }


    @Override
    public List<Contact> getContactsByServiceTypeSortedByRating(String serviceType) {
        List<Object[]> results = reviewRepository.findContactIdsByServiceTypeOrderByAverageRatingDesc(serviceType);

        // Convert IDs safely to Integer (because Contact.id is int)
        List<Integer> contactIds = results.stream()
                .map(row -> {
                    Object idObj = row[0];
                    if (idObj instanceof Integer) {
                        return (Integer) idObj;
                    } else if (idObj instanceof Long) {
                        return ((Long) idObj).intValue();
                    } else if (idObj instanceof Number) {
                        return ((Number) idObj).intValue();
                    } else {
                        throw new IllegalArgumentException("Unexpected ID type: " + idObj.getClass());
                    }
                })
                .collect(Collectors.toList());

        if (contactIds.isEmpty()) {
            return Collections.emptyList();
        }

        // Use correct variable name for list of IDs
        List<Contact> contacts = contactRepo.findAllById(contactIds);

        // Map contacts by their ID
        Map<Integer, Contact> contactMap = contacts.stream()
                .collect(Collectors.toMap(Contact::getId, Function.identity()));

        List<Contact> sortedContacts = contactIds.stream()
                .map(contactMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return sortedContacts;
    }

    @Override
    public Contact findByUserId(int id) {
        return contactRepo.findByUserId(id);
    }

    @Override
    public List<Contact> getContactsByStatus(String status) {
        return contactRepo.findByStatus(status);
    }

    @Override
    public void approveContact(int id) {
        Contact contact = contactRepo.findById(id).orElse(null);
        if (contact != null) {
            contact.setStatus("APPROVED");
            contactRepo.save(contact);
        }

    }

    @Override
    public void rejectContact(int id) {
        Contact contact = contactRepo.findById(id).orElse(null);
        if (contact != null) {
            contact.setStatus("REJECTED");
            contactRepo.save(contact);
        }
    }

    @Override
    public Contact updateContactStatus(int id, String status) {
        Contact contact = contactRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact not found"));

        contact.setStatus(status); // status can be "APPROVED" or "REJECTED"
        return contactRepo.save(contact);
    }

    @Override
    public List<Contact> searchAndRecommend(String query, Double userLat, Double userLon) {
        // 1. Fetch approved contacts matching query
        List<Contact> contacts = contactRepo.searchApprovedContactsByServiceTypeOrName(query);

        // 2. Create a user “dummy” contact vector based on search location
        Contact userDummy = new Contact();
        userDummy.setServiceType(query); // user wants this service
        if (userLat != null && userLon != null) {
            Address dummyAddress = new Address();
            dummyAddress.setLatitude(userLat);
            dummyAddress.setLongitude(userLon);
            userDummy.setAddress(dummyAddress);
        }
        userDummy.setReviews(List.of()); // assume max rating for weighting
        double[] userVector = CosineSimilarityUtil.getFeatureVector(userDummy);

        // 3. Compute similarity for each contact
        contacts.forEach(c -> {
            double[] contactVector = CosineSimilarityUtil.getFeatureVector(c);
            double sim = CosineSimilarityUtil.similarity(userVector, contactVector);
            c.setDistanceFromUser(sim); // reuse transient field to store similarity
        });

        // 4. Sort descending by similarity (higher = more recommended)
        contacts.sort((c1, c2) -> Double.compare(c2.getDistanceFromUser(), c1.getDistanceFromUser()));

        return contacts;
    }


}




