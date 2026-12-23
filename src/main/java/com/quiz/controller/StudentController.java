package com.quiz.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.quiz.exception.ValidationException;
import com.quiz.filter.AuthFilter;
import com.quiz.model.AttemptStatus;
import com.quiz.model.AttemptSummary;
import com.quiz.model.Question;
import com.quiz.model.Quiz;
import com.quiz.model.QuizAttempt;
import com.quiz.model.QuizStatus;
import com.quiz.model.User;
import com.quiz.service.AttemptService;
import com.quiz.service.AttemptService.SaveAnswerResult;
import com.quiz.service.QuestionService;
import com.quiz.service.QuizService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final QuizService quizService;
    private final QuestionService questionService;
    private final AttemptService attemptService;

    public StudentController(QuizService quizService, QuestionService questionService,
                             AttemptService attemptService) {
        this.quizService = quizService;
        this.questionService = questionService;
        this.attemptService = attemptService;
    }

    @GetMapping("/dashboard")
    public ModelAndView dashboard(HttpSession session) {
        User student = getCurrentStudent(session);
        List<Quiz> publishedQuizzes = quizService.getPublishedQuizzes();
        List<AttemptSummary> history = attemptService.getStudentHistory(student.getUserId());

        ModelAndView mav = new ModelAndView("student/dashboard");
        mav.addObject("activeNav", "dashboard");
        mav.addObject("publishedQuizzes", publishedQuizzes);
        mav.addObject("completedCount", attemptService.countSubmittedByStudent(student.getUserId()));
        mav.addObject("recentAttempts", history.size() > 5 ? history.subList(0, 5) : history);
        return mav;
    }

    @GetMapping("/quizzes/{quizId}/instructions")
    public ModelAndView instructions(@PathVariable("quizId") Long quizId, RedirectAttributes redirectAttributes) {
        Quiz quiz = quizService.getQuizById(quizId);
        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            redirectAttributes.addFlashAttribute("errorMessage", "This quiz is no longer available.");
            return new ModelAndView("redirect:/student/dashboard");
        }
        ModelAndView mav = new ModelAndView("student/instructions");
        mav.addObject("activeNav", "dashboard");
        mav.addObject("quiz", quiz);
        return mav;
    }

    @PostMapping("/quizzes/{quizId}/start")
    public String startQuiz(@PathVariable("quizId") Long quizId,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        User student = getCurrentStudent(session);
        try {
            QuizAttempt attempt = attemptService.startOrResumeAttempt(quizId, student.getUserId());
            return "redirect:/student/attempts/" + attempt.getAttemptId();
        } catch (ValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/student/dashboard";
        }
    }

    @GetMapping("/attempts/{attemptId}")
    public ModelAndView attendQuiz(@PathVariable("attemptId") Long attemptId,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        User student = getCurrentStudent(session);
        QuizAttempt attempt = attemptService.getAttemptForExam(attemptId, student.getUserId());

        if (attempt.getStatus() == AttemptStatus.SUBMITTED) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "This quiz has been submitted. Here is your result.");
            return new ModelAndView("redirect:/student/attempts/" + attemptId + "/result");
        }

        Quiz quiz = quizService.getQuizById(attempt.getQuizId());
        // Safe query: is_correct is NOT selected from MySQL
        List<Question> questions = questionService.getQuestionsForStudent(attempt.getQuizId());
        Map<Long, Long> savedAnswers = attemptService.getSavedAnswers(attemptId, student.getUserId());
        long remainingSeconds = attemptService.calculateRemainingSeconds(attempt);

        ModelAndView mav = new ModelAndView("student/attend-quiz");
        mav.addObject("quiz", quiz);
        mav.addObject("attempt", attempt);
        mav.addObject("questions", questions);
        mav.addObject("savedAnswers", savedAnswers);
        mav.addObject("remainingSeconds", remainingSeconds);
        return mav;
    }

    /**
     * AJAX endpoint called automatically when a student selects an answer option.
     * Validates ownership, option membership, and server-side expiry time.
     */
    @PostMapping("/attempts/{attemptId}/answer")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> saveAnswer(@PathVariable("attemptId") Long attemptId,
                                                          @RequestParam("questionId") Long questionId,
                                                          @RequestParam("optionId") Long optionId,
                                                          HttpSession session,
                                                          HttpServletRequest request) {
        User student = getCurrentStudent(session);
        SaveAnswerResult result = attemptService.saveAnswer(attemptId, student.getUserId(), questionId, optionId);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("saved", result.saved());
        body.put("expired", result.expired());
        body.put("remainingSeconds", result.remainingSeconds());
        body.put("message", result.message());
        if (result.expired()) {
            body.put("redirectUrl", request.getContextPath() + "/student/attempts/" + attemptId + "/result");
        }
        return ResponseEntity.ok(body);
    }

    /**
     * Lightweight server-time sync endpoint so client timer never drifts away from server clock.
     */
    @GetMapping("/attempts/{attemptId}/time")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> remainingTime(@PathVariable("attemptId") Long attemptId,
                                                             HttpSession session,
                                                             HttpServletRequest request) {
        User student = getCurrentStudent(session);
        QuizAttempt attempt = attemptService.getAttemptForExam(attemptId, student.getUserId());
        boolean submitted = attempt.getStatus() == AttemptStatus.SUBMITTED;
        long remaining = submitted ? 0L : attemptService.calculateRemainingSeconds(attempt);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("submitted", submitted);
        body.put("remainingSeconds", remaining);
        if (submitted) {
            body.put("redirectUrl", request.getContextPath() + "/student/attempts/" + attemptId + "/result");
        }
        return ResponseEntity.ok(body);
    }

    @PostMapping("/attempts/{attemptId}/submit")
    public String submitQuiz(@PathVariable("attemptId") Long attemptId,
                             @RequestParam(value = "autoSubmitted", defaultValue = "false") boolean autoSubmitted,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User student = getCurrentStudent(session);
        attemptService.submitAttempt(attemptId, student.getUserId(), autoSubmitted);
        if (autoSubmitted) {
            redirectAttributes.addFlashAttribute("warningMessage",
                    "Time expired! Your quiz was automatically submitted with your saved answers.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Quiz submitted successfully! Here is your result.");
        }
        return "redirect:/student/attempts/" + attemptId + "/result";
    }

    @GetMapping("/attempts/{attemptId}/result")
    public ModelAndView viewResult(@PathVariable("attemptId") Long attemptId, HttpSession session) {
        User student = getCurrentStudent(session);
        AttemptSummary summary = attemptService.getResultForStudent(attemptId, student.getUserId());

        ModelAndView mav = new ModelAndView("student/result");
        mav.addObject("isAdminView", false);
        mav.addObject("activeNav", "history");
        mav.addObject("summary", summary);
        mav.addObject("reviewItems", attemptService.getAnswerReview(attemptId, summary.getQuizId()));
        return mav;
    }

    @GetMapping("/history")
    public ModelAndView history(HttpSession session) {
        User student = getCurrentStudent(session);
        ModelAndView mav = new ModelAndView("student/history");
        mav.addObject("activeNav", "history");
        mav.addObject("attempts", attemptService.getStudentHistory(student.getUserId()));
        return mav;
    }

    private User getCurrentStudent(HttpSession session) {
        return (User) session.getAttribute(AuthFilter.SESSION_USER_KEY);
    }
}
