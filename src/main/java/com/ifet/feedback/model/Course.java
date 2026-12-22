package com.ifet.feedback.model;
import jakarta.persistence.*;
@Entity
public class Course {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false, unique=true) private String code;
  @Column(nullable=false) private String name;
  private String facultyEmail;
  public Long getId(){return id;} public String getCode(){return code;} public void setCode(String v){code=v;}
  public String getName(){return name;} public void setName(String v){name=v;}
  public String getFacultyEmail(){return facultyEmail;} public void setFacultyEmail(String v){facultyEmail=v;}
}
