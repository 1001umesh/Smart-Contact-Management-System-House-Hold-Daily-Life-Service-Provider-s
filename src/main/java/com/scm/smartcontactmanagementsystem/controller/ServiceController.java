//package com.scm.smartcontactmanagementsystem.controller;
//
//import com.scm.smartcontactmanagementsystem.model.Contact;
//import com.scm.smartcontactmanagementsystem.model.Review;
//import com.scm.smartcontactmanagementsystem.model.User;
//import com.scm.smartcontactmanagementsystem.service.ContactService;
//import com.scm.smartcontactmanagementsystem.service.ReviewService;
//import com.scm.smartcontactmanagementsystem.service.UserService;
//import jakarta.servlet.http.HttpSession;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.File;
//import java.io.IOException;
//import java.util.List;
//
//@Controller
//@RequestMapping("/service-provider")
//public class ServiceController {
//    @Autowired
//    private ContactService contactService;
//
//    @Autowired
//    private ReviewService reviewService;
//
//    @Autowired
//    private UserService userService;
//
//    // Show registration form
//    @GetMapping("/register")
//    public String getServiceRegister(Model model){
//        model.addAttribute("contact", new Contact());
//        return "AddContactForm";
//    }
//
//    // Handle registration form submission
//    @PostMapping("/register")
//    public String postContact(@ModelAttribute Contact contact,
//                              @RequestParam("imageFile") MultipartFile imageFile,
//                              @RequestParam("password") String password,
//                              @RequestParam("certificate") MultipartFile certificate,
//                              HttpSession session,
//                              Model model) {
//
//        // Create a new User for the Service Provider
//        User spUser = new User();
//        spUser.setUsername(contact.getEmail());
//        spUser.setEmail(contact.getEmail());
//        spUser.setPassword(password);  // no encoding needed
//        spUser.setRole("SERVICE_PROVIDER");
//        userService.saveUser(spUser);
//
//        // Link Contact to this User
//        contact.setUser(spUser);
//
//        // Handle image upload
//        if (!imageFile.isEmpty()) {
//            try {
//                String basePath = System.getProperty("user.dir");
//                File uploadDir = new File(basePath + "/uploads/contactImages");
//                if (!uploadDir.exists()) uploadDir.mkdirs();
//
//                String fileName = System.currentTimeMillis() + "-" + imageFile.getOriginalFilename();
//                File savedFile = new File(uploadDir, fileName);
//                imageFile.transferTo(savedFile);
//
//                contact.setUrl("/contactImages/" + fileName);
//
//            } catch (IOException e) {
//                e.printStackTrace();
//                model.addAttribute("error", "Failed to upload image.");
//                return "AddContactForm";
//            }
//        }
//
//        // Set parent reference in Address
//        if (contact.getAddress() != null) {
//            contact.getAddress().setContact(contact);
//        }
//
//        // Save Contact
//        contact.setStatus("Pending");
//        contactService.addContact(contact);
//
//        // Store user in session
//        session.setAttribute("activeuser", spUser);
//
//        return "redirect:/service-provider/pending";
//    }
//
//    // Dashboard: show service provider details and reviews
//    @GetMapping("/dashboard")
//    public String dashboard(HttpSession session, Model model) {
//        User loggedInUser = (User) session.getAttribute("activeuser");
//        if (loggedInUser == null) {
//            return "redirect:/userPage/login";
//        }
//
//        // Get the Contact linked to this service provider
//        Contact contact = contactService.findByUserId(loggedInUser.getId());
//
//        // Get Reviews for this contact
//        List<Review> reviews = reviewService.getReviewsByContact(contact);
//
//        model.addAttribute("contact", contact);
//        model.addAttribute("feedbacks", reviews); // rename here
//        double ratingScore = reviewService.getAverageRating(contact);
//        model.addAttribute("ratingScore", ratingScore);
//
//        return "ServiceProviderDashboard";
//    }
//
//    @GetMapping("/pending")
//    public String getPendingPage(){
//        return "PendingPage";
//    }
//
//
//
//
//}
package com.scm.smartcontactmanagementsystem.controller;

import com.scm.smartcontactmanagementsystem.model.Contact;
import com.scm.smartcontactmanagementsystem.model.Review;
import com.scm.smartcontactmanagementsystem.model.User;
import com.scm.smartcontactmanagementsystem.service.ContactService;
import com.scm.smartcontactmanagementsystem.service.ReviewService;
import com.scm.smartcontactmanagementsystem.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/service-provider")
public class ServiceController {

    @Autowired
    private ContactService contactService;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private UserService userService;

    // Show registration form
    @GetMapping("/register")
    public String getServiceRegister(Model model){
        model.addAttribute("contact", new Contact());
        return "AddContactForm";
    }

    // Handle registration form submission
    @PostMapping("/register")
    public String postContact(@ModelAttribute Contact contact,
                              @RequestParam("imageFile") MultipartFile imageFile,
                              @RequestParam("certificate") MultipartFile certificate,
                              @RequestParam("password") String password,
                              HttpSession session,
                              Model model) {

        try {

            User spUser = new User();
            spUser.setUsername(contact.getEmail());
            spUser.setEmail(contact.getEmail());
            spUser.setPassword(password);  // no encoding for now
            spUser.setRole("SERVICE_PROVIDER");
            userService.saveUser(spUser);

            contact.setUser(spUser);

            if (!imageFile.isEmpty()) {
                String basePath = System.getProperty("user.dir");
                File imageDir = new File(basePath + "/uploads/contactImages");
                if (!imageDir.exists()) imageDir.mkdirs();

                String imageFileName = System.currentTimeMillis() + "-" + imageFile.getOriginalFilename();
                File savedImage = new File(imageDir, imageFileName);
                imageFile.transferTo(savedImage);

                contact.setUrl("/contactImages/" + imageFileName);
            }

            if (!certificate.isEmpty()) {
                String basePath = System.getProperty("user.dir");
                File certDir = new File(basePath + "/uploads/contactDocuments");
                if (!certDir.exists()) certDir.mkdirs();

                String certFileName = System.currentTimeMillis() + "-" + certificate.getOriginalFilename();
                File savedCert = new File(certDir, certFileName);
                certificate.transferTo(savedCert);

                contact.setDocument("/contactDocuments/" + certFileName);
            }

            if (contact.getAddress() != null) {
                contact.getAddress().setContact(contact);
            }

            contact.setStatus("Pending");
            contactService.addContact(contact);

            session.setAttribute("activeuser", spUser);

        } catch (IOException e) {
            e.printStackTrace();
            model.addAttribute("error", "Failed to upload files. Please try again.");
            return "AddContactForm";
        }

        return "redirect:/service-provider/pending";
    }

    // Dashboard: show service provider details and reviews
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("activeuser");
        if (loggedInUser == null) {
            return "redirect:/userPage/login";
        }

        // Get the Contact linked to this service provider
        Contact contact = contactService.findByUserId(loggedInUser.getId());

        // Get Reviews for this contact
        List<Review> reviews = reviewService.getReviewsByContact(contact);

        model.addAttribute("contact", contact);
        model.addAttribute("feedbacks", reviews); // rename here
        double ratingScore = reviewService.getAverageRating(contact);
        model.addAttribute("ratingScore", ratingScore);

        return "ServiceProviderDashboard";
    }

    @GetMapping("/pending")
    public String getPendingPage(){
        return "PendingPage";
    }

    // ================= DELETE =====================
    @GetMapping("/delete")
    public String deleteContact(@RequestParam("id") int id, HttpSession session) {
        User user = (User) session.getAttribute("activeuser");
        if (user == null || !"SERVICE_PROVIDER".equals(user.getRole())) {
            return "redirect:/userPage/login";
        }

        contactService.deleteContact(id);
        return "redirect:/service-provider/dashboard";
    }

    // ================= UPDATE (FORM) =====================
    @GetMapping("/update")
    public String updateContactForm(@RequestParam("id") int id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("activeuser");
        if (user == null) {
            return "redirect:/userPage/login";
        }

        Contact contact = contactService.getContactById(id);
        if (contact == null || contact.getUser().getId() != user.getId()) {
            return "redirect:/service-provider/dashboard";
        }

        model.addAttribute("contactForm", contact);
        return "UpdateContact";  // Thymeleaf template for updating
    }

    // ================= UPDATE (POST) =====================
    @PostMapping("/update")
    public String postUpdateContact(@ModelAttribute("contactForm") Contact contact,
                                    @RequestParam("imageFile") MultipartFile imageFile,
                                    @RequestParam(value = "certificate", required = false) MultipartFile certificate,
                                    HttpSession session) {
        User user = (User) session.getAttribute("activeuser");
        if (user == null) {
            return "redirect:/userPage/login";
        }

        contact.setUser(user);

        // Handle profile image update
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String basePath = System.getProperty("user.dir");
                File uploadDir = new File(basePath + "/uploads/contactImages");
                if (!uploadDir.exists()) uploadDir.mkdirs();

                String fileName = System.currentTimeMillis() + "-" + imageFile.getOriginalFilename();
                File savedFile = new File(uploadDir, fileName);
                imageFile.transferTo(savedFile);

                contact.setUrl("/contactImages/" + fileName);

            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            Contact existing = contactService.getContactById(contact.getId());
            if (existing != null) {
                contact.setUrl(existing.getUrl());
            }
        }

        // Handle certificate update
        if (certificate != null && !certificate.isEmpty()) {
            try {
                String basePath = System.getProperty("user.dir");
                File certDir = new File(basePath + "/uploads/contactDocuments");
                if (!certDir.exists()) certDir.mkdirs();

                String certFileName = System.currentTimeMillis() + "-" + certificate.getOriginalFilename();
                File savedCert = new File(certDir, certFileName);
                certificate.transferTo(savedCert);

                contact.setDocument("/contactDocuments/" + certFileName);

            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            Contact existing = contactService.getContactById(contact.getId());
            if (existing != null) {
                contact.setDocument(existing.getDocument());
            }
        }

        // Fix address reference
        if (contact.getAddress() != null) {
            contact.getAddress().setContact(contact);
        }

        contactService.updateContact(contact);
        return "redirect:/service-provider/dashboard";
    }

}

