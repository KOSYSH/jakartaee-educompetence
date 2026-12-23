package ma.ens.educompetence.config;

import jakarta.servlet.DispatcherType;
import ma.ens.educompetence.security.CompteDetailsService;
import ma.ens.educompetence.security.SessionCompteFilter;
import ma.ens.educompetence.service.AccountService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, CompteDetailsService comptes) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/login", "/css/**", "/vendor/**", "/js/**").permitAll()
                        .requestMatchers("/comptes", "/comptes/**").hasRole("ADMIN")
                        .anyRequest().hasAnyRole("ADMIN", "ENSEIGNANT"))
                .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .addFilterBefore(new SessionCompteFilter(comptes), AuthorizationFilter.class)
                .build();
    }

    @Bean
    ApplicationRunner initialiserAdministrateur(AccountService comptes,
                                                @Value("${EDU_ADMIN_USERNAME:admin}") String username,
                                                @Value("${EDU_ADMIN_PASSWORD:}") String password) {
        return args -> comptes.initialiser(username, password);
    }
}
