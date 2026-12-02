package com.example.userservice;
import jakarta.validation.Valid; import jakarta.validation.constraints.Email; import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController @RequestMapping("/api/users")
public class UserController {
 private final UserRepository repo;
 public UserController(UserRepository repo){this.repo=repo;}
 public record CreateUserRequest(@NotBlank String fullName,@Email @NotBlank String email,String title){}
 @PostMapping public User create(@Valid @RequestBody CreateUserRequest r){
  if(repo.existsByEmail(r.email())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
  return repo.save(new User(r.fullName(),r.email(),r.title()));
 }
 @GetMapping public List<User> all(){return repo.findAll();}
 @GetMapping("/{id}") public User get(@PathVariable Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));}
}
