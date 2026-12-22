package com.ifet.feedback.controller;

import com.ifet.feedback.model.Course;
import com.ifet.feedback.model.Feedback;
import com.ifet.feedback.repository.CourseRepository;
import com.ifet.feedback.repository.FeedbackRepository;
import com.ifet.feedback.repository.UserRepository;
import com.ifet.feedback.service.PythonAiService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class HomeController {

  private final CourseRepository courses;
  private final FeedbackRepository feedbacks;
  private final UserRepository users;
  private final PythonAiService pythonAi;

  public HomeController(
          CourseRepository courses,
          FeedbackRepository feedbacks,
          UserRepository users,
          PythonAiService pythonAi) {

    this.courses = courses;
    this.feedbacks = feedbacks;
    this.users = users;
    this.pythonAi = pythonAi;
  }

  @GetMapping("/")
  public String home() {
    return "redirect:/login";
  }

  @GetMapping("/login")
  public String login() {
    return "login";
  }

  // STUDENT DASHBOARD
  @GetMapping("/student")
  public String student(Model m, HttpSession s) {

    if (!"STUDENT".equals(s.getAttribute("role"))) {
      return "redirect:/login";
    }

    String email = (String) s.getAttribute("email");

    m.addAttribute("courses", courses.findAll());

    m.addAttribute(
            "feedbacks",
            feedbacks.findByStudentEmailOrderBySubmittedAtDesc(email)
    );

    return "student";
  }

  // SUBMIT FEEDBACK AND RUN PYTHON AI ANALYSIS
  @PostMapping("/feedback")
  public String submitFeedback(
          @RequestParam Long courseId,
          @RequestParam int rating,
          @RequestParam(required = false) String comments,
          HttpSession s) {

    if (!"STUDENT".equals(s.getAttribute("role"))) {
      return "redirect:/login";
    }

    if (rating < 1 || rating > 5) {
      return "redirect:/student";
    }

    Course course = courses.findById(courseId).orElse(null);

    if (course == null) {
      return "redirect:/student";
    }

    Feedback feedback = new Feedback();

    feedback.setStudentEmail((String) s.getAttribute("email"));
    feedback.setCourse(course);
    feedback.setRating(rating);
    feedback.setComments(comments);

    // Save feedback first
    feedbacks.save(feedback);

    // Python AI analysis
    if (comments != null && comments.trim().length() >= 2) {
      try {

        Map<?, ?> analysis = pythonAi.analyzeFeedback(
                comments.trim(),
                course.getName()
        );

        feedback.setSentiment(
                (String) analysis.get("sentiment")
        );

        feedback.setEmotion(
                (String) analysis.get("emotion")
        );

        feedback.setCategory(
                (String) analysis.get("category")
        );

        feedback.setImprovementSuggestion(
                (String) analysis.get("improvement_suggestion")
        );

        feedbacks.save(feedback);

      } catch (Exception e) {
        System.err.println(
                "Python AI service error: " + e.getMessage()
        );
      }
    }

    return "redirect:/student";
  }

  // FACULTY DASHBOARD
  @GetMapping("/faculty")
  public String faculty(Model m, HttpSession s) {

    if (!"FACULTY".equals(s.getAttribute("role"))) {
      return "redirect:/login";
    }

    m.addAttribute(
            "feedbacks",
            feedbacks.findByCourseFacultyEmailOrderBySubmittedAtDesc(
                    (String) s.getAttribute("email")
            )
    );

    return "faculty";
  }

  // ADVANCED ADMIN ANALYTICS DASHBOARD
  @GetMapping("/admin")
  public String admin(Model m, HttpSession s) {

    if (!"ADMIN".equals(s.getAttribute("role"))) {
      return "redirect:/login";
    }

    List<Feedback> allFeedback = feedbacks.findAll();
    List<Course> allCourses = courses.findAll();

    List<?> allUsers = users.findAll();

    // BASIC STATISTICS
    long totalFeedback = allFeedback.size();
    long totalCourses = allCourses.size();

    long totalStudents = users.findAll()
            .stream()
            .filter(u -> "STUDENT".equals(u.getRole()))
            .count();

    long totalFaculty = users.findAll()
            .stream()
            .filter(u -> "FACULTY".equals(u.getRole()))
            .count();

    double averageRating = allFeedback.stream()
            .mapToInt(Feedback::getRating)
            .average()
            .orElse(0.0);

    // OVERALL STAR DISTRIBUTION
    Map<String, Long> ratingCounts = new LinkedHashMap<>();

    for (int star = 1; star <= 5; star++) {

      final int currentStar = star;

      long count = allFeedback.stream()
              .filter(f -> f.getRating() == currentStar)
              .count();

      ratingCounts.put(star + " Star", count);
    }

    // COURSE-WISE FEEDBACK ANALYTICS
    Map<String, Long> courseFeedbackCounts =
            new LinkedHashMap<>();

    Map<String, Double> courseFeedbackPercentages =
            new LinkedHashMap<>();

    Map<String, Map<String, Long>> courseRatingCounts =
            new LinkedHashMap<>();

    Map<String, Double> courseAverageRatings =
            new LinkedHashMap<>();

    for (Course course : allCourses) {

      List<Feedback> courseFeedback = allFeedback.stream()
              .filter(f -> f.getCourse() != null)
              .filter(f -> Objects.equals(
                      f.getCourse().getId(),
                      course.getId()
              ))
              .toList();

      long count = courseFeedback.size();

      courseFeedbackCounts.put(course.getName(), count);

      double percentage = totalFeedback == 0
              ? 0.0
              : (count * 100.0 / totalFeedback);

      courseFeedbackPercentages.put(
              course.getName(),
              roundValue(percentage)
      );

      // STAR BREAKDOWN FOR EACH COURSE
      Map<String, Long> starCounts = new LinkedHashMap<>();

      for (int star = 1; star <= 5; star++) {

        final int currentStar = star;

        long starCount = courseFeedback.stream()
                .filter(f -> f.getRating() == currentStar)
                .count();

        starCounts.put(star + " Star", starCount);
      }

      courseRatingCounts.put(
              course.getName(),
              starCounts
      );

      double courseAverage = courseFeedback.stream()
              .mapToInt(Feedback::getRating)
              .average()
              .orElse(0.0);

      courseAverageRatings.put(
              course.getName(),
              roundValue(courseAverage)
      );
    }

    // AI SENTIMENT ANALYTICS
    Map<String, Long> sentimentCounts = new LinkedHashMap<>();

    sentimentCounts.put("Positive", 0L);
    sentimentCounts.put("Negative", 0L);
    sentimentCounts.put("Neutral", 0L);

    long unanalyzedFeedback = 0;

    for (Feedback feedback : allFeedback) {

      String sentiment = feedback.getSentiment();

      if (sentiment != null &&
              sentimentCounts.containsKey(sentiment)) {

        sentimentCounts.put(
                sentiment,
                sentimentCounts.get(sentiment) + 1
        );

      } else {

        unanalyzedFeedback++;
      }
    }

    long analyzedFeedback = totalFeedback - unanalyzedFeedback;

    Map<String, Double> sentimentPercentages =
            new LinkedHashMap<>();

    for (Map.Entry<String, Long> entry :
            sentimentCounts.entrySet()) {

      double percentage = analyzedFeedback == 0
              ? 0.0
              : entry.getValue() * 100.0 / analyzedFeedback;

      sentimentPercentages.put(
              entry.getKey(),
              roundValue(percentage)
      );
    }

    // COURSE PERFORMANCE HIGHLIGHTS
    String highestRatedCourse = "N/A";
    String mostReviewedCourse = "N/A";

    double highestAverage = -1.0;
    long highestFeedbackCount = -1;

    for (Course course : allCourses) {

      double avg = courseAverageRatings.get(course.getName());

      long count = courseFeedbackCounts.get(course.getName());

      if (count > 0 && avg > highestAverage) {
        highestAverage = avg;
        highestRatedCourse = course.getName();
      }

      if (count > highestFeedbackCount) {
        highestFeedbackCount = count;
        mostReviewedCourse = course.getName();
      }
    }

    // SEND ALL DATA TO THYMELEAF
    m.addAttribute("feedbacks", allFeedback);
    m.addAttribute("courses", allCourses);

    m.addAttribute("totalFeedback", totalFeedback);
    m.addAttribute("totalCourses", totalCourses);
    m.addAttribute("totalStudents", totalStudents);
    m.addAttribute("totalFaculty", totalFaculty);

    m.addAttribute("averageRating", roundValue(averageRating));

    m.addAttribute("ratingCounts", ratingCounts);

    m.addAttribute(
            "courseFeedbackCounts",
            courseFeedbackCounts
    );

    m.addAttribute(
            "courseFeedbackPercentages",
            courseFeedbackPercentages
    );

    m.addAttribute(
            "courseRatingCounts",
            courseRatingCounts
    );

    m.addAttribute(
            "courseAverageRatings",
            courseAverageRatings
    );

    m.addAttribute("sentimentCounts", sentimentCounts);

    m.addAttribute(
            "sentimentPercentages",
            sentimentPercentages
    );

    m.addAttribute("analyzedFeedback", analyzedFeedback);
    m.addAttribute("unanalyzedFeedback", unanalyzedFeedback);

    m.addAttribute("highestRatedCourse", highestRatedCourse);
    m.addAttribute("mostReviewedCourse", mostReviewedCourse);

    return "admin";
  }

  // ROUND DECIMAL VALUES
  private double roundValue(double value) {
    return Math.round(value * 100.0) / 100.0;
  }

  // ADD COURSE
  @PostMapping("/admin/course")
  public String addCourse(
          @RequestParam String code,
          @RequestParam String name,
          @RequestParam(required = false) String facultyEmail,
          HttpSession s) {

    if (!"ADMIN".equals(s.getAttribute("role"))) {
      return "redirect:/login";
    }

    Course course = new Course();

    course.setCode(code);
    course.setName(name);
    course.setFacultyEmail(facultyEmail);

    courses.save(course);

    return "redirect:/admin";
  }

  // LOGOUT
  @GetMapping("/logout")
  public String logout(HttpSession s) {

    s.invalidate();

    return "redirect:/login";
  }
}