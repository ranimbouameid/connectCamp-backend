package tn.esprit.projetpidev.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import tn.esprit.projetpidev.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.projetpidev.domain.*;
import tn.esprit.projetpidev.domain.enums.Role;
import tn.esprit.projetpidev.domain.userprofile.*;
import tn.esprit.projetpidev.dto.auth.AuthResponse;
import tn.esprit.projetpidev.dto.auth.LoginRequest;
import tn.esprit.projetpidev.dto.auth.RegisterRequest;
import tn.esprit.projetpidev.repositories.*;
import tn.esprit.projetpidev.domain.userprofile.EventOrganizerProfile;
import tn.esprit.projetpidev.services.IAuthService;
import org.springframework.security.core.Authentication;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = " Auth", description = "Register and login Ã¢â‚¬â€ returns JWT token")
public class AuthController {

        private static final String KEY_ERROR = "error";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_MESSAGE = "message";
    private static final String KEY_USER_NOT_FOUND = "User not found";
    private static final String KEY_FIRST_NAME = "firstName";
    private static final String KEY_LAST_NAME = "lastName";
    private static final String KEY_PHONE_NUMBER = "phoneNumber";
    private static final String KEY_ADDRESS = "address";
    private static final String KEY_COMPANY_NAME = "companyName";
    private static final String KEY_SHOP_DESCRIPTION = "shopDescription";
    private static final String KEY_LICENSE_NUMBER = "licenseNumber";
    private static final String KEY_IS_VERIFIED = "isVerified";
    private static final String KEY_EXPERIENCE_LEVEL = "experienceLevel";
    private static final String KEY_PREFERRED_TERRAIN = "preferredTerrain";
    private static final String KEY_TOTAL_TRIPS = "totalTrips";
    private static final String KEY_BUSINESS_NAME = "businessName";
    private static final String KEY_BUSINESS_DESC = "businessDescription";
    private static final String KEY_WEBSITE_URL = "websiteUrl";
    private static final String KEY_REGION = "region";
    private static final String KEY_SPECIALIZATION = "specialization";
    private static final String KEY_YEARS_EXPERIENCE = "yearsExperience";
    private static final String KEY_LANGUAGES = "languages";
    private static final String KEY_CERT_NUMBER = "certificationNumber";
    private static final String KEY_COACHING_TYPE = "coachingType";
    private static final String KEY_CERTIFICATIONS = "certifications";
    private static final String KEY_SPONSOR_DESC = "sponsorshipDescription";
    private static final String KEY_LOGO_URL = "logoUrl";
    private static final String KEY_INDUSTRY = "industry";
    private static final String KEY_ORG_NAME = "organizationName";
    private static final String KEY_PARTNER_DESC = "partnershipDescription";
    private static final String KEY_PARTNER_TYPE = "partnerType";
    private static final String KEY_MANAGED_REGION = "managedRegion";
    private static final String KEY_MANAGER_NOTES = "managerNotes";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_PHONE_CONTACT       = "phoneContact";

    private final IAuthService authService;
    private final UserRepository userRepo;
    private final ProviderProfileRepository providerProfileRepo;
    private final AgentProfileRepository agentProfileRepo;
    private final CamperProfileRepository camperProfileRepo;
    private final CampsiteOwnerProfileRepository campsiteOwnerProfileRepo;
    private final GuideProfileRepository guideProfileRepo;
    private final CoachProfileRepository coachProfileRepo;
    private final SponsorProfileRepository sponsorProfileRepo;
    private final PartnerProfileRepository partnerProfileRepo;
    private final CampsiteManagerProfileRepository campsiteManagerProfileRepo;
    private final EventOrganizerProfileRepository eventOrganizerProfileRepo;
    private final WarehouseRepository warehouseRepo;

    // Ã¢Å“â€¦ DTO simple pour la recherche Ã¢â‚¬â€ ÃƒÂ©vite d'exposer le mot de passe

    @PostMapping("/register")
    public ResponseEntity<Object> register(@Valid @RequestBody RegisterRequest request) {
        try {
            return ResponseEntity.ok(authService.register(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(409).body(Map.of(KEY_ERROR, e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Object> forgotPassword(@RequestBody Map<String, String> body) {
        try {
            String email = body.get(KEY_EMAIL);
            authService.forgotPassword(email);
            return ResponseEntity.ok(Map.of(KEY_MESSAGE, "If this email is registered, a reset link has been sent."));
        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(Map.of(KEY_ERROR, e.getMessage()));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Object> resetPassword(@RequestBody Map<String, String> body) {
        try {
            String token = body.get("token");
            String newPassword = body.get("newPassword");
            authService.resetPassword(token, newPassword);
            return ResponseEntity.ok(Map.of(KEY_MESSAGE, "Password has been reset successfully."));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of(KEY_ERROR, "Invalid or expired token"));
        }
    }

    @PutMapping("/profile/{id}")
    public ResponseEntity<AuthResponse> updateProfile(@PathVariable Long id,
                                                      @RequestBody RegisterRequest request,
                                                      Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body(null);
        }
        User requester = userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        boolean isOwner = requester.getId().equals(id);
        boolean isAdmin = requester.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            return ResponseEntity.status(403).body(null);
        }
        // Update base profile via existing service
        AuthResponse updatedAuth = authService.updateProfile(id, request);

        // Also update new User fields directly
        User target = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        if (request.getAvatar()   != null) target.setAvatar(request.getAvatar());
        if (request.getAddress()  != null) target.setAddress(request.getAddress());
        if (request.getCity()     != null) target.setCity(request.getCity());
        userRepo.save(target);

        return ResponseEntity.ok(updatedAuth);
    }

    @GetMapping("/me")
    public ResponseEntity<Object> getMe(Authentication auth) {
        User user = userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        java.util.Map<String, Object> response = new java.util.LinkedHashMap<>();
        response.put("id",          user.getId());
        response.put(KEY_EMAIL,       user.getEmail() != null ? user.getEmail() : "");
        response.put(KEY_FIRST_NAME,   user.getFirstName() != null ? user.getFirstName() : "");
        response.put(KEY_LAST_NAME,    user.getLastName() != null ? user.getLastName() : "");
        response.put(KEY_PHONE_NUMBER, user.getPhoneNumber() != null ? user.getPhoneNumber() : "");
        response.put("avatar",      user.getAvatar() != null ? user.getAvatar() : "");
        response.put(KEY_ADDRESS,     user.getAddress() != null ? user.getAddress() : "");
        response.put("city",        user.getCity() != null ? user.getCity() : "");
        response.put("role",        user.getRole().name());

        // Attach role-specific profile if it exists
        if (user.getRole() == Role.EQUIPEMENTPROVIEDERS) {
            providerProfileRepo.findByUserId(user.getId()).ifPresent(p -> {
                response.put(KEY_COMPANY_NAME,     p.getCompanyName() != null ? p.getCompanyName() : "");
                response.put(KEY_SHOP_DESCRIPTION, p.getShopDescription() != null ? p.getShopDescription() : "");
            });
        }
        if (user.getRole() == Role.DELIVERYAGENT) {
            agentProfileRepo.findByUserId(user.getId()).ifPresent(p -> {
                response.put(KEY_LICENSE_NUMBER, p.getLicenseNumber() != null ? p.getLicenseNumber() : "");
                response.put(KEY_IS_VERIFIED,    Boolean.TRUE.equals(p.getIsVerified()));
            });
        }
        if (user.getRole() == Role.COMPERS) {
            camperProfileRepo.findByUserId(user.getId()).ifPresent(p -> {
                response.put(KEY_EXPERIENCE_LEVEL,  p.getExperienceLevel()  != null ? p.getExperienceLevel()  : "");
                response.put(KEY_PREFERRED_TERRAIN, p.getPreferredTerrain() != null ? p.getPreferredTerrain() : "");
                response.put("bio",              p.getBio()              != null ? p.getBio()              : "");
                response.put(KEY_TOTAL_TRIPS,       p.getTotalTrips()       != null ? p.getTotalTrips()       : 0);
            });
        }
        if (user.getRole() == Role.COMPSITEOWNERS) {
            campsiteOwnerProfileRepo.findByUserId(user.getId()).ifPresent(p -> {
                response.put(KEY_BUSINESS_NAME,        p.getBusinessName()        != null ? p.getBusinessName()        : "");
                response.put(KEY_BUSINESS_DESC, p.getBusinessDescription() != null ? p.getBusinessDescription() : "");
                response.put(KEY_WEBSITE_URL,          p.getWebsiteUrl()          != null ? p.getWebsiteUrl()          : "");
                response.put(KEY_REGION,              p.getRegion()              != null ? p.getRegion()              : "");
                response.put(KEY_IS_VERIFIED,          p.getIsVerified()          != null ? p.getIsVerified()          : false);
            });
        }
        if (user.getRole() == Role.GUIDE) {
            guideProfileRepo.findByUserId(user.getId()).ifPresent(p -> {
                response.put(KEY_SPECIALIZATION,     p.getSpecialization()     != null ? p.getSpecialization()     : "");
                response.put("bio",                p.getBio()                != null ? p.getBio()                : "");
                response.put(KEY_YEARS_EXPERIENCE,    p.getYearsExperience()    != null ? p.getYearsExperience()    : 0);
                response.put(KEY_LANGUAGES,          p.getLanguages()          != null ? p.getLanguages()          : "");
                response.put(KEY_CERT_NUMBER,p.getCertificationNumber()!= null ? p.getCertificationNumber(): "");
                response.put(KEY_IS_VERIFIED,         p.getIsVerified()         != null ? p.getIsVerified()         : false);
            });
        }
        if (user.getRole() == Role.COACH) {
            coachProfileRepo.findByUserId(user.getId()).ifPresent(p -> {
                response.put(KEY_COACHING_TYPE,    p.getCoachingType()    != null ? p.getCoachingType()    : "");
                response.put("bio",             p.getBio()             != null ? p.getBio()             : "");
                response.put(KEY_YEARS_EXPERIENCE, p.getYearsExperience() != null ? p.getYearsExperience() : 0);
                response.put(KEY_CERTIFICATIONS,  p.getCertifications()  != null ? p.getCertifications()  : "");
                response.put(KEY_IS_VERIFIED,      p.getIsVerified()      != null ? p.getIsVerified()      : false);
            });
        }
        if (user.getRole() == Role.SPONSORS) {
            sponsorProfileRepo.findByUserId(user.getId()).ifPresent(p -> {
                response.put(KEY_COMPANY_NAME,             p.getCompanyName()             != null ? p.getCompanyName()             : "");
                response.put(KEY_SPONSOR_DESC,  p.getSponsorshipDescription()  != null ? p.getSponsorshipDescription()  : "");
                response.put(KEY_WEBSITE_URL,              p.getWebsiteUrl()              != null ? p.getWebsiteUrl()              : "");
                response.put(KEY_LOGO_URL,                 p.getLogoUrl()                 != null ? p.getLogoUrl()                 : "");
                response.put(KEY_INDUSTRY,                p.getIndustry()                != null ? p.getIndustry()                : "");
            });
        }
        if (user.getRole() == Role.PARTENERS) {
            partnerProfileRepo.findByUserId(user.getId()).ifPresent(p -> {
                response.put(KEY_ORG_NAME,        p.getOrganizationName()        != null ? p.getOrganizationName()        : "");
                response.put(KEY_PARTNER_DESC,  p.getPartnershipDescription()  != null ? p.getPartnershipDescription()  : "");
                response.put(KEY_WEBSITE_URL,              p.getWebsiteUrl()              != null ? p.getWebsiteUrl()              : "");
                response.put(KEY_PARTNER_TYPE,             p.getPartnerType()             != null ? p.getPartnerType()             : "");
            });
        }
        if (user.getRole() == Role.CAMPSITEMANAGER) {
            campsiteManagerProfileRepo.findByUserId(user.getId()).ifPresent(p -> {
                response.put(KEY_MANAGED_REGION, p.getManagedRegion() != null ? p.getManagedRegion() : "");
                response.put(KEY_MANAGER_NOTES,  p.getManagerNotes()  != null ? p.getManagerNotes()  : "");
            });
        }
        if (user.getRole() == Role.EVENT_ORGANIZER) {
            eventOrganizerProfileRepo.findByUserId(user.getId()).ifPresent(p -> {
                response.put(KEY_ORG_NAME, p.getOrganizationName() != null ? p.getOrganizationName() : "");
                response.put("bio",              p.getBio()              != null ? p.getBio()              : "");
                response.put(KEY_SPECIALIZATION,   p.getSpecialization()   != null ? p.getSpecialization()   : "");
                response.put(KEY_WEBSITE_URL,       p.getWebsiteUrl()       != null ? p.getWebsiteUrl()       : "");
                response.put(KEY_PHONE_CONTACT,     p.getPhoneContact()     != null ? p.getPhoneContact()     : "");
                response.put(KEY_YEARS_EXPERIENCE,  p.getYearsExperience()  != null ? p.getYearsExperience()  : 0);
                response.put(KEY_IS_VERIFIED,       p.getIsVerified()       != null ? p.getIsVerified()       : false);
            });
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/search")
    public ResponseEntity<Object> searchUsers(@RequestParam String q, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body(java.util.Map.of(KEY_ERROR, "Not authenticated."));
        }
        // Get the current user so we exclude ourselves from results
        User currentUser = userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));

        String query = q.trim().toLowerCase();
        if (query.length() < 2) {
            return ResponseEntity.ok(java.util.List.of());
        }

        List<java.util.Map<String, Object>> results = userRepo.findAll().stream()
                .filter(u -> !u.getId().equals(currentUser.getId()))
                .filter(u -> {
                    String fullName = ((u.getFirstName() != null ? u.getFirstName() : "") + " " +
                            (u.getLastName()  != null ? u.getLastName()  : "")).toLowerCase();
                    String email = u.getEmail() != null ? u.getEmail().toLowerCase() : "";
                    return fullName.contains(query) || email.contains(query);
                })
                .limit(10)
                .map(u -> java.util.Map.<String, Object>of(
                        "id",        u.getId(),
                        "fullname",  (u.getFirstName() != null ? u.getFirstName() : "") + " " +
                                (u.getLastName()  != null ? u.getLastName()  : ""),
                        KEY_EMAIL,     u.getEmail() != null ? u.getEmail() : "",
                        "role",      u.getRole().name()
                ))
                .toList();

        return ResponseEntity.ok(results);
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ ADMIN: List all users Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @GetMapping("/users")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> getAllUsers() {
        java.util.List<java.util.Map<String, Object>> users = userRepo.findAll().stream()
                .map(u -> {
                    java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
                    map.put("id",          u.getId());
                    map.put(KEY_FIRST_NAME,   u.getFirstName()   != null ? u.getFirstName()   : "");
                    map.put(KEY_LAST_NAME,    u.getLastName()    != null ? u.getLastName()    : "");
                    map.put(KEY_EMAIL,       u.getEmail()       != null ? u.getEmail()       : "");
                    map.put(KEY_PHONE_NUMBER, u.getPhoneNumber() != null ? u.getPhoneNumber() : "");
                    map.put("role",        u.getRole().name());
                    map.put(KEY_ENABLED,     u.isEnabled());
                    return map;
                })
                .toList();
        return ResponseEntity.ok(users);
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ ADMIN: Update user role / details Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/users/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> adminUpdateUser(@PathVariable Long id,
                                             @RequestBody java.util.Map<String, String> body) {
        tn.esprit.projetpidev.domain.User user = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));

        if (body.containsKey(KEY_FIRST_NAME))   user.setFirstName(body.get(KEY_FIRST_NAME));
        if (body.containsKey(KEY_LAST_NAME))    user.setLastName(body.get(KEY_LAST_NAME));
        if (body.containsKey(KEY_PHONE_NUMBER)) user.setPhoneNumber(body.get(KEY_PHONE_NUMBER));
        if (body.containsKey("role") && body.get("role") != null) {
            try {
                user.setRole(Role.valueOf(body.get("role")));
            } catch (IllegalArgumentException ignored) { /* Intentionally empty - handled by Spring Security */ }
        }
        if (body.containsKey(KEY_ENABLED)) {
            user.setEnabled(Boolean.parseBoolean(body.get(KEY_ENABLED)));
        }

        userRepo.save(user);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "User updated successfully"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ ADMIN: Delete user Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @DeleteMapping("/users/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> adminDeleteUser(@PathVariable Long id) {
        if (!userRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        userRepo.deleteById(id);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "User deleted successfully"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Provider profile: get Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @GetMapping("/profile/provider/{userId}")
    public ResponseEntity<Object> getProviderProfile(@PathVariable Long userId) {
        return providerProfileRepo.findByUserId(userId)
                .map(p -> ResponseEntity.ok((Object) java.util.Map.of(
                        "id",              p.getId(),
                        KEY_USER_ID,          userId,
                        KEY_COMPANY_NAME,     p.getCompanyName() != null ? p.getCompanyName() : "",
                        KEY_SHOP_DESCRIPTION, p.getShopDescription() != null ? p.getShopDescription() : ""
                )))
                .orElse(ResponseEntity.ok(java.util.Map.of(
                        "id", 0, KEY_USER_ID, userId, KEY_COMPANY_NAME, "", KEY_SHOP_DESCRIPTION, ""
                )));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Provider profile: save Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/provider")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('EQUIPEMENTPROVIEDERS')")
    public ResponseEntity<Object> saveProviderProfile(@RequestBody java.util.Map<String, String> body,
                                                 Authentication auth) {
        User user = userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        ProviderProfile profile = providerProfileRepo.findByUserId(user.getId())
                .orElse(ProviderProfile.builder().user(user).build());
        if (body.containsKey(KEY_COMPANY_NAME))     profile.setCompanyName(body.get(KEY_COMPANY_NAME));
        if (body.containsKey(KEY_SHOP_DESCRIPTION)) profile.setShopDescription(body.get(KEY_SHOP_DESCRIPTION));
        providerProfileRepo.save(profile);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Provider profile saved"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Agent profile: get Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @GetMapping("/profile/agent/{userId}")
    public ResponseEntity<Object> getAgentProfile(@PathVariable Long userId) {
        return agentProfileRepo.findByUserId(userId)
                .map(p -> ResponseEntity.ok((Object) java.util.Map.of(
                        "id",            p.getId(),
                        KEY_USER_ID,        userId,
                        KEY_LICENSE_NUMBER, p.getLicenseNumber() != null ? p.getLicenseNumber() : "",
                        KEY_IS_VERIFIED,    Boolean.TRUE.equals(p.getIsVerified())
                )))
                .orElse(ResponseEntity.ok(java.util.Map.of(
                        "id", 0, KEY_USER_ID, userId, KEY_LICENSE_NUMBER, "", KEY_IS_VERIFIED, false
                )));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Agent profile: save Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/agent")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('DELIVERYAGENT')")
    public ResponseEntity<Object> saveAgentProfile(@RequestBody java.util.Map<String, String> body,
                                              Authentication auth) {
        User user = userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        AgentProfile profile = agentProfileRepo.findByUserId(user.getId())
                .orElse(AgentProfile.builder().user(user).build());
        if (body.containsKey(KEY_LICENSE_NUMBER)) profile.setLicenseNumber(body.get(KEY_LICENSE_NUMBER));
        agentProfileRepo.save(profile);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Agent profile saved"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Admin: verify delivery agent Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/agent/{userId}/verify")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> verifyAgent(@PathVariable Long userId) {
        AgentProfile profile = agentProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent profile not found for user " + userId));
        profile.setIsVerified(true);
        agentProfileRepo.save(profile);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Agent verified successfully"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Camper profile: save Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/camper")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('COMPERS')")
    public ResponseEntity<Object> saveCamperProfile(@RequestBody java.util.Map<String, Object> body, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        CamperProfile p = camperProfileRepo.findByUserId(user.getId()).orElse(CamperProfile.builder().user(user).build());
        if (body.containsKey(KEY_EXPERIENCE_LEVEL))  p.setExperienceLevel((String)  body.get(KEY_EXPERIENCE_LEVEL));
        if (body.containsKey(KEY_PREFERRED_TERRAIN)) p.setPreferredTerrain((String) body.get(KEY_PREFERRED_TERRAIN));
        if (body.containsKey("bio"))              p.setBio((String)              body.get("bio"));
        if (body.containsKey(KEY_TOTAL_TRIPS) && body.get(KEY_TOTAL_TRIPS) instanceof Number)
            p.setTotalTrips(((Number) body.get(KEY_TOTAL_TRIPS)).intValue());
        camperProfileRepo.save(p);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Camper profile saved"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Campsite owner profile: save Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/campsite-owner")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('COMPSITEOWNERS')")
    public ResponseEntity<Object> saveCampsiteOwnerProfile(@RequestBody java.util.Map<String, String> body, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        CampsiteOwnerProfile p = campsiteOwnerProfileRepo.findByUserId(user.getId()).orElse(CampsiteOwnerProfile.builder().user(user).build());
        if (body.containsKey(KEY_BUSINESS_NAME))        p.setBusinessName(body.get(KEY_BUSINESS_NAME));
        if (body.containsKey(KEY_BUSINESS_DESC)) p.setBusinessDescription(body.get(KEY_BUSINESS_DESC));
        if (body.containsKey(KEY_WEBSITE_URL))          p.setWebsiteUrl(body.get(KEY_WEBSITE_URL));
        if (body.containsKey(KEY_REGION))              p.setRegion(body.get(KEY_REGION));
        campsiteOwnerProfileRepo.save(p);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Campsite owner profile saved"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Guide profile: save Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/guide")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('GUIDE')")
    public ResponseEntity<Object> saveGuideProfile(@RequestBody java.util.Map<String, Object> body, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        GuideProfile p = guideProfileRepo.findByUserId(user.getId()).orElse(GuideProfile.builder().user(user).build());
        if (body.containsKey(KEY_SPECIALIZATION))      p.setSpecialization((String)      body.get(KEY_SPECIALIZATION));
        if (body.containsKey("bio"))                 p.setBio((String)                 body.get("bio"));
        if (body.containsKey(KEY_LANGUAGES))           p.setLanguages((String)           body.get(KEY_LANGUAGES));
        if (body.containsKey(KEY_CERT_NUMBER)) p.setCertificationNumber((String) body.get(KEY_CERT_NUMBER));
        if (body.containsKey(KEY_YEARS_EXPERIENCE) && body.get(KEY_YEARS_EXPERIENCE) instanceof Number)
            p.setYearsExperience(((Number) body.get(KEY_YEARS_EXPERIENCE)).intValue());
        guideProfileRepo.save(p);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Guide profile saved"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Coach profile: save Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/coach")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('COACH')")
    public ResponseEntity<Object> saveCoachProfile(@RequestBody java.util.Map<String, Object> body, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        CoachProfile p = coachProfileRepo.findByUserId(user.getId()).orElse(CoachProfile.builder().user(user).build());
        if (body.containsKey(KEY_COACHING_TYPE))    p.setCoachingType((String)    body.get(KEY_COACHING_TYPE));
        if (body.containsKey("bio"))             p.setBio((String)             body.get("bio"));
        if (body.containsKey(KEY_CERTIFICATIONS))  p.setCertifications((String)  body.get(KEY_CERTIFICATIONS));
        if (body.containsKey(KEY_YEARS_EXPERIENCE) && body.get(KEY_YEARS_EXPERIENCE) instanceof Number)
            p.setYearsExperience(((Number) body.get(KEY_YEARS_EXPERIENCE)).intValue());
        coachProfileRepo.save(p);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Coach profile saved"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Sponsor profile: save Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/sponsor")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('SPONSORS')")
    public ResponseEntity<Object> saveSponsorProfile(@RequestBody java.util.Map<String, String> body, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        SponsorProfile p = sponsorProfileRepo.findByUserId(user.getId()).orElse(SponsorProfile.builder().user(user).build());
        if (body.containsKey(KEY_COMPANY_NAME))            p.setCompanyName(body.get(KEY_COMPANY_NAME));
        if (body.containsKey(KEY_SPONSOR_DESC)) p.setSponsorshipDescription(body.get(KEY_SPONSOR_DESC));
        if (body.containsKey(KEY_WEBSITE_URL))             p.setWebsiteUrl(body.get(KEY_WEBSITE_URL));
        if (body.containsKey(KEY_LOGO_URL))                p.setLogoUrl(body.get(KEY_LOGO_URL));
        if (body.containsKey(KEY_INDUSTRY))               p.setIndustry(body.get(KEY_INDUSTRY));
        sponsorProfileRepo.save(p);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Sponsor profile saved"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Partner profile: save Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/partner")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('PARTENERS')")
    public ResponseEntity<Object> savePartnerProfile(@RequestBody java.util.Map<String, String> body, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        PartnerProfile p = partnerProfileRepo.findByUserId(user.getId()).orElse(PartnerProfile.builder().user(user).build());
        if (body.containsKey(KEY_ORG_NAME))       p.setOrganizationName(body.get(KEY_ORG_NAME));
        if (body.containsKey(KEY_PARTNER_DESC)) p.setPartnershipDescription(body.get(KEY_PARTNER_DESC));
        if (body.containsKey(KEY_WEBSITE_URL))             p.setWebsiteUrl(body.get(KEY_WEBSITE_URL));
        if (body.containsKey(KEY_PARTNER_TYPE))            p.setPartnerType(body.get(KEY_PARTNER_TYPE));
        partnerProfileRepo.save(p);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Partner profile saved"));
    }

    @PutMapping("/profile/campsite-manager")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('CAMPSITEMANAGER')")
    public ResponseEntity<Object> saveCampsiteManagerProfile(@RequestBody java.util.Map<String, String> body, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        CampsiteManagerProfile p = campsiteManagerProfileRepo.findByUserId(user.getId())
                .orElse(CampsiteManagerProfile.builder().user(user).build());
        if (body.containsKey(KEY_MANAGED_REGION)) p.setManagedRegion(body.get(KEY_MANAGED_REGION));
        if (body.containsKey(KEY_MANAGER_NOTES))  p.setManagerNotes(body.get(KEY_MANAGER_NOTES));
        campsiteManagerProfileRepo.save(p);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Campsite manager profile saved"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Admin: verify campsite owner Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/campsite-owner/{userId}/verify")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> verifyCampsiteOwner(@PathVariable Long userId) {
        CampsiteOwnerProfile p = campsiteOwnerProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Campsite owner profile not found for user " + userId));
        p.setIsVerified(true);
        campsiteOwnerProfileRepo.save(p);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Campsite owner verified"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Admin: verify guide Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/guide/{userId}/verify")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> verifyGuide(@PathVariable Long userId) {
        GuideProfile p = guideProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Guide profile not found for user " + userId));
        p.setIsVerified(true);
        guideProfileRepo.save(p);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Guide verified"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Admin: verify coach Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/coach/{userId}/verify")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> verifyCoach(@PathVariable Long userId) {
        CoachProfile p = coachProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Coach profile not found for user " + userId));
        p.setIsVerified(true);
        coachProfileRepo.save(p);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Coach verified"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Event organizer profile: get Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @GetMapping("/profile/event-organizer/{userId}")
    public ResponseEntity<Object> getEventOrganizerProfile(@PathVariable Long userId) {
        return eventOrganizerProfileRepo.findByUserId(userId)
                .map(p -> ResponseEntity.ok((Object) java.util.Map.of(
                        "id",               p.getId(),
                        KEY_USER_ID,           userId,
                        KEY_ORG_NAME, p.getOrganizationName() != null ? p.getOrganizationName() : "",
                        "bio",              p.getBio()              != null ? p.getBio()              : "",
                        KEY_SPECIALIZATION,   p.getSpecialization()   != null ? p.getSpecialization()   : "",
                        KEY_WEBSITE_URL,       p.getWebsiteUrl()       != null ? p.getWebsiteUrl()       : "",
                        KEY_PHONE_CONTACT,     p.getPhoneContact()     != null ? p.getPhoneContact()     : "",
                        KEY_YEARS_EXPERIENCE,  p.getYearsExperience()  != null ? p.getYearsExperience()  : 0,
                        KEY_IS_VERIFIED,       p.getIsVerified()       != null ? p.getIsVerified()       : false
                )))
                .orElse(ResponseEntity.ok(java.util.Map.of(
                        "id", 0, KEY_USER_ID, userId,
                        KEY_ORG_NAME, "", "bio", "", KEY_SPECIALIZATION, "",
                        KEY_WEBSITE_URL, "", KEY_PHONE_CONTACT, "", KEY_YEARS_EXPERIENCE, 0, KEY_IS_VERIFIED, false
                )));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Event organizer profile: save Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/event-organizer")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('EVENT_ORGANIZER')")
    public ResponseEntity<Object> saveEventOrganizerProfile(@RequestBody java.util.Map<String, Object> body,
                                                       Authentication auth) {
        User user = userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        EventOrganizerProfile p = eventOrganizerProfileRepo.findByUserId(user.getId())
                .orElse(EventOrganizerProfile.builder().user(user).build());
        if (body.containsKey(KEY_ORG_NAME)) p.setOrganizationName((String) body.get(KEY_ORG_NAME));
        if (body.containsKey("bio"))              p.setBio((String)              body.get("bio"));
        if (body.containsKey(KEY_SPECIALIZATION))   p.setSpecialization((String)   body.get(KEY_SPECIALIZATION));
        if (body.containsKey(KEY_WEBSITE_URL))       p.setWebsiteUrl((String)       body.get(KEY_WEBSITE_URL));
        if (body.containsKey(KEY_PHONE_CONTACT))     p.setPhoneContact((String)     body.get(KEY_PHONE_CONTACT));
        if (body.containsKey(KEY_YEARS_EXPERIENCE) && body.get(KEY_YEARS_EXPERIENCE) instanceof Number)
            p.setYearsExperience(((Number) body.get(KEY_YEARS_EXPERIENCE)).intValue());
        eventOrganizerProfileRepo.save(p);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Event organizer profile saved"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Admin: verify event organizer Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/event-organizer/{userId}/verify")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> verifyEventOrganizer(@PathVariable Long userId) {
        EventOrganizerProfile p = eventOrganizerProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Event organizer profile not found for user " + userId));
        p.setIsVerified(true);
        eventOrganizerProfileRepo.save(p);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Event organizer verified"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Warehouses: get all for logged-in provider Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @GetMapping("/profile/provider/warehouses")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('EQUIPEMENTPROVIEDERS','ADMIN')")
    public ResponseEntity<Object> getMyWarehouses(Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        return ResponseEntity.ok(
                warehouseRepo.findByProviderProfileUserId(user.getId()).stream()
                        .map(w -> java.util.Map.of(
                                "id",      w.getId(),
                                "name",    w.getName()    != null ? w.getName()    : "",
                                KEY_ADDRESS, w.getAddress() != null ? w.getAddress() : "",
                                "city",    w.getCity()    != null ? w.getCity()    : "",
                                KEY_PHONE,   w.getPhone()   != null ? w.getPhone()   : ""
                        ))
                        .toList()
        );
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Warehouses: get by userId Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @GetMapping("/profile/provider/{userId}/warehouses")
    public ResponseEntity<Object> getWarehousesByUser(@PathVariable Long userId, Authentication auth) {
        if (auth == null || !auth.isAuthenticated())
            return ResponseEntity.status(401).body(java.util.Map.of(KEY_ERROR, "Not authenticated"));
        return ResponseEntity.ok(
                warehouseRepo.findByProviderProfileUserId(userId).stream()
                        .map(w -> java.util.Map.of(
                                "id",      w.getId(),
                                "name",    w.getName()    != null ? w.getName()    : "",
                                KEY_ADDRESS, w.getAddress() != null ? w.getAddress() : "",
                                "city",    w.getCity()    != null ? w.getCity()    : "",
                                KEY_PHONE,   w.getPhone()   != null ? w.getPhone()   : ""
                        ))
                        .toList()
        );
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Warehouses: create Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PostMapping("/profile/provider/warehouses")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('EQUIPEMENTPROVIEDERS')")
    public ResponseEntity<Object> createWarehouse(@RequestBody java.util.Map<String, String> body, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        ProviderProfile profile = providerProfileRepo.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Set up your provider profile before creating a warehouse."));
        Warehouse w = Warehouse.builder()
                .name(body.get("name"))
                .address(body.get(KEY_ADDRESS))
                .city(body.get("city"))
                .phone(body.get(KEY_PHONE))
                .providerProfile(profile)
                .build();
        Warehouse saved = warehouseRepo.save(w);
        return ResponseEntity.ok(java.util.Map.of(
                "id", saved.getId(), "name", saved.getName() != null ? saved.getName() : "",
                KEY_ADDRESS, saved.getAddress() != null ? saved.getAddress() : "",
                "city", saved.getCity() != null ? saved.getCity() : "",
                KEY_PHONE, saved.getPhone() != null ? saved.getPhone() : ""
        ));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Warehouses: update Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @PutMapping("/profile/provider/warehouses/{warehouseId}")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('EQUIPEMENTPROVIEDERS','ADMIN')")
    public ResponseEntity<Object> updateWarehouse(@PathVariable Long warehouseId,
                                             @RequestBody java.util.Map<String, String> body, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        Warehouse w = warehouseRepo.findById(warehouseId).orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
        boolean isOwner = w.getProviderProfile().getUser().getId().equals(user.getId());
        boolean isAdmin = user.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) return ResponseEntity.status(403).body(java.util.Map.of(KEY_ERROR, "Access denied"));
        if (body.containsKey("name"))    w.setName(body.get("name"));
        if (body.containsKey(KEY_ADDRESS)) w.setAddress(body.get(KEY_ADDRESS));
        if (body.containsKey("city"))    w.setCity(body.get("city"));
        if (body.containsKey(KEY_PHONE))   w.setPhone(body.get(KEY_PHONE));
        warehouseRepo.save(w);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Warehouse updated"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Warehouses: delete Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @DeleteMapping("/profile/provider/warehouses/{warehouseId}")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('EQUIPEMENTPROVIEDERS','ADMIN')")
    public ResponseEntity<Object> deleteWarehouse(@PathVariable Long warehouseId, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow(() -> new ResourceNotFoundException(KEY_USER_NOT_FOUND));
        Warehouse w = warehouseRepo.findById(warehouseId).orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
        boolean isOwner = w.getProviderProfile().getUser().getId().equals(user.getId());
        boolean isAdmin = user.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) return ResponseEntity.status(403).body(java.util.Map.of(KEY_ERROR, "Access denied"));
        warehouseRepo.deleteById(warehouseId);
        return ResponseEntity.ok(java.util.Map.of(KEY_MESSAGE, "Warehouse deleted"));
    }

    // Ã¢â€â‚¬Ã¢â€â‚¬ Admin: list all delivery agents with their profile data Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬Ã¢â€â‚¬
    @GetMapping("/profile/agents")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> getAllAgents() {
        java.util.List<java.util.Map<String, Object>> result = userRepo.findAll().stream()
                .filter(u -> u.getRole() == Role.DELIVERYAGENT)
                .map(u -> {
                    java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
                    row.put(KEY_USER_ID,        u.getId());
                    row.put("userFullName",  u.getFullname());
                    row.put(KEY_EMAIL,         u.getEmail() != null ? u.getEmail() : "");
                    row.put(KEY_PHONE_NUMBER,   u.getPhoneNumber() != null ? u.getPhoneNumber() : "");
                    // Attach agent profile if it exists
                    agentProfileRepo.findByUserId(u.getId()).ifPresentOrElse(
                            p -> {
                                row.put("id",            p.getId());
                                row.put(KEY_LICENSE_NUMBER, p.getLicenseNumber() != null ? p.getLicenseNumber() : "");
                                row.put(KEY_IS_VERIFIED,    Boolean.TRUE.equals(p.getIsVerified()));
                                row.put("createdAt",     p.getCreatedAt() != null ? p.getCreatedAt().toString() : "");
                            },
                            () -> {
                                row.put("id",            null);
                                row.put(KEY_LICENSE_NUMBER, "");
                                row.put(KEY_IS_VERIFIED,    false);
                                row.put("createdAt",     "");
                            }
                    );
                    return row;
                })
                .toList();
        return ResponseEntity.ok(result);
    }
}








