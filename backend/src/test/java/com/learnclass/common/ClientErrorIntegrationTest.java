package com.learnclass.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnclass.TestDbCleaner;
import com.learnclass.storage.FileStorageService;
import com.learnclass.user.AuthService;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** SUP-03, SUP-11, SUP-12 (Spec §10.2): lỗi do client phải là 4xx với ApiError chuẩn, không rơi vào 500 và không ghi log ERROR. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(OutputCaptureExtension.class)
class ClientErrorIntegrationTest {

    private static final String BOUNDARY = "sup03-boundary";
    private static final String LOGIN_JSON = "{\"username\":\"sup03_teacher\",\"password\":\"Pass123!\"}";

    @LocalServerPort
    int port;
    @Autowired
    AuthService authService;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    ObjectMapper json;
    @Autowired
    FileStorageService storage;

    final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    String token;
    long classId;

    @BeforeEach
    void setUp() throws Exception {
        TestDbCleaner.cleanAll(jdbc);
        authService.register(new RegisterRequest("sup03_teacher", "Pass123!", "Pass123!", "Teacher", "TEACHER"));
        token = authService.login(new LoginRequest("sup03_teacher", "Pass123!")).accessToken();
        HttpResponse<String> created = post("/classes", "application/json", "application/json",
                "{\"name\":\"SUP-03 Class\"}".getBytes(StandardCharsets.UTF_8));
        classId = json.readTree(created.body()).get("id").asLong();
    }

    @AfterEach
    void tearDown() {
        TestDbCleaner.cleanAll(jdbc);
    }

    @Test
    void loginWithTextPlain_415(CapturedOutput output) throws Exception {
        assertApiError(post("/auth/login", "text/plain", "application/json", LOGIN_JSON.getBytes(StandardCharsets.UTF_8)),
                415, "UNSUPPORTED_MEDIA_TYPE");
        assertNoErrorLog(output);
    }

    @Test
    void loginWithUnsupportedAccept_406StillReturnsJsonError(CapturedOutput output) throws Exception {
        assertApiError(post("/auth/login", "application/json", "application/xml", LOGIN_JSON.getBytes(StandardCharsets.UTF_8)),
                406, "NOT_ACCEPTABLE");
        assertNoErrorLog(output);
    }

    @Test
    void businessErrorWithUnsupportedAccept_keepsItsOwnStatusAndCode(CapturedOutput output) throws Exception {
        assertApiError(post("/auth/login", "application/json", "application/xml",
                LOGIN_JSON.replace("Pass123!", "wrong-pass").getBytes(StandardCharsets.UTF_8)), 401, "AUTH_INVALID");
        assertFalse(output.getAll().contains("threw exception"), "Body lỗi phải ghi được dù Accept không hỗ trợ JSON");
    }

    @Test
    void malformedMultipart_400(CapturedOutput output) throws Exception {
        String path = "/classes/" + classId + "/documents";
        byte[] truncated = ("--" + BOUNDARY + "\r\nContent-Disposition: form-data; name=\"title\"\r\n\r\nLect")
                .getBytes(StandardCharsets.UTF_8);
        assertApiError(post(path, "multipart/form-data", "application/json", truncated), 400, "BAD_REQUEST");
        assertApiError(post(path, "multipart/form-data; boundary=" + BOUNDARY, "application/json", truncated),
                400, "BAD_REQUEST");
        assertNoErrorLog(output);
    }

    @Test
    void uploadWithoutFilePart_400() throws Exception {
        JsonNode body = assertApiError(post("/classes/" + classId + "/documents",
                "multipart/form-data; boundary=" + BOUNDARY, "application/json", multipartBody(null)),
                400, "VALIDATION_ERROR");
        assertTrue(body.get("fieldErrors").has("file"), body.toString());
    }

    @Test
    void uploadOver10Mb_still413(CapturedOutput output) throws Exception {
        JsonNode body = assertApiError(post("/classes/" + classId + "/documents",
                "multipart/form-data; boundary=" + BOUNDARY, "application/json",
                multipartBody(new byte[10 * 1024 * 1024 + 1])), 413, "PAYLOAD_TOO_LARGE");
        assertTrue(body.get("fieldErrors").has("file"), body.toString());
        assertNoErrorLog(output);
    }

    /** SUP-11: vượt max-request-size 12 MB và mức nuốt mặc định 2 MB của Tomcat, client vẫn phải đọc được 413. */
    @Test
    void uploadFarOver12Mb_returns413InsteadOfConnectionReset() throws Exception {
        assertApiError(post("/classes/" + classId + "/documents",
                "multipart/form-data; boundary=" + BOUNDARY, "application/json",
                multipartBody(new byte[40 * 1024 * 1024])), 413, "PAYLOAD_TOO_LARGE");
    }

    /** SUP-12: lỗi ghi đĩa là lỗi máy chủ: mã riêng, không gắn vào field `file`, có log kèm nguyên nhân. */
    @Test
    void storageWriteFailure_500StorageErrorWithCauseLogged(CapturedOutput output) throws Exception {
        Path dir = storage.storageDir();
        Path moved = dir.resolveSibling(dir.getFileName() + "-sup12");
        Files.move(dir, moved);
        try {
            JsonNode body = assertApiError(post("/classes/" + classId + "/documents",
                    "multipart/form-data; boundary=" + BOUNDARY, "application/json", multipartBody(new byte[10])),
                    500, "STORAGE_ERROR");
            assertTrue(body.get("fieldErrors").isNull(), body.toString());
            assertFalse(body.toString().contains(dir.toString()), "Không lộ đường dẫn máy chủ");
        } finally {
            Files.move(moved, dir);
        }
        assertTrue(output.getAll().contains("Caused by: java.nio.file.NoSuchFileException"), "Log phải giữ nguyên nhân");
    }

    /** Không endpoint thật nào hiện khai báo tham số/part bắt buộc, nên kiểm handler bằng controller giả. */
    @Test
    void missingRequiredParameterOrPart_400WithItsName() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new RequiredInputsController())
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(get("/param"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors.type").exists());
        mvc.perform(multipart("/part").file(new MockMultipartFile("other", new byte[]{1})))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors.file").exists());
    }

    @RestController
    static class RequiredInputsController {
        @GetMapping("/param")
        String param(@RequestParam("type") String type) {
            return type;
        }

        @PostMapping("/part")
        String part(@RequestPart("file") MultipartFile file) {
            return file.getName();
        }
    }

    private HttpResponse<String> post(String path, String contentType, String accept, byte[] body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1" + path))
                .header("Content-Type", contentType)
                .header("Accept", accept)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body));
        if (!path.startsWith("/auth/")) request.header("Authorization", "Bearer " + token);
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static byte[] multipartBody(byte[] file) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(("--" + BOUNDARY + "\r\nContent-Disposition: form-data; name=\"title\"\r\n\r\nLecture 1\r\n")
                .getBytes(StandardCharsets.UTF_8));
        if (file != null) {
            out.write(("--" + BOUNDARY + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"a.pdf\"\r\n"
                    + "Content-Type: application/pdf\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            out.write(file);
            out.write("\r\n".getBytes(StandardCharsets.UTF_8));
        }
        out.write(("--" + BOUNDARY + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return out.toByteArray();
    }

    private JsonNode assertApiError(HttpResponse<String> res, int status, String errorCode) throws Exception {
        assertEquals(status, res.statusCode(), res.body());
        assertTrue(res.headers().firstValue("Content-Type").orElse("").startsWith(MediaType.APPLICATION_JSON_VALUE));
        JsonNode body = json.readTree(res.body());
        assertEquals(status, body.get("status").asInt());
        assertEquals(errorCode, body.get("errorCode").asText());
        assertFalse(body.get("message").asText().isBlank());
        assertTrue(body.hasNonNull("timestamp"));
        return body;
    }

    private static void assertNoErrorLog(CapturedOutput output) {
        assertFalse(output.getAll().contains("Unhandled exception"), "Lỗi client không được ghi log ERROR");
    }
}
