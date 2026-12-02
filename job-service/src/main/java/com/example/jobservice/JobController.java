package com.example.jobservice;
import jakarta.validation.Valid; import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus; import java.util.List;
@RestController @RequestMapping("/api/jobs")
public class JobController {
 private final JobRepository repo; public JobController(JobRepository repo){this.repo=repo;}
 public record CreateJobRequest(@NotNull Long companyId,@NotBlank String title,@NotBlank String description,String location,String employmentType){}
 @PostMapping public Job create(@Valid @RequestBody CreateJobRequest r){return repo.save(new Job(r.companyId(),r.title(),r.description(),r.location(),r.employmentType()));}
 @GetMapping public List<Job> all(@RequestParam(required=false) Long companyId){return companyId==null?repo.findAll():repo.findByCompanyId(companyId);}
 @GetMapping("/{id}") public Job get(@PathVariable Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Job not found"));}
}
