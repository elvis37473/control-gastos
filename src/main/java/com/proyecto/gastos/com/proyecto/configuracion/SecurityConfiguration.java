package com.proyecto.gastos.com.proyecto.configuracion;

import com.proyecto.gastos.com.proyecto.LoginView;
import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import com.proyecto.gastos.com.proyecto.repositorio.UsuarioRepository;
import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.header.writers.StaticHeadersWriter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.UserDetailsService;
import com.proyecto.gastos.com.proyecto.servicio.IntentosInicioSesionService;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UsuarioRepository usuarioRepository) {
        return nombreUsuario -> usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario)
                .map(SecurityConfiguration::crearUserDetails)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas"));
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
            UserDetailsService userDetailsService, PasswordEncoder passwordEncoder,
            IntentosInicioSesionService intentosInicioSesionService) throws Exception {
        DaoAuthenticationProvider daoProvider = new DaoAuthenticationProvider(userDetailsService);
        daoProvider.setPasswordEncoder(passwordEncoder);
        AuthenticationProvider provider = new ProveedorAutenticacionConLimite(
                daoProvider, intentosInicioSesionService);

        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/healthz",
                                "/actuator/health")
                        .permitAll())
                .with(VaadinSecurityConfigurer.vaadin(),
                configurer -> configurer.loginView(LoginView.class))
                .authenticationProvider(provider)
                .headers(headers -> headers
                        .frameOptions(frameOptions -> frameOptions.sameOrigin())
                        .referrerPolicy(referrer -> referrer
                                .policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                        .httpStrictTransportSecurity(hsts -> hsts
                                .maxAgeInSeconds(31_536_000))
                        .addHeaderWriter(new StaticHeadersWriter(
                                "Permissions-Policy",
                                "camera=(), microphone=(), geolocation=()")));
        return http.build();
    }

    private static org.springframework.security.core.userdetails.UserDetails crearUserDetails(
            Usuario usuario) {
        return User.withUsername(usuario.getNombreUsuario())
                .password(usuario.getPasswordHash())
                .roles("USER")
                .build();
    }
}
