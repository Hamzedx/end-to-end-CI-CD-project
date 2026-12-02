package com.example.companyservice;
import jakarta.validation.Valid; import jakarta.validation.constraints.Email; import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus; import java.util.List;
@RestController @RequestMapping("/api/companies")
public class CompanyController {
 private final CompanyRepository repo; public CompanyController(CompanyRepository repo){this.repo=repo;}
 public record CreateCompanyRequest(@NotBlank String name,@Email @NotBlank String email,String website,String description){}
 @PostMapping public Company create(@Valid @RequestBody CreateCompanyRequest r){return repo.save(new Company(r.name(),r.email(),r.website(),r.description()));}
 @GetMapping public List<Company> all(){return repo.findAll();}
 @GetMapping("/{id}") public Company get(@PathVariable Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Company not found"));}
}
