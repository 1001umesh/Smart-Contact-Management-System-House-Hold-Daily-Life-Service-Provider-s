package com.scm.smartcontactmanagementsystem.controller;

import com.scm.smartcontactmanagementsystem.model.Contact;
import com.scm.smartcontactmanagementsystem.model.ImportantDate;
import com.scm.smartcontactmanagementsystem.model.User;
import com.scm.smartcontactmanagementsystem.service.ContactService;
import com.scm.smartcontactmanagementsystem.service.DuplicateContactDetectorService;
import com.scm.smartcontactmanagementsystem.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/contact")
public class ContactController {
    @Autowired
    private ContactService contactService;
    @Autowired
    private UserService userService;
    @Autowired
    private JavaMailSender javaMailSender;
    @Autowired
    private DuplicateContactDetectorService duplicateService;

    /*It open the contact Add Form Page*/
    @GetMapping("/add")
    public String getAddContactForm(Model model, HttpSession session) {
        User user = (User) session.getAttribute("activeuser");
        if (user == null) {
            return "redirect:/user/login";
        }
        Contact contact = new Contact();
        model.addAttribute("contact", contact);
        return "AddContactForm";
    }

    /*--------------------------It Add contact data to Database-----------------------*/

    @PostMapping("/add")
    public String postContact(@ModelAttribute Contact contact,
                              @RequestParam("imageFile") MultipartFile imageFile, HttpSession session, Model model) {
        User user = (User) session.getAttribute("activeuser");
        if (user == null) {
            model.addAttribute("error", "User session expired or not logged in.");
            return "redirect:/user/login";
        }
        contact.setUser(user);

        /*Handlying the images*/

        if (!imageFile.isEmpty()) {
            try {
                String basePath = System.getProperty("user.dir");  // get project root dir
                File uploadDir = new File(basePath + File.separator + "uploads" + File.separator + "contactImages");

                if (!uploadDir.exists()) {
                    uploadDir.mkdirs();
                }

                String fileName = System.currentTimeMillis() + "-" + imageFile.getOriginalFilename();
                File savedFile = new File(uploadDir, fileName);
                imageFile.transferTo(savedFile);

                // Optional: store relative path in DB
                contact.setUrl("/contactImages/" + fileName);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // **Set parent reference in child entities**
        if (contact.getAddress() != null) {
            contact.getAddress().setContact(contact);
        }
        this.contactService.addContact(contact);
        model.addAttribute("success", "Contact Details added successfully!");
        return "redirect:/contact/add";
    }

    /*-----------------It Open the Contact List Page------------------------------------*/
//    @GetMapping("/view")
//    public String viewAllContacts(HttpSession session, Model model) {
//        User activeUser = (User) session.getAttribute("activeuser");
//        if (activeUser == null) {
//            return "redirect:/userPage/login";
//        }
//
//        // For Admin: show all contacts
//        List<Contact> contacts;
//        if ("ROLE_ADMIN".equals(activeUser.getRole())) {
//            contacts = contactService.getAllContact();
//        } else {
//            // Show only contacts created by the user
//            contacts = contactService.getByUserId(activeUser.getId());
//        }
//
//        model.addAttribute("contacts", contacts);
//        return "ViewContacts";
//    }

    /*------------------It Delete the contact---------------*/
    @GetMapping("/delete")
    public String deleteContact(@RequestParam("id") int id) {
        contactService.deleteContact(id);
        return "redirect:/contact/view";
    }

    /*----------------It Open the Update Page---------------------------*/
    @GetMapping("/update")
    public String updateContactForm(@RequestParam("id") int id, Model model) {
        Contact contact = contactService.getContactById(id);
        if (contact == null) {
            return "redirect:/contact/view";
        }
        model.addAttribute("contactForm", contact); //
        return "UpdateContact";
    }

    /*----------It Update the contact Data-------------------*/

    @PostMapping("/update")
    public String postUpdateContact(@ModelAttribute("contactForm") Contact contact,
                                    @RequestParam("imageFile") MultipartFile imageFile,
                                    HttpSession session) {
        User user = (User) session.getAttribute("activeuser");
        if (user == null) {
            return "redirect:/user/login";
        }
        contact.setUser(user);
        /*-------Image Handling---------*/
        if (!imageFile.isEmpty()) {
            try {
                String basePath = System.getProperty("user.dir");
                File uploadDir = new File(basePath + File.separator + "uploads" + File.separator + "contactImages");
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
        if (contact.getAddress() != null) contact.getAddress().setContact(contact);
        contactService.updateContact(contact);
        return "redirect:/contact/view";
    }

    /*--------It open the View more Page----------- */
    @GetMapping("/details/{id}")
    public String viewContactDetails(@PathVariable("id") int id, Model model,HttpSession session) {
        User user = (User) session.getAttribute("activeuser");
        if (user == null) {
            return "redirect:/user/login";
        }
        Contact contact = contactService.getContactById(id);
        if (contact == null) {
            return "redirect:/contact/view";
        }
        model.addAttribute("contact", contact);
        model.addAttribute("user",user);
        return "ViewMoreContact";
    }


    /*------------It open the email sending Page------------*/
    @GetMapping("/email")
    public String showEmailForm(@RequestParam("id") int contactId, Model model) {
        Contact contact = contactService.getContactById(contactId);
        if (contact == null || contact.getEmail() == null) {
            return "redirect:/contact/view";
        }
        model.addAttribute("to", contact.getEmail());
        model.addAttribute("subject", "");
        model.addAttribute("body", "");
        return "EmailForm"; // This is the form view
    }

    /*--------------------------It sends the email---------------------------*/
    @PostMapping("/send-email")
    public String sendEmail(@RequestParam("to") String to,
                            @RequestParam("subject") String subject,
                            @RequestParam("body") String body,
                            Model model) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            javaMailSender.send(message);
            model.addAttribute("msg", "Email sent successfully!");
        } catch (Exception e) {
            model.addAttribute("msg", "Failed to send email: " + e.getMessage());
        }

        return "EmailForm";

    }

    /*----------Open Message Send Page--------*/

//    @GetMapping("/send-message/{cid}")
//    public String showMessageForm(@PathVariable("cid") Long contactId, Model model, HttpSession session) {
//        User user = (User) session.getAttribute("activeuser");
//        if (user == null) return "redirect:/user/login";
//
//        List<Contact> userContacts = contactService.getByUserId(user.getId());
//        Contact contact = userContacts.stream()
//                .filter(c -> c.getId() == contactId)
//                .findFirst()
//                .orElse(null);
//
//        if (contact == null) {
//            model.addAttribute("error", "Contact not found.");
//            return "redirect:/contact/details";
//        }
//
//        model.addAttribute("contact", contact);
//        return "SendMessageForm";
//    }

    /*---------Handle Send message---------*/

    @PostMapping("/send-message")
    public String sendMessageToContact(@RequestParam("contactId") int contactId,
                                       @RequestParam("message") String message,
                                       HttpSession session,
                                       Model model) {
        User user = (User) session.getAttribute("activeuser");
        if (user == null) {
            return "redirect:/user/login";
        }

        Contact contact = contactService.getContactById(contactId);  // Your existing method

        if (contact == null || contact.getPhoneNumber() == null || contact.getPhoneNumber().isBlank()) {
            model.addAttribute("error", "Contact not found or phone number is missing.");
            return "SendMessageForm";
        }

        // Simulate sending message (you can later use Twilio or other SMS service here)
        System.out.println("Sending message to: " + contact.getPhoneNumber());
        System.out.println("Message: " + message);

        // Optionally, show success message
        model.addAttribute("contact", contact);
        model.addAttribute("success", "Message sent successfully to " + contact.getPhoneNumber());
        return "SendMessageForm";
    }

    @GetMapping("/userPage/home")
    public String getUserDashboard(Model model, HttpSession session) {
        User user = (User) session.getAttribute("activeuser"); // or however you store the logged-in user
        if (user == null) {
            // redirect to login or handle missing user
            return "redirect:/login";
        }
        model.addAttribute("user", user);  // make 'user' available for Thymeleaf
        return "UserDashboard";

    }
    @GetMapping("/userPage/logout")
    public String logout(HttpSession session){
        session.invalidate();

        return "LoginPage";
    }
}