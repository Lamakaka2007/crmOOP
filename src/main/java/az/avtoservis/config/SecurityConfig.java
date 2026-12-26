package az.avtoservis.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

/** Kim hansı səhifəni aça bilər. CSRF qorunması Spring Security-də susmaya görə açıqdır. */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    /** showroom.html-dəki importmap sətrinin SHA-256 izi: başqa heç bir sətiriçi skript işləmir. */
    public static final String IMPORT_MAP_HASH = "sha256-RfU8/ZWMgxTzZCkRXoS7CDdHc2h69Ho+ArZbHyM2pUk=";
    private static final String CSP = "default-src 'self'; script-src 'self' '" + IMPORT_MAP_HASH + "'; "
            + "img-src 'self' data: https://tile.openstreetmap.org; "
            + "style-src 'self' 'unsafe-inline'; object-src 'none'; base-uri 'self'; frame-ancestors 'none'";

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/login", "/register", "/t/**", "/map", "/api/workshops",
                                "/showroom/**",
                                "/css/**", "/js/**", "/img/**", "/models/**", "/webjars/**", "/error").permitAll()
                        .requestMatchers("/report", "/team").hasRole("OWNER")
                        .requestMatchers("/stock/**", "/cars/**", "/debts", "/orders/new")
                        .hasAnyRole("OWNER", "ADMIN")
                        .anyRequest().authenticated())
                .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true))
                .logout(l -> l.logoutSuccessUrl("/login?logout"))
                .headers(h -> h
                        .contentSecurityPolicy(c -> c.policyDirectives(CSP))
                        // müştəri linkinin tokeni başqa saytlara getməsin
                        .referrerPolicy(r -> r.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)))
                .build();
    }
}
