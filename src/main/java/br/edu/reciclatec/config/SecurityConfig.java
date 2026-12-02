package br.edu.reciclatec.config;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
 @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
 return http.authorizeHttpRequests(a->a.requestMatchers("/admin/**").hasRole("ADMIN").anyRequest().permitAll()).formLogin(f->f.defaultSuccessUrl("/admin/pontos",true)).logout(l->l.logoutSuccessUrl("/")).build();
 }
}
