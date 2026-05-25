package tn.esprit.projetpidev.jwt;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String ROLE_ADMIN           = "ADMIN";
    private static final String ROLE_PROVIDER        = "EQUIPEMENTPROVIEDERS";
    private static final String ROLE_AGENT           = "DELIVERYAGENT";
    private static final String ROLE_COMPERS         = "COMPERS";
    private static final String ROLE_GUIDE           = "GUIDE";
    private static final String ROLE_COACH           = "COACH";
    private static final String ROLE_SPONSORS        = "SPONSORS";
    private static final String ROLE_PARTENERS       = "PARTENERS";
    private static final String ROLE_OWNERS          = "COMPSITEOWNERS";
    private static final String ROLE_MANAGER         = "CAMPSITEMANAGER";
    private static final String URL_EQUIPMENT_ID     = "/api/marketplace/equipment/{id}";
    private static final String URL_CATEGORY_ID      = "/api/marketplace/categories/{id}";
    private static final String URL_ORDER_ITEM_ID    = "/api/marketplace/order-items/{itemId}";
    private static final String URL_VEHICLE_ID       = "/api/delivery/vehicles/{id}";
    private static final String URL_DELIVERY_ITEMS   = "/api/delivery/delivery-items/**";
    private static final String URL_DELIVERY_RATINGS = "/api/delivery/ratings/**";
    private static final String ROLE_EVENT_ORGANIZER = "EVENT_ORGANIZER";
    private static final String EVENTS_PATTERN = "/events/**";

    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(passwordEncoder);
        provider.setUserDetailsService(userDetailsService);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of(
                "Authorization", "Content-Type", "Accept", "X-Requested-With"
        ));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(Boolean.TRUE);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(auth -> auth

                        // â”€â”€ Swagger / OpenAPI â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/api-docs/**",
                                "/api-docs.yaml",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // â”€â”€ Authentication â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers("/auth/register", "/auth/login", "/auth/me",
                                "/auth/users/search", "/auth/forgot-password",
                                "/auth/reset-password").permitAll()
                        .requestMatchers(HttpMethod.GET,    "/auth/profile/agents").hasRole(ROLE_ADMIN)
                        .requestMatchers("/auth/profile/**").authenticated()
                        .requestMatchers(HttpMethod.PUT,    "/auth/profile/camper").hasRole(ROLE_COMPERS)
                        .requestMatchers(HttpMethod.PUT,    "/auth/profile/campsite-owner").hasRole(ROLE_OWNERS)
                        .requestMatchers(HttpMethod.PUT,    "/auth/profile/campsite-owner/*/verify").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.PUT,    "/auth/profile/guide").hasRole(ROLE_GUIDE)
                        .requestMatchers(HttpMethod.PUT,    "/auth/profile/guide/*/verify").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.PUT,    "/auth/profile/coach").hasRole(ROLE_COACH)
                        .requestMatchers(HttpMethod.PUT,    "/auth/profile/coach/*/verify").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.PUT,    "/auth/profile/sponsor").hasRole(ROLE_SPONSORS)
                        .requestMatchers(HttpMethod.PUT,    "/auth/profile/partner").hasRole(ROLE_PARTENERS)
                        .requestMatchers(HttpMethod.PUT,    "/auth/profile/campsite-manager").hasRole(ROLE_MANAGER)
                        .requestMatchers(HttpMethod.GET,    "/auth/profile/provider/warehouses").hasAnyRole(ROLE_PROVIDER, ROLE_ADMIN)
                        .requestMatchers(HttpMethod.GET,    "/auth/profile/provider/*/warehouses").authenticated()
                        .requestMatchers(HttpMethod.POST,   "/auth/profile/provider/warehouses").hasRole(ROLE_PROVIDER)
                        .requestMatchers(HttpMethod.PUT,    "/auth/profile/provider/warehouses/*").hasAnyRole(ROLE_PROVIDER, ROLE_ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/auth/profile/provider/warehouses/*").hasAnyRole(ROLE_PROVIDER, ROLE_ADMIN)
                        // â”€â”€ Bookings â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                                .requestMatchers(HttpMethod.GET,    "/bookings", "/bookings/**").authenticated()
                                .requestMatchers(HttpMethod.POST,   "/bookings").authenticated()
                                .requestMatchers(HttpMethod.DELETE, "/bookings/**").authenticated()
                        // â”€â”€ Equipment â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(HttpMethod.GET,
                                "/api/marketplace/equipment",
                                URL_EQUIPMENT_ID,
                                "/api/marketplace/equipment/search",
                                "/api/marketplace/equipment/category/{id}",
                                "/api/marketplace/equipment/owner/{id}",
                                "/api/marketplace/equipment/{eqId}/unavailable-periods",
                                "/api/marketplace/equipment/{eqId}/blocked-periods"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST,   "/api/marketplace/equipment").hasAnyRole(ROLE_PROVIDER, ROLE_ADMIN)
                        .requestMatchers(HttpMethod.PUT,    URL_EQUIPMENT_ID).hasAnyRole(ROLE_PROVIDER, ROLE_ADMIN)
                        .requestMatchers(HttpMethod.DELETE, URL_EQUIPMENT_ID).hasAnyRole(ROLE_PROVIDER, ROLE_ADMIN)

                        // â”€â”€ Equipment Categories â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(HttpMethod.GET,
                                "/api/marketplace/categories",
                                URL_CATEGORY_ID
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST,   "/api/marketplace/categories").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.PUT,    URL_CATEGORY_ID).hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.DELETE, URL_CATEGORY_ID).hasRole(ROLE_ADMIN)

                        // â”€â”€ Reviews â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(HttpMethod.GET,
                                "/api/marketplace/reviews/equipment/{id}",
                                "/api/marketplace/reviews/user/{id}"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET,    "/api/marketplace/reviews").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.POST,   "/api/marketplace/reviews").authenticated()
                        .requestMatchers(HttpMethod.PUT,    "/api/marketplace/reviews/{id}").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/marketplace/reviews/{id}").authenticated()

                        // â”€â”€ Orders â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(HttpMethod.GET,    "/api/marketplace/orders").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.GET,    "/api/marketplace/orders/my").authenticated()
                        .requestMatchers(HttpMethod.GET,    "/api/marketplace/orders/status/{status}").hasAnyRole(ROLE_ADMIN, ROLE_PROVIDER)
                        .requestMatchers(HttpMethod.GET,    "/api/marketplace/orders/{id}").authenticated()
                        .requestMatchers(HttpMethod.POST,   "/api/marketplace/orders").authenticated()
                        .requestMatchers(HttpMethod.POST,   "/api/marketplace/orders/{id}/coupon").authenticated()
                        .requestMatchers(HttpMethod.PUT,    "/api/marketplace/orders/{id}/status").hasAnyRole(ROLE_ADMIN, ROLE_PROVIDER)
                        .requestMatchers(HttpMethod.DELETE, "/api/marketplace/orders/{id}").authenticated()

                        // â”€â”€ Order Items â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(HttpMethod.GET,    URL_ORDER_ITEM_ID).authenticated()
                        .requestMatchers(HttpMethod.GET,    "/api/marketplace/order-items/order/{orderId}").authenticated()
                        .requestMatchers(HttpMethod.GET,    "/api/marketplace/order-items/equipment/{equipmentId}").hasAnyRole(ROLE_ADMIN, ROLE_PROVIDER)
                        .requestMatchers(HttpMethod.POST,   "/api/marketplace/order-items/order/{orderId}").authenticated()
                        .requestMatchers(HttpMethod.PUT,    URL_ORDER_ITEM_ID).authenticated()
                        .requestMatchers(HttpMethod.DELETE, URL_ORDER_ITEM_ID).authenticated()

                        // â”€â”€ Payments â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(HttpMethod.GET,    "/api/marketplace/payments").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.GET,    "/api/marketplace/payments/{id}").authenticated()
                        .requestMatchers(HttpMethod.POST,   "/api/marketplace/payments").authenticated()
                        .requestMatchers(HttpMethod.PUT,    "/api/marketplace/payments/{id}/complete").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.PUT,    "/api/marketplace/payments/{id}/refund").hasRole(ROLE_ADMIN)

                        // â”€â”€ Coupons â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers("/api/marketplace/coupons", "/api/marketplace/coupons/**").hasRole(ROLE_ADMIN)

                        // â”€â”€ Vehicles â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(HttpMethod.GET,    "/api/delivery/vehicles/available").permitAll()
                        .requestMatchers(HttpMethod.GET,    "/api/delivery/vehicles").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.GET,    "/api/delivery/vehicles/my").hasRole(ROLE_AGENT)
                        .requestMatchers(HttpMethod.GET,    "/api/delivery/vehicles/owner/{id}").hasAnyRole(ROLE_AGENT, ROLE_ADMIN)
                        .requestMatchers(HttpMethod.GET,    URL_VEHICLE_ID).authenticated()
                        .requestMatchers(HttpMethod.POST,   "/api/delivery/vehicles").hasRole(ROLE_AGENT)
                        .requestMatchers(HttpMethod.PUT,    URL_VEHICLE_ID).hasAnyRole(ROLE_AGENT, ROLE_ADMIN)
                        .requestMatchers(HttpMethod.PUT,    "/api/delivery/vehicles/{id}/verify").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.PUT,    "/api/delivery/vehicles/{id}/availability").hasAnyRole(ROLE_AGENT, ROLE_ADMIN)
                        .requestMatchers(HttpMethod.DELETE, URL_VEHICLE_ID).hasAnyRole(ROLE_AGENT, ROLE_ADMIN)

                        // â”€â”€ Deliveries â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(HttpMethod.GET,    "/api/delivery/deliveries").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.GET,    "/api/delivery/deliveries/my").authenticated()
                        .requestMatchers(HttpMethod.GET,    "/api/delivery/deliveries/available").hasRole(ROLE_AGENT)
                        .requestMatchers(HttpMethod.GET,    "/api/delivery/deliveries/agent").hasRole(ROLE_AGENT)
                        .requestMatchers(HttpMethod.GET,    "/api/delivery/deliveries/status/{status}").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.GET,    "/api/delivery/deliveries/vehicle/{vehicleId}").hasAnyRole(ROLE_AGENT, ROLE_ADMIN)
                        .requestMatchers(HttpMethod.GET,    "/api/delivery/deliveries/by-order/{orderId}").authenticated()
                        .requestMatchers(HttpMethod.GET,    "/api/delivery/deliveries/{id}").authenticated()
                        .requestMatchers(HttpMethod.POST,   "/api/delivery/deliveries").authenticated()
                        .requestMatchers(HttpMethod.PUT,    "/api/delivery/deliveries/{id}/claim").hasRole(ROLE_AGENT)
                        .requestMatchers(HttpMethod.PUT,    "/api/delivery/deliveries/{id}/assign").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.PUT,    "/api/delivery/deliveries/{id}/status").hasAnyRole(ROLE_AGENT, ROLE_ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/delivery/deliveries/{id}").hasRole(ROLE_ADMIN)

                        // â”€â”€ Delivery Items â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(HttpMethod.GET,    URL_DELIVERY_ITEMS).authenticated()
                        .requestMatchers(HttpMethod.POST,   URL_DELIVERY_ITEMS).authenticated()
                        .requestMatchers(HttpMethod.PUT,    URL_DELIVERY_ITEMS).authenticated()
                        .requestMatchers(HttpMethod.DELETE, URL_DELIVERY_ITEMS).authenticated()

                        // â”€â”€ Delivery Ratings â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(HttpMethod.GET,    URL_DELIVERY_RATINGS).authenticated()
                        .requestMatchers(HttpMethod.POST,   URL_DELIVERY_RATINGS).authenticated()
                        .requestMatchers(HttpMethod.PUT,    URL_DELIVERY_RATINGS).authenticated()
                        .requestMatchers(HttpMethod.DELETE, URL_DELIVERY_RATINGS).authenticated()

                        // â”€â”€ Categories / Posts (public read) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(HttpMethod.GET,    "/categories", "/categories/**").permitAll()
                        .requestMatchers(HttpMethod.GET,    "/posts", "/posts/**").permitAll()

                        // â”€â”€ Events â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
                        .requestMatchers(HttpMethod.GET,    "/events", EVENTS_PATTERN).hasAnyRole(ROLE_ADMIN, ROLE_EVENT_ORGANIZER, ROLE_COMPERS)
                        .requestMatchers(HttpMethod.POST,   "/events", EVENTS_PATTERN).hasAnyRole(ROLE_ADMIN, ROLE_EVENT_ORGANIZER)
                        .requestMatchers(HttpMethod.PUT,    EVENTS_PATTERN).hasAnyRole(ROLE_ADMIN, ROLE_EVENT_ORGANIZER)
                        .requestMatchers(HttpMethod.DELETE, EVENTS_PATTERN).hasAnyRole(ROLE_ADMIN, ROLE_EVENT_ORGANIZER)

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}





