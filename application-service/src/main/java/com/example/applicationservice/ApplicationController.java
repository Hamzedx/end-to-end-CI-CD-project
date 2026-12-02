package com.example.applicationservice;
import org.springframework.beans.factory.annotation.Value; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import org.springframework.web.client.RestClient; import org.springframework.web.server.ResponseStatusException; import java.util.List;
@RestController @RequestMapping("/api/applications")
public class ApplicationController {
 private final JobApplicationRepository repo; private final RestClient client; private final String usersUrl,jobsUrl;
 public ApplicationController(JobApplicationRepository repo,RestClient.Builder builder,
   @Value("${services.users-url:http://localhost:8081}") String usersUrl,
   @Value("${services.jobs-url:http://localhost:8083}") String jobsUrl){
  this.repo=repo; this.client=builder.build(); this.usersUrl=usersUrl; this.jobsUrl=jobsUrl;
 }
 public record CreateApplicationRequest(Long userId,Long jobId){}
 @PostMapping public JobApplication apply(@RequestBody CreateApplicationRequest r){
  if(r.userId()==null||r.jobId()==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"userId and jobId are required");
  try {client.get().uri(usersUrl+"/api/users/"+r.userId()).retrieve().toBodilessEntity();}
  catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"User does not exist or User Service is unavailable");}
  try {client.get().uri(jobsUrl+"/api/jobs/"+r.jobId()).retrieve().toBodilessEntity();}
  catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Job does not exist or Job Service is unavailable");}
  return repo.save(new JobApplication(r.jobId(),r.userId()));
 }
 @GetMapping public List<JobApplication> all(@RequestParam(required=false) Long userId,@RequestParam(required=false) Long jobId){
  if(userId!=null)return repo.findByUserId(userId); if(jobId!=null)return repo.findByJobId(jobId); return repo.findAll();
 }
 @PatchMapping("/{id}/status") public JobApplication updateStatus(@PathVariable Long id,@RequestParam String status){
  if(!List.of("SUBMITTED","IN_REVIEW","ACCEPTED","REJECTED").contains(status)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid status");
  JobApplication a=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Application not found")); a.setStatus(status); return repo.save(a);
 }
}
