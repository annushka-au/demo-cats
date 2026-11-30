package com.cats.demo.config;

import com.cats.demo.entity.Researcher;
import com.cats.demo.repository.ResearcherRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Seeds the two researcher accounts on first startup; username/full name/password all come from the environment. */
@Component
public class ResearcherSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ResearcherSeeder.class);

    private final ResearcherRepository researcherRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.researchers.researcher1-username}")
    private String researcher1Username;

    @Value("${app.researchers.researcher1-full-name}")
    private String researcher1FullName;

    @Value("${app.researchers.researcher1-password}")
    private String researcher1Password;

    @Value("${app.researchers.researcher2-username}")
    private String researcher2Username;

    @Value("${app.researchers.researcher2-full-name}")
    private String researcher2FullName;

    @Value("${app.researchers.researcher2-password}")
    private String researcher2Password;

    public ResearcherSeeder(ResearcherRepository researcherRepository, PasswordEncoder passwordEncoder) {
        this.researcherRepository = researcherRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Retryable(maxAttempts = 5, backoff = @Backoff(delay = 2000, multiplier = 2))
    public void run(String... args) {
        if (researcherRepository.count() > 0) {
            log.info("Researchers already seeded, skipping");
            return;
        }
        researcherRepository.save(new Researcher(researcher1Username, researcher1FullName, passwordEncoder.encode(researcher1Password)));
        researcherRepository.save(new Researcher(researcher2Username, researcher2FullName, passwordEncoder.encode(researcher2Password)));
        log.info("Seeded 2 researchers");
    }
}
