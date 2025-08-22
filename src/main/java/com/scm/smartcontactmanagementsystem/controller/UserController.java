package com.scm.smartcontactmanagementsystem.controller;

import com.scm.smartcontactmanagementsystem.dto.ContactRatingDTO;
import com.scm.smartcontactmanagementsystem.model.Review;
import com.scm.smartcontactmanagementsystem.model.User;
import com.scm.smartcontactmanagementsystem.model.Contact;
import com.scm.smartcontactmanagementsystem.service.ContactService;
import com.scm.smartcontactmanagementsystem.service.ReviewService;
import com.scm.smartcontactmanagementsystem.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("userPage")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private ContactService contactService;
    @Autowired
    private ReviewService reviewService;

    @GetMapping("/login")
    public String getLoginPage() {
        return "LoginPage";
    }

    @GetMapping("/signUp")
    public String getSignUpPage() {
        return "SignupPage";
    }

    @GetMapping("/dashboard")
    public String userDashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("activeuser");
        if (user == null)
            return "redirect:/userPage/login";
        model.addAttribute("user", user);
        List<ContactRatingDTO> sortedContacts = contactService.getAllContactsSortedByRating();
        model.addAttribute("contacts", sortedContacts);

        return "UserDashboard";
    }

    @PostMapping("/login")
    public String postLoginPage(@ModelAttribute User u, Model model, HttpSession session) {
        User usr = userService.userLogin(u.getEmail(), u.getPassword());

        if (usr != null) {
            session.setAttribute("activeuser", usr);
            session.setMaxInactiveInterval(500);

            model.addAttribute("user", usr);

            // Customer
            if (usr.getRole().equalsIgnoreCase("ROLE_USER")) {
                List<ContactRatingDTO> sortedContacts = contactService.getAllContactsSortedByRating();
                model.addAttribute("contacts", sortedContacts);
                return "UserDashboard";
            }

            // Service Provider
            else if (usr.getRole().equalsIgnoreCase("SERVICE_PROVIDER")) {
                return "redirect:/service-provider/dashboard";
            }

            // Admin
            else if (usr.getRole().equalsIgnoreCase("ROLE_ADMIN")) {
                return "redirect:/admin/dashboard";
            }

            // Default fallback
            return "LoginPage";
        }
        else {
            model.addAttribute("message", "User not Found! Please SignUp First!!");
            return "LoginPage";
        }
    }


    @PostMapping("/signup")
    public String postSignupPage(@ModelAttribute User u) {
        userService.userSingUp(u);
        return "LoginPage";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "LoginPage";
    }

    @GetMapping("/review/{contactId}")
    public String showReviewForm(@PathVariable int contactId, Model model, HttpSession session) {
        Contact contact = contactService.getContactById(contactId);
        Review review = new Review();
        review.setContact(contact);

        // Correct session attribute
        User user = (User) session.getAttribute("activeuser");
        review.setUser(user);

        model.addAttribute("review", review);
        return "ReviewPage";
    }

    @PostMapping("/reviewSave")
    public String saveReview(@ModelAttribute Review review, HttpSession session) {
        User sessionUser = (User) session.getAttribute("activeuser");

        if (sessionUser == null) {
            return "redirect:/userPage/login";
        }
        review.setUser(sessionUser);
        reviewService.saveReview(review);
        return "redirect:/userPage/dashboard";
    }

//    @GetMapping("/search-service-providers")
//    public String searchServiceProviders(@RequestParam("query") String query, Model model, HttpSession session) {
//        User user = (User) session.getAttribute("activeuser");
//        if (user == null) {
//            return "redirect:/userPage/login";
//        }
//
//        List<Contact> contacts = contactService.getContactsByServiceTypeSortedByRating(query.trim());
//
//
//        List<ContactRatingDTO> contactDTOs = contacts.stream()
//                .map(contact -> {
//                    double avgRating = contact.getReviews().stream()
//                            .mapToDouble(Review::getRating)
//                            .average()
//                            .orElse(0);
//                    return new ContactRatingDTO(contact, avgRating);
//                })
//                .collect(Collectors.toList());
//
//        model.addAttribute("contacts", contactDTOs);
//        model.addAttribute("user", user);
//        return "UserDashboard";
//    }

    @GetMapping("/search-service-providers")
    public String searchServiceProviders(
            @RequestParam("query") String query,
            @RequestParam(value = "latitude", required = false) Double latitude,
            @RequestParam(value = "longitude", required = false) Double longitude,
            Model model,
            HttpSession session) {


        User user = (User) session.getAttribute("activeuser");
        if (user == null) {
            return "redirect:/userPage/login";
        }


        List<Contact> contacts;
        if (latitude != null && longitude != null) {
            // Use Cosine Similarity recommendation
            contacts = contactService.searchAndRecommend(query.trim(), latitude, longitude);
        } else {
            // Fallback: search by service type, sorted by rating
            contacts = contactService.getContactsByServiceTypeSortedByRating(query.trim());
        }


        List<ContactRatingDTO> contactDTOs = contacts.stream()
                .map(contact -> {
                    double avgRating = contact.getReviews().stream()
                            .mapToDouble(r -> r.getRating())
                            .average()
                            .orElse(0);
                    return new ContactRatingDTO(contact, avgRating);
                })
                .collect(Collectors.toList());

        model.addAttribute("contacts", contactDTOs);
        model.addAttribute("user", user);

        return "UserDashboard";
    }



}