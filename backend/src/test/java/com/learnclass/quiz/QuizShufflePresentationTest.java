package com.learnclass.quiz;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.user.AuthService;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-05 tests — Trộn và giữ thứ tự đề (Spec QZ-05, AC-QZ-05, §8.1).
 * QZ-05.01: Đọc cấu hình `shuffleQuestions` và `shuffleOptions` độc lập — mỗi cờ chỉ thay đổi phần được bật.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizShufflePresentationTest {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @Autowired
    AuthService authService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ClassRepository classRepository;

    @Autowired
    ClassMemberRepository classMemberRepository;

    @Autowired
    QuizRepository quizRepository;

    @Autowired
    QuestionRepository questionRepository;

    @Autowired
    QuestionOptionRepository questionOptionRepository;

    @Autowired
    QuizAttemptRepository quizAttemptRepository;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    JdbcTemplate jdbc;

    private Clazz clazz;
    private String studentToken;

    private String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        cleanDb();
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());

        registerAndLogin("qz05_teacher", Role.TEACHER);
        studentToken = registerAndLogin("qz05_student", Role.STUDENT);

        User teacher = userRepository.findByUsername("qz05_teacher").orElseThrow();
        User student = userRepository.findByUsername("qz05_student").orElseThrow();

        clazz = classRepository.save(new Clazz("Shuffle Class", "Desc", "QZ0501", teacher.getId()));
        classMemberRepository.save(new ClassMember(clazz.getId(), student.getId(), Instant.now().minusSeconds(1800)));
    }

    @AfterEach
    void tearDown() {
        cleanDb();
    }

    private void cleanDb() {
        jdbc.update("DELETE FROM quiz_answer");
        jdbc.update("DELETE FROM quiz_attempt");
        jdbc.update("DELETE FROM question_option");
        jdbc.update("DELETE FROM question");
        jdbc.update("DELETE FROM quiz");
        jdbc.update("DELETE FROM document");
        jdbc.update("DELETE FROM class_member");
        classRepository.deleteAll();
        userRepository.deleteAll();
    }

    private String registerAndLogin(String username, Role role) {
        authService.register(new RegisterRequest(username, "secret123", "secret123", "User " + username, role.name()));
        return authService.login(new LoginRequest(username, "secret123")).accessToken();
    }

    private HttpHeaders authHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }

    private Quiz seedPublishedQuizWithQuestions(String title, boolean shuffleQuestions, boolean shuffleOptions, int questionCount) {
        Quiz quiz = new Quiz(clazz.getId(), title, "Desc", Instant.now().plusSeconds(3600), 30, shuffleQuestions, shuffleOptions);
        quiz.setStatus(QuizStatus.PUBLISHED);
        quiz = quizRepository.saveAndFlush(quiz);

        for (int i = 0; i < questionCount; i++) {
            Question q = questionRepository.saveAndFlush(new Question(quiz.getId(), "Question " + (i + 1), i));
            questionOptionRepository.saveAllAndFlush(List.of(
                    new QuestionOption(q.getId(), "Q" + (i + 1) + " Opt A", true),
                    new QuestionOption(q.getId(), "Q" + (i + 1) + " Opt B", false),
                    new QuestionOption(q.getId(), "Q" + (i + 1) + " Opt C", false),
                    new QuestionOption(q.getId(), "Q" + (i + 1) + " Opt D", false)
            ));
        }
        return quiz;
    }

    @Test
    void buildPresentationOrder_respectsShuffleFlagsIndependently_QZ0501() {
        Quiz quiz = seedPublishedQuizWithQuestions("Flag Matrix Quiz", false, false, 8);
        List<Question> orderedQuestions = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId());
        List<Long> expectedQuestionIds = orderedQuestions.stream().map(Question::getId).toList();

        Map<Long, List<QuestionOption>> optionsByQuestion = new LinkedHashMap<>();
        Map<Long, List<Long>> expectedOptionIdsByQuestion = new LinkedHashMap<>();
        for (Question q : orderedQuestions) {
            List<QuestionOption> opts = questionOptionRepository.findByQuestionIdInOrderByIdAsc(List.of(q.getId()));
            optionsByQuestion.put(q.getId(), opts);
            expectedOptionIdsByQuestion.put(q.getId(), opts.stream().map(QuestionOption::getId).toList());
        }

        // 1. (false, false): neither questions nor options shuffled
        List<QuizAttemptService.PresentationEntry> none = QuizAttemptService.buildPresentationOrder(
                orderedQuestions, optionsByQuestion, false, false, new Random(42L));
        assertEquals(expectedQuestionIds, none.stream().map(QuizAttemptService.PresentationEntry::questionId).toList());
        for (QuizAttemptService.PresentationEntry entry : none) {
            assertEquals(expectedOptionIdsByQuestion.get(entry.questionId()), entry.optionIds());
        }

        // 2. (true, false): ONLY questions shuffled; every question's options stay in original order
        List<QuizAttemptService.PresentationEntry> questionsOnly = QuizAttemptService.buildPresentationOrder(
                orderedQuestions, optionsByQuestion, true, false, new Random(42L));
        List<Long> shuffledQIds = questionsOnly.stream().map(QuizAttemptService.PresentationEntry::questionId).toList();
        assertNotEquals(expectedQuestionIds, shuffledQIds, "shuffleQuestions=true should reorder questions");
        assertEquals(Set.copyOf(expectedQuestionIds), Set.copyOf(shuffledQIds));
        for (QuizAttemptService.PresentationEntry entry : questionsOnly) {
            assertEquals(expectedOptionIdsByQuestion.get(entry.questionId()), entry.optionIds(),
                    "shuffleOptions=false must keep every question's option order unchanged");
        }

        // 3. (false, true): ONLY options shuffled; question order stays strictly unchanged
        List<QuizAttemptService.PresentationEntry> optionsOnly = QuizAttemptService.buildPresentationOrder(
                orderedQuestions, optionsByQuestion, false, true, new Random(42L));
        assertEquals(expectedQuestionIds,
                optionsOnly.stream().map(QuizAttemptService.PresentationEntry::questionId).toList(),
                "shuffleQuestions=false must keep question order unchanged");
        boolean anyOptionOrderChanged = false;
        for (QuizAttemptService.PresentationEntry entry : optionsOnly) {
            List<Long> originalOpts = expectedOptionIdsByQuestion.get(entry.questionId());
            assertEquals(Set.copyOf(originalOpts), Set.copyOf(entry.optionIds()));
            if (!originalOpts.equals(entry.optionIds())) {
                anyOptionOrderChanged = true;
            }
        }
        assertTrue(anyOptionOrderChanged, "shuffleOptions=true should reorder options");

        // 4. (true, true): both questions and options shuffled
        List<QuizAttemptService.PresentationEntry> both = QuizAttemptService.buildPresentationOrder(
                orderedQuestions, optionsByQuestion, true, true, new Random(42L));
        List<Long> bothQIds = both.stream().map(QuizAttemptService.PresentationEntry::questionId).toList();
        assertNotEquals(expectedQuestionIds, bothQIds);
        assertEquals(Set.copyOf(expectedQuestionIds), Set.copyOf(bothQIds));
        boolean anyBothOptionChanged = false;
        for (QuizAttemptService.PresentationEntry entry : both) {
            List<Long> originalOpts = expectedOptionIdsByQuestion.get(entry.questionId());
            assertEquals(Set.copyOf(originalOpts), Set.copyOf(entry.optionIds()));
            if (!originalOpts.equals(entry.optionIds())) {
                anyBothOptionChanged = true;
            }
        }
        assertTrue(anyBothOptionChanged, "shuffleOptions=true should reorder options when both flags are enabled");
    }

    @Test
    @SuppressWarnings("unchecked")
    void startAttempt_readsQuizShuffleFlagsIndependently_QZ0501() {
        // Case A: shuffleQuestions=true, shuffleOptions=false -> options MUST preserve DB order
        Quiz qOnlyQuiz = seedPublishedQuizWithQuestions("Shuffle Questions Only", true, false, 6);
        Map<Long, List<Long>> expectedQOnlyOptions = loadExpectedOptionIds(qOnlyQuiz.getId());

        ResponseEntity<Map> qOnlyRes = rest.exchange(
                base() + "/quizzes/" + qOnlyQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), Map.class);
        assertEquals(HttpStatus.OK, qOnlyRes.getStatusCode());

        List<Map<String, Object>> qOnlyQuestions = (List<Map<String, Object>>) qOnlyRes.getBody().get("questions");
        assertEquals(expectedQOnlyOptions.size(), qOnlyQuestions.size());
        for (Map<String, Object> q : qOnlyQuestions) {
            Long qId = ((Number) q.get("id")).longValue();
            List<Long> returnedOptIds = extractOptionIds(q);
            assertEquals(expectedQOnlyOptions.get(qId), returnedOptIds,
                    "When shuffleOptions=false, option order must remain original even if shuffleQuestions=true");
        }

        // Case B: shuffleQuestions=false, shuffleOptions=true -> questions MUST preserve DB orderIndex order
        Quiz oOnlyQuiz = seedPublishedQuizWithQuestions("Shuffle Options Only", false, true, 6);
        List<Long> expectedOOnlyQuestionIds = questionRepository
                .findByQuizIdOrderByOrderIndexAscIdAsc(oOnlyQuiz.getId())
                .stream().map(Question::getId).toList();
        Map<Long, List<Long>> expectedOOnlyOptions = loadExpectedOptionIds(oOnlyQuiz.getId());

        ResponseEntity<Map> oOnlyRes = rest.exchange(
                base() + "/quizzes/" + oOnlyQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), Map.class);
        assertEquals(HttpStatus.OK, oOnlyRes.getStatusCode());

        List<Map<String, Object>> oOnlyQuestions = (List<Map<String, Object>>) oOnlyRes.getBody().get("questions");
        List<Long> returnedQIds = oOnlyQuestions.stream()
                .map(q -> ((Number) q.get("id")).longValue())
                .toList();
        assertEquals(expectedOOnlyQuestionIds, returnedQIds,
                "When shuffleQuestions=false, question order must remain original even if shuffleOptions=true");
        for (Map<String, Object> q : oOnlyQuestions) {
            Long qId = ((Number) q.get("id")).longValue();
            assertEquals(Set.copyOf(expectedOOnlyOptions.get(qId)), Set.copyOf(extractOptionIds(q)));
        }
    }

    @Test
    void buildPresentationOrder_enforcesExactCompletenessAndIntegrity_QZ0502() {
        Quiz quiz = seedPublishedQuizWithQuestions("Completeness Quiz", true, true, 5);
        List<Question> orderedQuestions = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId());
        Map<Long, List<QuestionOption>> optionsByQuestion = new LinkedHashMap<>();
        for (Question q : orderedQuestions) {
            optionsByQuestion.put(q.getId(), questionOptionRepository.findByQuestionIdInOrderByIdAsc(List.of(q.getId())));
        }

        // Exact bijection & no duplicates across all 4 shuffle flag combinations
        boolean[][] flagPairs = {{false, false}, {true, false}, {false, true}, {true, true}};
        Set<Long> expectedQSet = orderedQuestions.stream().map(Question::getId).collect(Collectors.toSet());
        for (boolean[] pair : flagPairs) {
            List<QuizAttemptService.PresentationEntry> entries = QuizAttemptService.buildPresentationOrder(
                    orderedQuestions, optionsByQuestion, pair[0], pair[1], new Random(123L));

            List<Long> generatedQIds = entries.stream().map(QuizAttemptService.PresentationEntry::questionId).toList();
            assertEquals(orderedQuestions.size(), generatedQIds.size());
            assertEquals(expectedQSet, Set.copyOf(generatedQIds), "Generated question IDs must be an exact bijection");

            for (QuizAttemptService.PresentationEntry entry : entries) {
                List<Long> expectedOptIds = optionsByQuestion.get(entry.questionId())
                        .stream().map(QuestionOption::getId).toList();
                assertEquals(4, entry.optionIds().size());
                assertEquals(4, Set.copyOf(entry.optionIds()).size(), "Option IDs must be distinct");
                assertEquals(Set.copyOf(expectedOptIds), Set.copyOf(entry.optionIds()),
                        "Generated option IDs must match the exact options of that question");
            }
        }

        // Integrity guards: empty question list, duplicate question, incomplete options (<4), cross-question option, duplicate option
        assertThrows(IllegalStateException.class, () -> QuizAttemptService.buildPresentationOrder(
                List.of(), optionsByQuestion, false, false, new Random(1L)));

        List<Question> duplicateQuestions = List.of(orderedQuestions.get(0), orderedQuestions.get(0));
        assertThrows(IllegalStateException.class, () -> QuizAttemptService.buildPresentationOrder(
                duplicateQuestions, optionsByQuestion, false, false, new Random(1L)));

        Question firstQ = orderedQuestions.get(0);
        Question secondQ = orderedQuestions.get(1);
        List<QuestionOption> firstOpts = optionsByQuestion.get(firstQ.getId());
        List<QuestionOption> secondOpts = optionsByQuestion.get(secondQ.getId());

        Map<Long, List<QuestionOption>> missingOptionMap = new LinkedHashMap<>(optionsByQuestion);
        missingOptionMap.put(firstQ.getId(), firstOpts.subList(0, 3));
        assertThrows(IllegalStateException.class, () -> QuizAttemptService.buildPresentationOrder(
                orderedQuestions, missingOptionMap, true, true, new Random(1L)));

        Map<Long, List<QuestionOption>> duplicateOptionMap = new LinkedHashMap<>(optionsByQuestion);
        duplicateOptionMap.put(firstQ.getId(), List.of(firstOpts.get(0), firstOpts.get(0), firstOpts.get(2), firstOpts.get(3)));
        assertThrows(IllegalStateException.class, () -> QuizAttemptService.buildPresentationOrder(
                orderedQuestions, duplicateOptionMap, true, true, new Random(1L)));

        Map<Long, List<QuestionOption>> foreignOptionMap = new LinkedHashMap<>(optionsByQuestion);
        foreignOptionMap.put(firstQ.getId(), List.of(firstOpts.get(0), firstOpts.get(1), firstOpts.get(2), secondOpts.get(0)));
        assertThrows(IllegalStateException.class, () -> QuizAttemptService.buildPresentationOrder(
                orderedQuestions, foreignOptionMap, true, true, new Random(1L)));
    }

    @Test
    @SuppressWarnings("unchecked")
    void startAttempt_persistsCompleteQuestionAndOptionIdLists_QZ0502() throws Exception {
        Quiz quiz = seedPublishedQuizWithQuestions("Full Shuffled Attempt", true, true, 5);
        List<Long> expectedQIds = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId())
                .stream().map(Question::getId).toList();
        Map<Long, List<Long>> expectedOptsByQ = loadExpectedOptionIds(quiz.getId());

        ResponseEntity<Map> res = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), Map.class);
        assertEquals(HttpStatus.OK, res.getStatusCode());

        Long attemptId = ((Number) res.getBody().get("id")).longValue();
        QuizAttempt saved = quizAttemptRepository.findById(attemptId).orElseThrow();

        // 1. Verify persisted presentation_order JSONB has exact complete question & option ID lists
        List<QuizAttemptService.PresentationEntry> persisted = objectMapper.readValue(
                saved.getPresentationOrder(), new TypeReference<>() {});
        List<Long> persistedQIds = persisted.stream().map(QuizAttemptService.PresentationEntry::questionId).toList();
        assertEquals(expectedQIds.size(), persistedQIds.size());
        assertEquals(Set.copyOf(expectedQIds), Set.copyOf(persistedQIds));
        for (QuizAttemptService.PresentationEntry entry : persisted) {
            List<Long> expectedOpts = expectedOptsByQ.get(entry.questionId());
            assertNotNull(expectedOpts);
            assertEquals(4, entry.optionIds().size());
            assertEquals(Set.copyOf(expectedOpts), Set.copyOf(entry.optionIds()));
        }

        // 2. Verify HTTP payload matches the exact persisted question & option ID lists
        List<Map<String, Object>> payloadQuestions = (List<Map<String, Object>>) res.getBody().get("questions");
        assertEquals(persisted.size(), payloadQuestions.size());
        for (int i = 0; i < persisted.size(); i++) {
            assertEquals(persisted.get(i).questionId(), ((Number) payloadQuestions.get(i).get("id")).longValue());
            assertEquals(persisted.get(i).optionIds(), extractOptionIds(payloadQuestions.get(i)));
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void resumeAttempt_repeatedCallsNeverRegeneratePresentationOrder_QZ0503() {
        Quiz quiz = seedPublishedQuizWithQuestions("Immutable Order Quiz", true, true, 6);

        ResponseEntity<Map> initialRes = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), Map.class);
        assertEquals(HttpStatus.OK, initialRes.getStatusCode());

        Long attemptId = ((Number) initialRes.getBody().get("id")).longValue();
        List<QuizAttemptService.PresentationEntry> initialPayloadOrder = extractPayloadOrder(initialRes.getBody());
        String initialDbJson = quizAttemptRepository.findById(attemptId).orElseThrow().getPresentationOrder();
        assertNotNull(initialDbJson);

        // Repeated resume/reload calls must return the exact same attempt & order and never alter DB presentation_order
        for (int i = 0; i < 5; i++) {
            ResponseEntity<Map> resumeRes = rest.exchange(
                    base() + "/quizzes/" + quiz.getId() + "/attempts",
                    HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), Map.class);
            assertEquals(HttpStatus.OK, resumeRes.getStatusCode());
            assertEquals(attemptId, ((Number) resumeRes.getBody().get("id")).longValue());
            assertEquals(initialPayloadOrder, extractPayloadOrder(resumeRes.getBody()),
                    "Resume call #" + (i + 1) + " must keep exact presentation order");
            assertEquals(initialDbJson, quizAttemptRepository.findById(attemptId).orElseThrow().getPresentationOrder(),
                    "DB presentation_order must remain immutable after resume call #" + (i + 1));
        }
        assertEquals(1L, quizAttemptRepository.countByQuizId(quiz.getId()));
    }

    @Test
    @SuppressWarnings("unchecked")
    void concurrentStartAndResume_shareExactSameImmutablePresentationOrder_QZ0503() throws Exception {
        Quiz quiz = seedPublishedQuizWithQuestions("Concurrent Shuffled Quiz", true, true, 6);
        Long quizId = quiz.getId();

        CyclicBarrier barrier = new CyclicBarrier(2);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<ResponseEntity<Map>> tab1 = pool.submit(() -> {
                barrier.await(5, TimeUnit.SECONDS);
                return rest.exchange(
                        base() + "/quizzes/" + quizId + "/attempts",
                        HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), Map.class);
            });
            Future<ResponseEntity<Map>> tab2 = pool.submit(() -> {
                barrier.await(5, TimeUnit.SECONDS);
                return rest.exchange(
                        base() + "/quizzes/" + quizId + "/attempts",
                        HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), Map.class);
            });

            ResponseEntity<Map> res1 = tab1.get(10, TimeUnit.SECONDS);
            ResponseEntity<Map> res2 = tab2.get(10, TimeUnit.SECONDS);

            assertEquals(HttpStatus.OK, res1.getStatusCode());
            assertEquals(HttpStatus.OK, res2.getStatusCode());

            Long attemptId = ((Number) res1.getBody().get("id")).longValue();
            assertEquals(attemptId, ((Number) res2.getBody().get("id")).longValue());
            assertEquals(1L, quizAttemptRepository.countByQuizId(quizId));

            List<QuizAttemptService.PresentationEntry> order1 = extractPayloadOrder(res1.getBody());
            List<QuizAttemptService.PresentationEntry> order2 = extractPayloadOrder(res2.getBody());
            assertEquals(order1, order2, "Two concurrent tabs must receive the exact same presentation order");

            String dbJsonAfterConcurrent = quizAttemptRepository.findById(attemptId).orElseThrow().getPresentationOrder();

            // Follow-up reload after concurrent start must still return the exact same order & DB JSONB
            ResponseEntity<Map> reloadRes = rest.exchange(
                    base() + "/quizzes/" + quizId + "/attempts",
                    HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), Map.class);
            assertEquals(HttpStatus.OK, reloadRes.getStatusCode());
            assertEquals(order1, extractPayloadOrder(reloadRes.getBody()));
            assertEquals(dbJsonAfterConcurrent, quizAttemptRepository.findById(attemptId).orElseThrow().getPresentationOrder());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void resumeAttempt_buildsPayloadStrictlyFromSavedPresentationOrderWithRealOptionIds_QZ0504() throws Exception {
        Quiz quiz = seedPublishedQuizWithQuestions("Saved Order Payload Quiz", false, false, 3);
        List<Question> dbQuestions = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId());
        Map<Long, List<QuestionOption>> dbOptions = new LinkedHashMap<>();
        for (Question q : dbQuestions) {
            dbOptions.put(q.getId(), questionOptionRepository.findByQuestionIdInOrderByIdAsc(List.of(q.getId())));
        }

        // Persist an attempt with an explicitly reversed question order and reversed option order
        List<QuizAttemptService.PresentationEntry> customOrder = new ArrayList<>();
        for (int i = dbQuestions.size() - 1; i >= 0; i--) {
            Question q = dbQuestions.get(i);
            List<QuestionOption> opts = dbOptions.get(q.getId());
            List<Long> reversedOptIds = new ArrayList<>();
            for (int j = opts.size() - 1; j >= 0; j--) {
                reversedOptIds.add(opts.get(j).getId());
            }
            customOrder.add(new QuizAttemptService.PresentationEntry(q.getId(), reversedOptIds));
        }

        User student = userRepository.findByUsername("qz05_student").orElseThrow();
        Instant start = Instant.now().minusSeconds(60);
        quizAttemptRepository.saveAndFlush(new QuizAttempt(
                quiz.getId(), student.getId(), start, quiz.getDeadline(),
                objectMapper.writeValueAsString(customOrder)));

        // Resume must build payload strictly from saved presentation_order (not DB orderIndex / option id order)
        ResponseEntity<Map> res = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), Map.class);
        assertEquals(HttpStatus.OK, res.getStatusCode());

        assertEquals(customOrder, extractPayloadOrder(res.getBody()),
                "Attempt payload must follow saved presentation_order strictly");

        List<Map<String, Object>> payloadQuestions = (List<Map<String, Object>>) res.getBody().get("questions");
        for (int i = 0; i < customOrder.size(); i++) {
            QuizAttemptService.PresentationEntry expectedEntry = customOrder.get(i);
            Map<String, Object> renderedQ = payloadQuestions.get(i);
            List<Map<String, Object>> renderedOpts = (List<Map<String, Object>>) renderedQ.get("options");
            Map<Long, String> contentById = dbOptions.get(expectedEntry.questionId()).stream()
                    .collect(Collectors.toMap(QuestionOption::getId, QuestionOption::getContent));

            for (int j = 0; j < expectedEntry.optionIds().size(); j++) {
                Map<String, Object> opt = renderedOpts.get(j);
                Long expectedOptId = expectedEntry.optionIds().get(j);
                assertEquals(expectedOptId, ((Number) opt.get("id")).longValue());
                assertEquals(contentById.get(expectedOptId), opt.get("content"));
                assertEquals(Set.of("id", "content"), opt.keySet(),
                        "Option payload must contain only id and content (no isCorrect or hardcoded label)");
            }
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void startAndReload_withShuffleOnAndOff_keepsFixedOrderAndNeverLeaksAnswerKey_TC_QZ_05_01() throws Exception {
        // Case A: Shuffle OFF (false, false) -> exact DB order on initial start & reload, zero answer-key leakage
        Quiz noShuffleQuiz = seedPublishedQuizWithQuestions("No Shuffle Quiz", false, false, 5);
        List<Question> dbQuestionsOff = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(noShuffleQuiz.getId());
        Map<Long, List<Long>> dbOptsOff = loadExpectedOptionIds(noShuffleQuiz.getId());
        List<QuizAttemptService.PresentationEntry> expectedDbOrderOff = dbQuestionsOff.stream()
                .map(q -> new QuizAttemptService.PresentationEntry(q.getId(), dbOptsOff.get(q.getId())))
                .toList();

        ResponseEntity<String> offStartRaw = rest.exchange(
                base() + "/quizzes/" + noShuffleQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), String.class);
        assertEquals(HttpStatus.OK, offStartRaw.getStatusCode());
        assertNoAnswerKeyLeak(offStartRaw.getBody());
        Map<String, Object> offStartBody = objectMapper.readValue(offStartRaw.getBody(), new TypeReference<>() {});
        assertEquals(expectedDbOrderOff, extractPayloadOrder(offStartBody),
                "With shuffle OFF, initial payload must match DB question and option order");

        ResponseEntity<String> offReloadRaw = rest.exchange(
                base() + "/quizzes/" + noShuffleQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), String.class);
        assertEquals(HttpStatus.OK, offReloadRaw.getStatusCode());
        assertNoAnswerKeyLeak(offReloadRaw.getBody());
        Map<String, Object> offReloadBody = objectMapper.readValue(offReloadRaw.getBody(), new TypeReference<>() {});
        assertEquals(offStartBody.get("id"), offReloadBody.get("id"));
        assertEquals(expectedDbOrderOff, extractPayloadOrder(offReloadBody),
                "With shuffle OFF, reloaded payload must match initial DB order");

        // Case B: Shuffle ON (true, true) -> fixed order across repeated reloads, zero answer-key leakage on every response
        Quiz shuffleOnQuiz = seedPublishedQuizWithQuestions("Full Shuffle Quiz", true, true, 5);
        ResponseEntity<String> onStartRaw = rest.exchange(
                base() + "/quizzes/" + shuffleOnQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), String.class);
        assertEquals(HttpStatus.OK, onStartRaw.getStatusCode());
        assertNoAnswerKeyLeak(onStartRaw.getBody());
        Map<String, Object> onStartBody = objectMapper.readValue(onStartRaw.getBody(), new TypeReference<>() {});
        List<QuizAttemptService.PresentationEntry> initialShuffledOrder = extractPayloadOrder(onStartBody);

        for (int i = 0; i < 3; i++) {
            ResponseEntity<String> onReloadRaw = rest.exchange(
                    base() + "/quizzes/" + shuffleOnQuiz.getId() + "/attempts",
                    HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), String.class);
            assertEquals(HttpStatus.OK, onReloadRaw.getStatusCode());
            assertNoAnswerKeyLeak(onReloadRaw.getBody());
            Map<String, Object> onReloadBody = objectMapper.readValue(onReloadRaw.getBody(), new TypeReference<>() {});
            assertEquals(onStartBody.get("id"), onReloadBody.get("id"));
            assertEquals(initialShuffledOrder, extractPayloadOrder(onReloadBody),
                    "Reload #" + (i + 1) + " with shuffle ON must preserve exact presentation order");
        }

        // Student quiz list & detail endpoints while IN_PROGRESS must also never leak answer keys
        ResponseEntity<String> listRaw = rest.exchange(
                base() + "/classes/" + clazz.getId() + "/quizzes",
                HttpMethod.GET, new HttpEntity<>(authHeaders(studentToken)), String.class);
        assertEquals(HttpStatus.OK, listRaw.getStatusCode());
        assertNoAnswerKeyLeak(listRaw.getBody());

        ResponseEntity<String> detailRaw = rest.exchange(
                base() + "/quizzes/" + shuffleOnQuiz.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(studentToken)), String.class);
        assertEquals(HttpStatus.OK, detailRaw.getStatusCode());
        assertNoAnswerKeyLeak(detailRaw.getBody());
    }

    private void assertNoAnswerKeyLeak(String rawJson) {
        assertNotNull(rawJson);
        assertFalse(rawJson.contains("isCorrect"), "Response must never leak isCorrect");
        assertFalse(rawJson.contains("is_correct"), "Response must never leak is_correct");
        assertFalse(rawJson.contains("correctIndex"), "Response must never leak correctIndex");
        assertFalse(rawJson.contains("correctOption"), "Response must never leak correctOption");
    }

    @SuppressWarnings("unchecked")
    private List<QuizAttemptService.PresentationEntry> extractPayloadOrder(Map<?, ?> attemptBody) {
        List<Map<String, Object>> questions = (List<Map<String, Object>>) attemptBody.get("questions");
        List<QuizAttemptService.PresentationEntry> result = new ArrayList<>(questions.size());
        for (Map<String, Object> q : questions) {
            result.add(new QuizAttemptService.PresentationEntry(
                    ((Number) q.get("id")).longValue(),
                    extractOptionIds(q)));
        }
        return result;
    }

    private Map<Long, List<Long>> loadExpectedOptionIds(Long quizId) {
        List<Question> questions = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(quizId);
        List<Long> qIds = questions.stream().map(Question::getId).toList();
        return questionOptionRepository.findByQuestionIdInOrderByIdAsc(qIds).stream()
                .collect(Collectors.groupingBy(
                        QuestionOption::getQuestionId,
                        LinkedHashMap::new,
                        Collectors.mapping(QuestionOption::getId, Collectors.toList())));
    }

    @SuppressWarnings("unchecked")
    private List<Long> extractOptionIds(Map<String, Object> questionPayload) {
        List<Map<String, Object>> opts = (List<Map<String, Object>>) questionPayload.get("options");
        List<Long> ids = new ArrayList<>(opts.size());
        for (Map<String, Object> o : opts) {
            ids.add(((Number) o.get("id")).longValue());
        }
        return ids;
    }
}
