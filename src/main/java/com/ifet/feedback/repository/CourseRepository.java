package com.ifet.feedback.repository;
import com.ifet.feedback.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CourseRepository extends JpaRepository<Course,Long> {}
