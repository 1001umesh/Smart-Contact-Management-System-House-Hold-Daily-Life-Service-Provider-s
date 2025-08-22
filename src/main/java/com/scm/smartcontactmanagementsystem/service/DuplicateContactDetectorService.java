package com.scm.smartcontactmanagementsystem.service;

import com.scm.smartcontactmanagementsystem.model.Contact;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DuplicateContactDetectorService {

    private static final double JACCARD_THRESHOLD = 0.6;

    public boolean isDuplicate(Contact newContact, List<Contact> existingContacts) {
        for (Contact contact : existingContacts) {
            double score = jaccardSimilarity(newContact, contact);
            if (score >= JACCARD_THRESHOLD) {
                return true;
            }
        }
        return false;
    }

    private double jaccardSimilarity(Contact c1, Contact c2) {
        Set<String> set1 = extractAttributes(c1);
        Set<String> set2 = extractAttributes(c2);

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        if (union.isEmpty()) return 0.0;
        return (double) intersection.size() / union.size();
    }

    private Set<String> extractAttributes(Contact c) {
        Set<String> attributes = new HashSet<>();

        if (c.getName() != null) attributes.add(c.getName().toLowerCase());
        if (c.getPhoneNumber() != null) attributes.add(c.getPhoneNumber().toLowerCase());
        if (c.getEmail() != null) attributes.add(c.getEmail().toLowerCase());

        return attributes;
    }

}
