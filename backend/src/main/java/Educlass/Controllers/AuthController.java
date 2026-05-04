package Educlass.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import Educlass.AuthService;
import Educlass.LoginRequest;
import Educlass.LoginResponse;
import Educlass.User;
import Educlass.UserRepo;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@RestController
@RequestMapping("/auth")
// @CrossOrigin(origins = {"http://localhost:5173", "http://192.168.1.44:5173"})
@CrossOrigin(origins = "*")
// @CrossOrigin(origins="http://localhost:5173")

public class AuthController {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private AuthService authService;//hold login functionality
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/check")
    public String getData(){
        return "demo data";
    }


    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest LoginRequest){
        System.out.println(LoginRequest.getUsername());
        System.out.println(LoginRequest.getPassword());
      return ResponseEntity.ok(authService.login(LoginRequest));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid  @RequestBody User user){
        System.out.println(user.getName());
        System.out.println(user.getPassword());
        System.out.println(user.getPhone());
        System.out.println(user.getUsername());
        User u=userRepo.getUserByUserName(user.getUsername());
        if(u!=null){
        return ResponseEntity.status(HttpStatus.CONFLICT).body("user already exist");
        }
        User u1=new User();
        
        u1.setUsername(user.getUsername());
        u1.setPassword(passwordEncoder.encode(user.getPassword()));
        u1.setName(user.getName());
        u1.setPhone(user.getPhone());
        u1.setRoles("1");
        userRepo.save(u1);
        
        log.info(user.getUsername()+" "+user.getPassword());
        
        LoginRequest lr=new LoginRequest();
        lr.setUsername(user.getUsername());
        lr.setPassword(user.getPassword());
        LoginResponse login=authService.login(lr);
        
        return ResponseEntity.ok(login);
    }

   


}
