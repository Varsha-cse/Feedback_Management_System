package com.ifet.feedback.repository;
import com.ifet.feedback.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface FeedbackRepository extends JpaRepository<Feedback,Long> {
  List<Feedback> findByStudentEmailOrderBySubmittedAtDesc(String email);
  List<Feedback> findByCourseFacultyEmailOrderBySubmittedAtDesc(String email);
}
