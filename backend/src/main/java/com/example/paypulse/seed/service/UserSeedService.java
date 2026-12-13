package com.example.paypulse.seed.service;

import com.example.paypulse.model.AppUser;
import com.example.paypulse.model.Organisation;
import com.example.paypulse.repository.AppUserRepository;
import com.example.paypulse.seed.SeedUsers;
import com.example.paypulse.seed.config.SeedProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("seed")
public class UserSeedService {
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final SeedProperties seedProperties;

    public UserSeedService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            SeedProperties seedProperties
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedProperties = seedProperties;
    }

    @Transactional
    public void createUsersForOrganisation(Organisation organisation) {
        String orgSlug = SeedUsers.organisationSlug(organisation.getName());
        for (SeedUsers.SeedUser seedUser : SeedUsers.ALL) {
            createUser(organisation, seedUser, seedUser.email(orgSlug));
        }
    }

    private void createUser(Organisation organisation, SeedUsers.SeedUser seedUser, String email) {
        if (appUserRepository.existsUndeletedByEmail(email)) {
            return;
        }

        String hashedPassword = seedUser.hasPassword()
                ? passwordEncoder.encode(seedProperties.getTestPassword())
                : null;

        AppUser user = AppUser.createPending(organisation, seedUser.firstName(), seedUser.lastName(),
                email, seedUser.phone(), seedUser.role());
        user.changeStatus(seedUser.status());
        user.initializeSeedSecurity(hashedPassword, !seedUser.hasPassword());

        appUserRepository.save(user);
    }
}
