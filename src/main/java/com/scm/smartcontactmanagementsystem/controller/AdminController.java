package com.scm.smartcontactmanagementsystem.controller;

import com.scm.smartcontactmanagementsystem.model.Contact;
import com.scm.smartcontactmanagementsystem.model.User;
import com.scm.smartcontactmanagementsystem.service.ContactService;
import com.scm.smartcontactmanagementsystem.service.EmailService;
import com.scm.smartcontactmanagementsystem.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private UserService userService;
    @Autowired
    private ContactService contactService;
    @Autowired
    private EmailService emailService;

    @GetMapping("/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        User adminUser = (User) session.getAttribute("activeuser");
        if (adminUser == null || !adminUser.getRole().equals("ROLE_ADMIN")) {
            return "redirect:/login";
        }

        // Existing: Users list
        List<User> users = userService.getAllUser();
        model.addAttribute("users", users);

        // New: Contacts by status
        List<Contact> approvedContacts = contactService.getContactsByStatus("APPROVED");
        List<Contact> pendingContacts = contactService.getContactsByStatus("PENDING");
        List<Contact> rejectedContacts = contactService.getContactsByStatus("REJECTED");

        model.addAttribute("approvedContacts", approvedContacts);
        model.addAttribute("pendingContacts", pendingContacts);
        model.addAttribute("rejectedContacts", rejectedContacts);

        return "AdminDashboard";
    }


    @GetMapping("/user/delete/{id}")
    public String deleteUser(@PathVariable("id") int id, HttpSession session) {
        User activeUser = (User) session.getAttribute("activeuser");
        if (activeUser == null || !activeUser.getRole().equals("ROLE_ADMIN")) {
            return "redirect:/access-denied";
        }
        userService.deleteUser(id);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/user/edit/{id}")
    public String showEditUserForm(@PathVariable("id") int id, Model model, HttpSession session) {
        User activeUser = (User) session.getAttribute("activeuser");
        if (activeUser == null || !activeUser.getRole().equals("ROLE_ADMIN")) {
            return "redirect:/access-denied";
        }

        User user = userService.findUserById(id);
        if (user == null) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("user", user);
        return "UpdateUser";
    }


    @PostMapping("/update")
    public String updateUser(@ModelAttribute("user") User user, HttpSession session) {
        User activeUser = (User) session.getAttribute("activeuser");
        if (activeUser == null || !activeUser.getRole().equals("ROLE_ADMIN")) {
            return "redirect:/access-denied";
        }
        userService.updateUser(user);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @PostMapping("/contacts/{id}/approve")
    public String approveContact(@PathVariable int id, RedirectAttributes redirectAttributes) {
        Contact contact = contactService.updateContactStatus(id, "APPROVED");

        // send email
        String subject = " Service Provider Profile has been Approved!";
        String body = "Dear " + contact.getName() + ",\n\n" +
                "Congratulations! Your profile has been approved. " +
                "You can now be discovered by customers.\n\n" +
                "Best Regards,\nSCMS Team";
        emailService.sendEmail(contact.getEmail(), subject, body);

        redirectAttributes.addFlashAttribute("message", "Contact approved and email sent successfully.");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/contacts/{id}/reject")
    public String rejectContact(@PathVariable int id, @RequestParam("reason") String reason, RedirectAttributes redirectAttributes) {
        Contact contact = contactService.updateContactStatus(id, "REJECTED");

        // send rejection email
        String subject = " Service Provider Profile has been Rejected";
        String body = "Dear " + contact.getName() + ",\n\n" +
                "Unfortunately, your profile was rejected due to document issues:\n\n" +
                reason + "\n\n" +
                "Please update your information and try again.\n\n" +
                "Best Regards,\nSCMS Team";
        emailService.sendEmail(contact.getEmail(), subject, body);

        redirectAttributes.addFlashAttribute("message", "Contact rejected and email sent to service provider.");
        return "redirect:/admin/dashboard";
    }
}
