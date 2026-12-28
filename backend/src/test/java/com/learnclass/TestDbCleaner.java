package com.learnclass;

import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Shared test-only database cleaner that deletes all data tables in strict FK
 * child-to-parent order while preserving the singleton {@code notification_state} row.
 */
public final class TestDbCleaner {

    private TestDbCleaner() {}

    public static void cleanAll(JdbcTemplate jdbc) {
        jdbc.update("DELETE FROM notification");
        jdbc.update("DELETE FROM notification_event");
        jdbc.update("DELETE FROM user_hidden_class");
        jdbc.update("DELETE FROM submission");
        jdbc.update("DELETE FROM assignment");
        jdbc.update("DELETE FROM quiz_answer");
        jdbc.update("DELETE FROM quiz_attempt");
        jdbc.update("DELETE FROM question_option");
        jdbc.update("DELETE FROM question");
        jdbc.update("DELETE FROM quiz");
        jdbc.update("DELETE FROM document");
        jdbc.update("DELETE FROM class_member");
        jdbc.update("DELETE FROM classes");
        jdbc.update("DELETE FROM users");
    }
}
