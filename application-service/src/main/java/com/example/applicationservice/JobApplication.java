package com.example.applicationservice;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="job_applications",uniqueConstraints=@UniqueConstraint(columnNames={"jobId","userId"}))
public class JobApplication {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long jobId; @Column(nullable=false) private Long userId;
 @Column(nullable=false) private String status="SUBMITTED"; private Instant appliedAt=Instant.now();
 protected JobApplication(){}
 public JobApplication(Long jobId,Long userId){this.jobId=jobId;this.userId=userId;}
 public Long getId(){return id;} public Long getJobId(){return jobId;} public Long getUserId(){return userId;} public String getStatus(){return status;} public Instant getAppliedAt(){return appliedAt;}
 public void setStatus(String status){this.status=status;}
}
