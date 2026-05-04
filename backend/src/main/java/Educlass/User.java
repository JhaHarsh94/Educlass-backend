package Educlass;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Collection;
import java.util.Set;
import java.util.HashSet;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
@Entity
@Setter
@Getter
@ToString
public class User implements UserDetails{
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message="Name cannot be blank")
    @Size(min=3,message="Name must be at least 3 character long")
    private String name;

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email format is invalid") // Email ka format check karega
    @Size(min = 11, message = "Email must be at least 11 characters long")
    private String username;

    @Column(length=60)
    @NotBlank(message = "Password cannot be blank")
    
    @Pattern(regexp = ".*[A-Z].*", message = "Password must contain one uppercase letter")
    @Pattern(regexp = ".*[0-9].*", message = "Password must contain one number")
    @Pattern(regexp = ".*[^A-Za-z0-9].*", message = "Password must contain one special character")
    private String password;


    @NotBlank(message = "Phone cannot be blank")
    @Size(min = 10, max = 10, message = "Phone number must be exactly 10 digits")
    @Pattern(regexp = "^[1-9][0-9]{9}$", message = "Phone number cannot start with 0 and must be 10 digits")
    private String phone;

    private String roles;
    public User(){}

    // this method is called by authentication manager to load the roles during checking roles
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();

        // 2. Apni role string se logic lagayein

        if (this.roles != null) {
            if (this.roles.contains("1")) {
                authorities.add(new SimpleGrantedAuthority("ROLE_STUDENT"));
            }
            if (this.roles.contains("2")) {
                authorities.add(new SimpleGrantedAuthority("ROLE_TEACHER"));
            }
            if (this.roles.contains("3")) {
                authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
            }
        }
        return authorities;
    }
}
