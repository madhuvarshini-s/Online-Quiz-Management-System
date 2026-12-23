package com.quiz.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.quiz.exception.ValidationException;
import com.quiz.filter.AuthFilter;
import com.quiz.model.AttemptSummary;
import com.quiz.model.Quiz;
import com.quiz.model.User;
import com.quiz.service.AttemptService;
import com.quiz.service.AuthService;
import com.quiz.service.QuestionService;
import com.quiz.service.QuizService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final QuizService quizService;
    private final QuestionService questionService;
    private final AttemptService attemptService;
    private final AuthService authService;

    public AdminController(QuizService quizService, QuestionService questionService,
                           AttemptService attemptService, AuthService authService) {
        this.quizService = quizService;
        this.questionService = questionService;
        this.attemptService = attemptService;
        this.authService = authService;
    }

    @GetMapping("/dashboard")
    public ModelAndView dashboard() {
        ModelAndView mav = new ModelAndView("admin/dashboard");
        mav.addObject("activeNav", "dashboard");
        mav.addObject("totalQuizzes", quizService.countAllQuizzes());
        mav.addObject("publishedQuizzes", quizService.countPublishedQuizzes());
        mav.addObject("totalStudents", authService.countStudents());
        mav.addObject("totalAttempts", attemptService.countAllAttempts());
        mav.addObject("quizzes", quizService.getAllQuizzes());
        mav.addObject("recentAttempts", attemptService.getRecentAttempts(8));
        return mav;
    }

    // ---- Quiz CRUD ----

    @GetMapping("/quizzes/new")
    public ModelAndView showCreateQuiz() {
        ModelAndView mav = new ModelAndView("admin/quiz-form");
        mav.addObject("activeNav", "create-quiz");
        mav.addObject("editMode", false);
        return mav;
    }

    @PostMapping("/quizzes/new")
    public ModelAndView createQuiz(@RequestParam("title") String title,
                                   @RequestParam(value = "description", required = false) String description,
                                   @RequestParam("durationMinutes") String durationStr,
                                   @RequestParam("totalMarks") String totalMarksStr,
                                   @RequestParam("passPercentage") String passPctStr,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        try {
            User admin = (User) session.getAttribute(AuthFilter.SESSION_USER_KEY);
            int duration = parsePositiveInt(durationStr, "Duration");
            BigDecimal totalMarks = parseDecimal(totalMarksStr, "Total marks");
            BigDecimal passPercentage = parseDecimal(passPctStr, "Pass percentage");

            Long quizId = quizService.createQuiz(title, description, duration, totalMarks, passPercentage, admin.getUserId());
            redirectAttributes.addFlashAttribute("successMessage", "Quiz created! Now add multiple-choice questions.");
            return new ModelAndView("redirect:/admin/quizzes/" + quizId);
        } catch (ValidationException ex) {
            ModelAndView mav = new ModelAndView("admin/quiz-form");
            mav.addObject("activeNav", "create-quiz");
            mav.addObject("editMode", false);
            mav.addObject("errorMessage", ex.getMessage());
            mav.addObject("titleValue", title);
            mav.addObject("descriptionValue", description);
            mav.addObject("durationValue", durationStr);
            mav.addObject("totalMarksValue", totalMarksStr);
            mav.addObject("passPctValue", passPctStr);
            return mav;
        }
    }

    @GetMapping("/quizzes/{quizId}/edit")
    public ModelAndView showEditQuiz(@PathVariable("quizId") Long quizId) {
        Quiz quiz = quizService.getQuizById(quizId);
        ModelAndView mav = new ModelAndView("admin/quiz-form");
        mav.addObject("activeNav", "dashboard");
        mav.addObject("editMode", true);
        mav.addObject("quiz", quiz);
        mav.addObject("titleValue", quiz.getTitle());
        mav.addObject("descriptionValue", quiz.getDescription());
        mav.addObject("durationValue", quiz.getDurationMinutes());
        mav.addObject("totalMarksValue", quiz.getTotalMarks());
        mav.addObject("passPctValue", quiz.getPassPercentage());
        return mav;
    }

    @PostMapping("/quizzes/{quizId}/edit")
    public ModelAndView updateQuiz(@PathVariable("quizId") Long quizId,
                                   @RequestParam("title") String title,
                                   @RequestParam(value = "description", required = false) String description,
                                   @RequestParam("durationMinutes") String durationStr,
                                   @RequestParam("totalMarks") String totalMarksStr,
                                   @RequestParam("passPercentage") String passPctStr,
                                   RedirectAttributes redirectAttributes) {
        try {
            int duration = parsePositiveInt(durationStr, "Duration");
            BigDecimal totalMarks = parseDecimal(totalMarksStr, "Total marks");
            BigDecimal passPercentage = parseDecimal(passPctStr, "Pass percentage");

            quizService.updateQuiz(quizId, title, description, duration, totalMarks, passPercentage);
            redirectAttributes.addFlashAttribute("successMessage", "Quiz details updated successfully.");
            return new ModelAndView("redirect:/admin/quizzes/" + quizId);
        } catch (ValidationException ex) {
            Quiz quiz = quizService.getQuizById(quizId);
            ModelAndView mav = new ModelAndView("admin/quiz-form");
            mav.addObject("activeNav", "dashboard");
            mav.addObject("editMode", true);
            mav.addObject("quiz", quiz);
            mav.addObject("errorMessage", ex.getMessage());
            mav.addObject("titleValue", title);
            mav.addObject("descriptionValue", description);
            mav.addObject("durationValue", durationStr);
            mav.addObject("totalMarksValue", totalMarksStr);
            mav.addObject("passPctValue", passPctStr);
            return mav;
        }
    }

    @GetMapping("/quizzes/{quizId}")
    public ModelAndView manageQuiz(@PathVariable("quizId") Long quizId) {
        Quiz quiz = quizService.getQuizById(quizId);
        ModelAndView mav = new ModelAndView("admin/manage-quiz");
        mav.addObject("activeNav", "dashboard");
        mav.addObject("quiz", quiz);
        mav.addObject("questions", questionService.getQuestionsForAdmin(quizId));
        return mav;
    }

    @PostMapping("/quizzes/{quizId}/publish")
    public String publishQuiz(@PathVariable("quizId") Long quizId, RedirectAttributes redirectAttributes) {
        try {
            quizService.publishQuiz(quizId);
            redirectAttributes.addFlashAttribute("successMessage", "Quiz is now PUBLISHED and available to students.");
        } catch (ValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/quizzes/" + quizId;
    }

    @PostMapping("/quizzes/{quizId}/close")
    public String closeQuiz(@PathVariable("quizId") Long quizId, RedirectAttributes redirectAttributes) {
        quizService.closeQuiz(quizId);
        redirectAttributes.addFlashAttribute("successMessage", "Quiz has been CLOSED.");
        return "redirect:/admin/quizzes/" + quizId;
    }

    @PostMapping("/quizzes/{quizId}/delete")
    public String deleteQuiz(@PathVariable("quizId") Long quizId, RedirectAttributes redirectAttributes) {
        quizService.deleteQuiz(quizId);
        redirectAttributes.addFlashAttribute("successMessage", "Quiz deleted permanently.");
        return "redirect:/admin/dashboard";
    }

    // ---- Question Management ----

    @GetMapping("/quizzes/{quizId}/questions/new")
    public ModelAndView showAddQuestion(@PathVariable("quizId") Long quizId) {
        Quiz quiz = quizService.getQuizById(quizId);
        ModelAndView mav = new ModelAndView("admin/add-question");
        mav.addObject("activeNav", "dashboard");
        mav.addObject("quiz", quiz);
        mav.addObject("marksValue", "1");
        return mav;
    }

    @PostMapping("/quizzes/{quizId}/questions/new")
    public ModelAndView addQuestion(@PathVariable("quizId") Long quizId,
                                    @RequestParam("questionText") String questionText,
                                    @RequestParam("marks") String marksStr,
                                    @RequestParam("optionA") String optionA,
                                    @RequestParam("optionB") String optionB,
                                    @RequestParam("optionC") String optionC,
                                    @RequestParam("optionD") String optionD,
                                    @RequestParam(value = "correctIndex", required = false) String correctIndexStr,
                                    @RequestParam(value = "saveAction", defaultValue = "done") String saveAction,
                                    RedirectAttributes redirectAttributes) {
        try {
            BigDecimal marks = parseDecimal(marksStr, "Marks");
            int correctIndex = parseCorrectIndex(correctIndexStr);
            List<String> options = List.of(optionA, optionB, optionC, optionD);

            questionService.addQuestion(quizId, questionText, marks, options, correctIndex);
            redirectAttributes.addFlashAttribute("successMessage", "Question added successfully.");
            if ("another".equals(saveAction)) {
                return new ModelAndView("redirect:/admin/quizzes/" + quizId + "/questions/new");
            }
            return new ModelAndView("redirect:/admin/quizzes/" + quizId);
        } catch (ValidationException ex) {
            Quiz quiz = quizService.getQuizById(quizId);
            ModelAndView mav = new ModelAndView("admin/add-question");
            mav.addObject("activeNav", "dashboard");
            mav.addObject("quiz", quiz);
            mav.addObject("errorMessage", ex.getMessage());
            mav.addObject("questionTextValue", questionText);
            mav.addObject("marksValue", marksStr);
            mav.addObject("optionAValue", optionA);
            mav.addObject("optionBValue", optionB);
            mav.addObject("optionCValue", optionC);
            mav.addObject("optionDValue", optionD);
            mav.addObject("correctIndexValue", correctIndexStr);
            return mav;
        }
    }

    @PostMapping("/quizzes/{quizId}/questions/{questionId}/delete")
    public String deleteQuestion(@PathVariable("quizId") Long quizId,
                                 @PathVariable("questionId") Long questionId,
                                 RedirectAttributes redirectAttributes) {
        questionService.deleteQuestion(quizId, questionId);
        redirectAttributes.addFlashAttribute("successMessage", "Question removed.");
        return "redirect:/admin/quizzes/" + quizId;
    }

    // ---- Students & Results ----

    @GetMapping("/students")
    public ModelAndView listStudents() {
        ModelAndView mav = new ModelAndView("admin/students");
        mav.addObject("activeNav", "students");
        mav.addObject("students", authService.getAllStudents());
        return mav;
    }

    @GetMapping("/students/{studentId}/results")
    public ModelAndView studentResults(@PathVariable("studentId") Long studentId) {
        User student = authService.getStudentById(studentId);
        List<AttemptSummary> attempts = attemptService.getStudentHistory(studentId);
        ModelAndView mav = new ModelAndView("admin/student-results");
        mav.addObject("activeNav", "students");
        mav.addObject("student", student);
        mav.addObject("attempts", attempts);
        return mav;
    }

    @GetMapping("/quizzes/{quizId}/results")
    public ModelAndView quizResults(@PathVariable("quizId") Long quizId) {
        Quiz quiz = quizService.getQuizById(quizId);
        List<AttemptSummary> attempts = attemptService.getQuizResultsForAdmin(quizId);
        ModelAndView mav = new ModelAndView("admin/quiz-results");
        mav.addObject("activeNav", "results");
        mav.addObject("quiz", quiz);
        mav.addObject("stats", quizService.getQuizStats(quiz));
        mav.addObject("attempts", attempts);
        return mav;
    }

    @GetMapping("/attempts/{attemptId}/result")
    public ModelAndView viewAttemptResult(@PathVariable("attemptId") Long attemptId) {
        AttemptSummary summary = attemptService.getResultForAdmin(attemptId);
        ModelAndView mav = new ModelAndView("student/result");
        mav.addObject("isAdminView", true);
        mav.addObject("activeNav", "results");
        mav.addObject("summary", summary);
        mav.addObject("reviewItems", attemptService.getAnswerReview(attemptId, summary.getQuizId()));
        return mav;
    }

    private int parsePositiveInt(String raw, String fieldName) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (Exception ex) {
            throw new ValidationException(fieldName + " must be a valid whole number.");
        }
    }

    private BigDecimal parseDecimal(String raw, String fieldName) {
        try {
            return new BigDecimal(raw.trim());
        } catch (Exception ex) {
            throw new ValidationException(fieldName + " must be a valid number.");
        }
    }

    private int parseCorrectIndex(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Please select the correct answer option (A, B, C, or D).");
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new ValidationException("Invalid correct option selection.");
        }
    }
}
