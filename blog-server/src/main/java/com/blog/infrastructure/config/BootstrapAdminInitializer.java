package com.blog.infrastructure.config;

import com.blog.domain.common.Constants;
import com.blog.domain.entity.User;
import com.blog.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates the first administrator only when explicitly enabled.
 *
 * <p>This avoids shipping a well-known administrator password in the public
 * database schema. Disable the bootstrap flag after the first successful run.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BootstrapAdminInitializer implements ApplicationRunner {

    private static final int MIN_PASSWORD_LENGTH = 12;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        boolean enabled = environment.getProperty(
                "blog.bootstrap-admin.enabled", Boolean.class, false);
        if (!enabled) {
            return;
        }

        String username = getRequiredProperty("blog.bootstrap-admin.username");
        String password = getRequiredProperty("blog.bootstrap-admin.password");
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException(
                    "BOOTSTRAP_ADMIN_PASSWORD must contain at least "
                            + MIN_PASSWORD_LENGTH + " characters");
        }

        User existing = userRepository.findByUsername(username);
        if (existing != null) {
            String roleKey = userRepository.findRoleKeyByUserId(existing.getId());
            if (!Constants.ROLE_ADMIN.equals(roleKey)) {
                throw new IllegalStateException(
                        "Bootstrap administrator username already belongs to a non-admin user");
            }
            log.info("Bootstrap administrator already exists; no account was created");
            return;
        }

        Long adminRoleId = userRepository.findRoleIdByKey(Constants.ROLE_ADMIN);
        if (adminRoleId == null) {
            throw new IllegalStateException("ADMIN role has not been initialized");
        }

        User admin = new User();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setNickname(environment.getProperty(
                "blog.bootstrap-admin.nickname", "Administrator"));
        admin.setEmail(blankToNull(environment.getProperty("blog.bootstrap-admin.email")));
        admin.setStatus(Constants.USER_STATUS_NORMAL);

        userRepository.save(admin);
        userRepository.assignRole(admin.getId(), adminRoleId);
        log.info("Bootstrap administrator created; disable BOOTSTRAP_ADMIN_ENABLED now");
    }

    private String getRequiredProperty(String key) {
        String value = blankToNull(environment.getProperty(key));
        if (value == null) {
            throw new IllegalStateException(key + " is required when administrator bootstrap is enabled");
        }
        return value;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
