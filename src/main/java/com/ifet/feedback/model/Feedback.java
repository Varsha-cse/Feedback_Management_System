package com.ifet.feedback.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Feedback {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String studentEmail;

  @ManyToOne(optional = false)
  private Course course;

  @Column(nullable = false)
  private int rating;

  @Column(length = 1500)
  private String comments;

  private LocalDateTime submittedAt = LocalDateTime.now();

  // AI Analysis Fields
  private String sentiment;

  private String emotion;

  private String category;

  @Column(length = 1000)
  private String improvementSuggestion;

  // Getters and Setters

  public Long getId() {
    return id;
  }

  public String getStudentEmail() {
    return studentEmail;
  }

  public void setStudentEmail(String studentEmail) {
    this.studentEmail = studentEmail;
  }

  public Course getCourse() {
    return course;
  }

  public void setCourse(Course course) {
    this.course = course;
  }

  public int getRating() {
    return rating;
  }

  public void setRating(int rating) {
    this.rating = rating;
  }

  public String getComments() {
    return comments;
  }

  public void setComments(String comments) {
    this.comments = comments;
  }

  public LocalDateTime getSubmittedAt() {
    return submittedAt;
  }

  public String getSentiment() {
    return sentiment;
  }

  public void setSentiment(String sentiment) {
    this.sentiment = sentiment;
  }

  public String getEmotion() {
    return emotion;
  }

  public void setEmotion(String emotion) {
    this.emotion = emotion;
  }

  public String getCategory() {
    return category;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  public String getImprovementSuggestion() {
    return improvementSuggestion;
  }

  public void setImprovementSuggestion(String improvementSuggestion) {
    this.improvementSuggestion = improvementSuggestion;
  }
}