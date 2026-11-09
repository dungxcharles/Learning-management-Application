package com.learnclass;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * LearnClass backend entry point (Spec.md Baseline v2.0).
 *
 * Package boundaries (one package per spec module, per PLAN.md):
 *   config      — Spring Security filter chain, JWT filter, CORS (AU, NFR-02)
 *   common      — unified error format (Spec §10.2), exceptions, validation helpers
 *   user        — AU: auth, profile, token_version
 *   classes     — CL: class, join code, membership
 *   storage     — shared secure file storage service (Spec §5.3)
 *   document    — DOC
 *   quiz        — QZ (incl. @Scheduled auto-submit, QZ-07 / §11 case 8)
 *   assignment  — AS (incl. grading AS-07/08)
 *   progress    — LP
 *
 * @EnableScheduling is required for the quiz auto-submit job (QZ-07).
 */
@EnableScheduling
@SpringBootApplication
public class LearnClassApplication {

    public static void main(String[] args) {
        SpringApplication.run(LearnClassApplication.class, args);
    }
}
