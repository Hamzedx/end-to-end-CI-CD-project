package com.example.userservice;
import jakarta.persistence.*;
@Entity @Table(name="users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String fullName;
 @Column(nullable=false, unique=true) private String email;
 private String title;
 protected User() {}
 public User(String fullName,String email,String title){this.fullName=fullName;this.email=email;this.title=title;}
 public Long getId(){return id;} public String getFullName(){return fullName;}
 public String getEmail(){return email;} public String getTitle(){return title;}
}
