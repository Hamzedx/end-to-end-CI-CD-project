package com.example.jobservice;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="jobs")
public class Job {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long companyId;
 @Column(nullable=false) private String title;
 @Column(nullable=false,length=4000) private String description;
 private String location; private String employmentType;
 private Instant createdAt=Instant.now();
 protected Job(){}
 public Job(Long companyId,String title,String description,String location,String employmentType){this.companyId=companyId;this.title=title;this.description=description;this.location=location;this.employmentType=employmentType;}
 public Long getId(){return id;} public Long getCompanyId(){return companyId;} public String getTitle(){return title;} public String getDescription(){return description;} public String getLocation(){return location;} public String getEmploymentType(){return employmentType;} public Instant getCreatedAt(){return createdAt;}
}
