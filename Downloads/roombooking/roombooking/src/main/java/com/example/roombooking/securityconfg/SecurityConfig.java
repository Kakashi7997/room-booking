
package com.example.roombooking.securityconfg;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.roombooking.entity.User;
import com.example.roombooking.entity.User.Role;
import com.example.roombooking.repository.UserRepository;



@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
    @Autowired
    JwtAuthFilter jwtAuthFilter;
   
    @Bean
    public UserDetailsService userDetailsService(){
        return new UserDetailsServiceImpl();
    }
    @Bean
     public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
     }
    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder){
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        daoAuthenticationProvider.setUserDetailsService(userDetailsService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(daoAuthenticationProvider);
    }

//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//    	 return http.csrf(AbstractHttpConfigurer::disable)
//            .authorizeHttpRequests(auth ->
//                auth.requestMatchers("/authenticate", "/register").permitAll()
//                .requestMatchers("/api/rooms/**").hasAnyRole("ADMIN", "USER")
//                .requestMatchers("/api/bookings/**").hasAnyRole("ADMIN", "USER")
//                .anyRequest().authenticated()).
//                    sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                    .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class).
//       build();
//    }
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
      return  http.csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth ->
                auth.requestMatchers("/authenticate", "/register").permitAll()
                .requestMatchers("/api/rooms/**").hasAnyRole("ADMIN", "USER")
                .requestMatchers("/api/users/**").hasAnyRole("ADMIN")
                .requestMatchers("/api/bookings/**").hasAnyRole("ADMIN", "USER")
                    .anyRequest().authenticated()).
                    sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                    .build();
    }
    
   
    
    
}