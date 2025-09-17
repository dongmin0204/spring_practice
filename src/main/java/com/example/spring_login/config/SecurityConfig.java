package com.example.spring_login.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import com.example.spring_login.member.repository.MemberRepository;
import com.example.spring_login.auth.jwt.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final MemberRepository memberRepository;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(MemberRepository memberRepository, JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.memberRepository = memberRepository;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
	}
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
			.csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth -> auth
                .requestMatchers("/h2-console/**", "/", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/auth/signup", "/auth/login", "/auth/refresh").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/boards/**").permitAll()
                .anyRequest().authenticated()
			)
			.headers(headers -> headers.frameOptions(frame -> frame.disable()))
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
		UserDetails admin = User
			.withUsername("admin")
			.password(passwordEncoder.encode("admin"))
			.roles("ADMIN")
			.build();

		UserDetailsService dbBacked = username -> memberRepository.findByEmail(username)
			.map(m -> User.withUsername(m.getEmail()).password(m.getPassword()).roles("USER").build())
			.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		return new InMemoryUserDetailsManager(admin) {
			@Override
			public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
				if ("admin".equals(username)) {
					return super.loadUserByUsername(username);
				}
				return dbBacked.loadUserByUsername(username);
			}
		};
	}
}
