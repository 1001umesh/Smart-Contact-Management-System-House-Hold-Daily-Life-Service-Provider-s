package com.scm.smartcontactmanagementsystem.service;

import org.springframework.stereotype.Service;


public interface EmailService {
    void sendEmail(String to, String subject, String text);
}
