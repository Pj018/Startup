package com.config;

import com.model.Resource;
import com.model.LegalService;
import com.repository.ResourceRepository;
import com.repository.LegalServiceRepository;
import com.model.User;
import com.model.User.Role;
import com.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ResourceRepository resourceRepository;
    private final LegalServiceRepository legalServiceRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeUsers();
        initializeResources();
        initializeLegalServices();
    }

    private void initializeUsers() {
        if (userRepository.count() == 0) {
            // Create Admin
            userRepository.save(User.builder()
                    .fullName("System Admin")
                    .email("admin@startup.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build());

            userRepository.save(User.builder()
                    .fullName("John Founder")
                    .email("founder@startup.com")
                    .password(passwordEncoder.encode("founder123"))
                    .role(Role.FOUNDER)
                    .enabled(true)
                    .build());

            userRepository.save(User.builder()
                    .fullName("Alice Learner")
                    .email("learner@startup.com")
                    .password(passwordEncoder.encode("learner123"))
                    .role(Role.LEARNER)
                    .enabled(true)
                    .build());

            userRepository.save(User.builder()
                    .fullName("Bob Vendor")
                    .email("vendor@startup.com")
                    .password(passwordEncoder.encode("vendor123"))
                    .role(Role.VENDOR)
                    .enabled(true)
                    .build());

            System.out.println("Default users created.");
        }
    }

    private void initializeResources() {
        if (resourceRepository.count() == 0) {
            resourceRepository.save(Resource.builder()
                    .name("Silicon Valley Capital")
                    .type("INVESTOR")
                    .description("Early stage venture capital firm focused on technology.")
                    .location("San Francisco, CA")
                    .contactInfo("+1-555-0123")
                    .email("contact@siliconvc.com")
                    .active(true)
                    .build());

            resourceRepository.save(Resource.builder()
                    .name("The Hub Coworking")
                    .type("OFFICE_SPACE")
                    .description("Modern coworking space with high-speed internet and meeting rooms.")
                    .location("Tech District, Block 4")
                    .contactInfo("+1-555-0987")
                    .email("hello@thehub.com")
                    .active(true)
                    .build());

            resourceRepository.save(Resource.builder()
                    .name("LegalEagle Partners")
                    .type("AGENCY")
                    .description("Specialized legal firm for startup incorporation and IP protection.")
                    .location("Downtown Plaza")
                    .contactInfo("+1-555-4433")
                    .email("info@legaleagle.com")
                    .active(true)
                    .build());

            System.out.println("Sample local resources initialized.");
        }
    }

    private void initializeLegalServices() {
        if (legalServiceRepository.count() == 0) {
            Optional<User> founder = userRepository.findByEmail("founder@startup.com");
            if (founder.isPresent()) {
                legalServiceRepository.save(LegalService.builder()
                        .user(founder.get())
                        .serviceType("Company Incorporation")
                        .description("Need help registering our private limited company.")
                        .status(LegalService.Status.IN_PROGRESS)
                        .notes("Admin is reviewing the documents.")
                        .build());

                legalServiceRepository.save(LegalService.builder()
                        .user(founder.get())
                        .serviceType("GST Registration")
                        .description("Applying for GST number for tax compliance.")
                        .status(LegalService.Status.PENDING)
                        .build());
            }
            System.out.println("Sample legal service requests initialized.");
        }
    }
}
