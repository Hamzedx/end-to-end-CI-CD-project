package com.example.companyservice;
import jakarta.persistence.*;
@Entity @Table(name="companies")
public class Company {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name;
 @Column(nullable=false,unique=true) private String email;
 private String website; private String description;
 protected Company(){}
 public Company(String name,String email,String website,String description){this.name=name;this.email=email;this.website=website;this.description=description;}
 public Long getId(){return id;} public String getName(){return name;} public String getEmail(){return email;} public String getWebsite(){return website;} public String getDescription(){return description;}
}
