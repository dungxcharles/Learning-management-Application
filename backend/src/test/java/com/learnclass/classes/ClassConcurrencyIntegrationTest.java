package com.learnclass.classes;

import com.learnclass.TestDbCleaner;
import com.learnclass.classes.dto.ClassResponse;
import com.learnclass.classes.dto.CreateClassRequest;
import com.learnclass.classes.dto.JoinClassRequest;
import com.learnclass.common.BusinessException;
import com.learnclass.user.AuthService;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.AopTestUtils;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/** SUP-13 (trạng thái ẩn khi tham gia lại), SUP-14 (sinh lại mã lớp khi bị trùng lúc ghi), KT-001 (sửa lớp đua với xóa lớp). */
@SpringBootTest
class ClassConcurrencyIntegrationTest {

    @Autowired
    ClassService classService;
    @Autowired
    AuthService authService;
    @Autowired
    UserRepository userRepository;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    PlatformTransactionManager txManager;
    @Autowired
    ClassRepository classRepository;

    User teacher;
    User student;

    @BeforeEach
    void setUp() {
        TestDbCleaner.cleanAll(jdbc);
        teacher = register("sup13_teacher", "TEACHER");
        student = register("sup13_student", "STUDENT");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        TestDbCleaner.cleanAll(jdbc);
    }

    @Test
    void newMembership_clearsStaleHiddenRow() {
        var clazz = createClass("Class A");
        jdbc.update("INSERT INTO user_hidden_class (user_id, class_id, hidden_at) VALUES (?, ?, clock_timestamp())",
                student.getId(), clazz.id());

        as(student);
        assertFalse(classService.joinClass(new JoinClassRequest(clazz.joinCode())).alreadyJoined());

        assertEquals(0, hiddenRows(clazz.id()));
        assertEquals(1, classService.listClasses().size());
    }

    @Test
    void joiningAgain_keepsClassHidden() {
        var clazz = createClass("Class A");
        as(student);
        classService.joinClass(new JoinClassRequest(clazz.joinCode()));
        classService.hideClass(clazz.id());

        assertTrue(classService.joinClass(new JoinClassRequest(clazz.joinCode())).alreadyJoined());

        assertEquals(1, hiddenRows(clazz.id()));
    }

    /** Transaction rời lớp giữ khóa `classes`; hide phải chờ rồi thấy mình không còn là thành viên. */
    @Test
    void hideWaitsForConcurrentLeave_andLeavesNoHiddenRow() throws Exception {
        var clazz = createClass("Class A");
        as(student);
        classService.joinClass(new JoinClassRequest(clazz.joinCode()));

        CompletableFuture<Void> hide = new TransactionTemplate(txManager).execute(tx -> {
            jdbc.queryForObject("SELECT id FROM classes WHERE id = ? FOR NO KEY UPDATE", Long.class, clazz.id());
            jdbc.update("DELETE FROM class_member WHERE class_id = ? AND student_id = ?", clazz.id(), student.getId());
            CompletableFuture<Void> started = CompletableFuture.runAsync(() -> {
                as(student);
                try {
                    classService.hideClass(clazz.id());
                } finally {
                    SecurityContextHolder.clearContext();
                }
            });
            assertThrows(TimeoutException.class, () -> started.get(500, TimeUnit.MILLISECONDS),
                    "hide phải chờ khóa của lớp");
            return started;
        });

        ExecutionException ex = assertThrows(ExecutionException.class, () -> hide.get(5, TimeUnit.SECONDS));
        assertEquals(403, assertInstanceOf(BusinessException.class, ex.getCause()).status());
        assertEquals(0, hiddenRows(clazz.id()));
    }

    /** KT-001: sửa lớp phải chờ khóa của transaction đang xóa rồi thấy lớp không còn, thay vì ghi đè dòng đã mất. */
    @Test
    void updateWaitsForConcurrentDelete_thenReturns404() throws Exception {
        var clazz = createClass("Class A");

        CompletableFuture<ClassResponse> update = new TransactionTemplate(txManager).execute(tx -> {
            jdbc.queryForObject("SELECT id FROM classes WHERE id = ? FOR NO KEY UPDATE", Long.class, clazz.id());
            jdbc.update("DELETE FROM classes WHERE id = ?", clazz.id());
            CompletableFuture<ClassResponse> started = updateAsync(clazz.id(), "Renamed");
            assertThrows(TimeoutException.class, () -> started.get(500, TimeUnit.MILLISECONDS),
                    "PUT phải chờ khóa của lớp");
            return started;
        });

        ExecutionException ex = assertThrows(ExecutionException.class, () -> update.get(5, TimeUnit.SECONDS));
        assertEquals(404, assertInstanceOf(BusinessException.class, ex.getCause()).status());
    }

    /** KT-001: quyền chủ lớp được kiểm trên dòng đã khóa, không phải trên bản đọc trước khi khóa. */
    @Test
    void updateChecksOwnerOnLockedRow() throws Exception {
        var clazz = createClass("Class A");
        User newOwner = register("kt001_owner", "TEACHER");

        CompletableFuture<ClassResponse> update = new TransactionTemplate(txManager).execute(tx -> {
            jdbc.update("UPDATE classes SET teacher_id = ? WHERE id = ?", newOwner.getId(), clazz.id());
            CompletableFuture<ClassResponse> started = updateAsync(clazz.id(), "Renamed");
            assertThrows(TimeoutException.class, () -> started.get(500, TimeUnit.MILLISECONDS));
            return started;
        });

        ExecutionException ex = assertThrows(ExecutionException.class, () -> update.get(5, TimeUnit.SECONDS));
        assertEquals(403, assertInstanceOf(BusinessException.class, ex.getCause()).status());
        assertEquals("Class A", jdbc.queryForObject("SELECT name FROM classes WHERE id = ?", String.class, clazz.id()));
    }

    private CompletableFuture<ClassResponse> updateAsync(Long classId, String name) {
        return CompletableFuture.supplyAsync(() -> {
            as(teacher);
            try {
                return classService.updateClass(classId, new CreateClassRequest(name, null));
            } finally {
                SecurityContextHolder.clearContext();
            }
        });
    }

    /** Mã bị lớp khác chiếm giữa lúc kiểm và lúc ghi: PostgreSQL báo trùng thật, lần thử sau phải thành công. */
    @Test
    void joinCodeTakenAtInsertTime_retriesInNewTransaction() {
        String taken = createClass("Class A").joinCode();
        AtomicInteger saves = new AtomicInteger();
        ClassRepository collidesOnce = (ClassRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{ClassRepository.class}, (proxy, method, args) -> {
                    if (method.getName().startsWith("save") && saves.incrementAndGet() == 1) {
                        ReflectionTestUtils.setField((Clazz) args[0], "joinCode", taken);
                    }
                    try {
                        return method.invoke(classRepository, args);
                    } catch (InvocationTargetException ex) {
                        throw ex.getCause();
                    }
                });
        Object target = AopTestUtils.getTargetObject(classService);
        ReflectionTestUtils.setField(target, "classRepository", collidesOnce);
        ClassResponse created;
        try {
            created = createClass("Class B");
        } finally {
            ReflectionTestUtils.setField(target, "classRepository", classRepository);
        }

        assertEquals(2, saves.get());
        assertNotEquals(taken, created.joinCode());
        assertEquals(2, jdbc.queryForObject("SELECT count(*) FROM classes", Integer.class));
    }

    private ClassResponse createClass(String name) {
        as(teacher);
        return classService.createClass(new CreateClassRequest(name, null));
    }

    private User register(String username, String role) {
        authService.register(new RegisterRequest(username, "Pass123!", "Pass123!", username, role));
        return userRepository.findByUsername(username).orElseThrow();
    }

    private static void as(User user) {
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }

    private int hiddenRows(Long classId) {
        return jdbc.queryForObject("SELECT count(*) FROM user_hidden_class WHERE class_id = ?", Integer.class, classId);
    }
}
