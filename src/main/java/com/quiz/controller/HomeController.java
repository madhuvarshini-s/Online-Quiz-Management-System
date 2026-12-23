package com.quiz.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import com.quiz.filter.AuthFilter;
import com.quiz.model.User;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    @GetMapping("/")
    public ModelAndView home(HttpSession session) {
        Object attr = session != null ? session.getAttribute(AuthFilter.SESSION_USER_KEY) : null;
        if (attr instanceof User user) {
            return new ModelAndView(user.isAdmin() ? "redirect:/admin/dashboard" : "redirect:/student/dashboard");
        }
        return new ModelAndView("common/home");
    }
}
