package com.quiz.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.quiz.exception.ValidationException;
import com.quiz.filter.AuthFilter;
import com.quiz.filter.CsrfFilter;
import com.quiz.model.User;
import com.quiz.model.UserRole;
import com.quiz.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ---- Student Login ----

    @GetMapping("/login")
    public ModelAndView showStudentLogin(HttpSession session) {
        if (session != null && session.getAttribute(AuthFilter.SESSION_USER_KEY) instanceof User user) {
            return new ModelAndView(user.isAdmin() ? "redirect:/admin/dashboard" : "redirect:/student/dashboard");
        }
        return new ModelAndView("auth/login");
    }

    @PostMapping("/login")
    public ModelAndView handleStudentLogin(@RequestParam("email") String email,
                                           @RequestParam("password") String password,
                                           HttpServletRequest request) {
        Optional<User> userOpt = authService.authenticate(email, password, UserRole.STUDENT);
        if (userOpt.isEmpty()) {
            ModelAndView mav = new ModelAndView("auth/login");
            mav.addObject("errorMessage", "Invalid email or password.");
            mav.addObject("emailValue", email);
            return mav;
        }
        startFreshSession(request, userOpt.get());
        return new ModelAndView("redirect:/student/dashboard");
    }

    // ---- Admin Login ----

    @GetMapping("/admin/login")
    public ModelAndView showAdminLogin(HttpSession session) {
        if (session != null && session.getAttribute(AuthFilter.SESSION_USER_KEY) instanceof User user) {
            return new ModelAndView(user.isAdmin() ? "redirect:/admin/dashboard" : "redirect:/student/dashboard");
        }
        return new ModelAndView("auth/admin-login");
    }

    @PostMapping("/admin/login")
    public ModelAndView handleAdminLogin(@RequestParam("email") String email,
                                         @RequestParam("password") String password,
                                         HttpServletRequest request) {
        Optional<User> userOpt = authService.authenticate(email, password, UserRole.ADMIN);
        if (userOpt.isEmpty()) {
            ModelAndView mav = new ModelAndView("auth/admin-login");
            mav.addObject("errorMessage", "Invalid administrator credentials.");
            mav.addObject("emailValue", email);
            return mav;
        }
        startFreshSession(request, userOpt.get());
        return new ModelAndView("redirect:/admin/dashboard");
    }

    // ---- Student Registration ----

    @GetMapping("/register")
    public ModelAndView showRegister(HttpSession session) {
        if (session != null && session.getAttribute(AuthFilter.SESSION_USER_KEY) instanceof User user) {
            return new ModelAndView(user.isAdmin() ? "redirect:/admin/dashboard" : "redirect:/student/dashboard");
        }
        return new ModelAndView("auth/register");
    }

    @PostMapping("/register")
    public ModelAndView handleRegister(@RequestParam("name") String name,
                                       @RequestParam("email") String email,
                                       @RequestParam("password") String password,
                                       @RequestParam("confirmPassword") String confirmPassword,
                                       RedirectAttributes redirectAttributes) {
        try {
            authService.registerStudent(name, email, password, confirmPassword);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Account created successfully! Please sign in with your email and password.");
            return new ModelAndView("redirect:/login");
        } catch (ValidationException ex) {
            ModelAndView mav = new ModelAndView("auth/register");
            mav.addObject("errorMessage", ex.getMessage());
            mav.addObject("nameValue", name);
            mav.addObject("emailValue", email);
            return mav;
        }
    }

    // ---- Logout ----

    @PostMapping("/logout")
    public String handleLogout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/";
    }

    /**
     * Prevents session fixation attacks by invalidating any pre-login session
     * and issuing a fresh session with a new CSRF token.
     */
    private void startFreshSession(HttpServletRequest request, User user) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = request.getSession(true);
        newSession.setAttribute(AuthFilter.SESSION_USER_KEY, user);
        newSession.setAttribute(CsrfFilter.SESSION_TOKEN_KEY, CsrfFilter.generateToken());
    }
}
