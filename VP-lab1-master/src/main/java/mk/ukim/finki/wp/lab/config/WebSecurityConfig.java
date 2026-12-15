package mk.ukim.finki.wp.lab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder){
        return new InMemoryUserDetailsManager(
                User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin"))
                        .roles("ADMIN")
                        .build(),
                User.builder()
                        .username("ana.stojanova")
                        .password(passwordEncoder.encode("instr1"))
                        .roles("INSTRUCTOR")
                        .build(),
                User.builder()
                        .username("marko.petrovski")
                        .password(passwordEncoder.encode("instr2"))
                        .roles("INSTRUCTOR")
                        .build(),
                User.builder()
                        .username("elena.jovanovska")
                        .password(passwordEncoder.encode("instr3"))
                        .roles("INSTRUCTOR")
                        .build(),
                User.builder()
                        .username("user1")
                        .password(passwordEncoder.encode("user1"))
                        .roles("USER")
                        .build(),
                User.builder()
                        .username("user2")
                        .password(passwordEncoder.encode("user2"))
                        .roles("USER")
                        .build()
        );
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/", "/workshops", "/login", "/error", "/access-denied", "/css/**").permitAll()
                        .requestMatchers("/workshops/workshop-form", "/workshops/add").hasAnyRole("ADMIN", "INSTRUCTOR")
                        .requestMatchers("/workshops/workshop-form/**", "/workshops/edit/**").hasAnyRole("ADMIN", "INSTRUCTOR")
                        .requestMatchers("/workshops/delete/**").hasRole("ADMIN")
                        .requestMatchers("/registration", "/my-registrations/**").hasRole("USER")
                        .requestMatchers("/my-workshops", "/my-workshops/**").hasRole("INSTRUCTOR")
                        .requestMatchers("/h2/**", "/servlet/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2/**", "/servlet/**"))
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            boolean isInstructor = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"));
                            response.sendRedirect(isInstructor ? "/my-workshops" : "/workshops");
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));
        return http.build();
    }
}
