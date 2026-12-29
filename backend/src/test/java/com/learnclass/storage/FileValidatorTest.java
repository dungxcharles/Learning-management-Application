package com.learnclass.storage;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for FileValidator — STO-01.01, Spec §5.3, NFR-03.
 */
class FileValidatorTest {

    private final FileValidator validator = new FileValidator();

    private MockMultipartFile file(String name, String contentType, long size) {
        byte[] content = new byte[(int) size];
        return new MockMultipartFile("file", name, contentType, content);
    }

    @Test
    void zeroByteFileIsRejected() {
        MockMultipartFile f = file("a.pdf", "application/pdf", 0);
        FileStorageException ex = assertThrows(FileStorageException.class,
                () -> validator.validate(f, AllowedType.DOC));
        assertEquals(400, ex.status());
    }

    @Test
    void exactly10MbIsAllowed() {
        MockMultipartFile f = file("a.pdf", "application/pdf", FileValidator.MAX_SIZE_BYTES);
        assertDoesNotThrow(() -> validator.validate(f, AllowedType.DOC));
    }

    @Test
    void over10MbIsRejected413() {
        MockMultipartFile f = file("a.pdf", "application/pdf", FileValidator.MAX_SIZE_BYTES + 1);
        FileStorageException ex = assertThrows(FileStorageException.class,
                () -> validator.validate(f, AllowedType.DOC));
        assertEquals(413, ex.status());
    }

    @Test
    void docAcceptsTxt() {
        MockMultipartFile f = file("notes.txt", "text/plain", 100);
        assertDoesNotThrow(() -> validator.validate(f, AllowedType.DOC));
    }

    @Test
    void asRejectsTxt() {
        MockMultipartFile f = file("notes.txt", "text/plain", 100);
        assertThrows(FileStorageException.class, () -> validator.validate(f, AllowedType.AS));
    }

    @Test
    void exeAndPngAreRejected() {
        assertThrows(FileStorageException.class,
                () -> validator.validate(file("a.exe", "application/octet-stream", 100), AllowedType.DOC));
        assertThrows(FileStorageException.class,
                () -> validator.validate(file("a.png", "image/png", 100), AllowedType.AS));
    }

    @Test
    void mimeMismatchIsRejected() {
        // .pdf extension but PNG mime → reject
        MockMultipartFile f = file("fake.pdf", "image/png", 100);
        assertThrows(FileStorageException.class, () -> validator.validate(f, AllowedType.DOC));
    }

    @Test
    void txtWithCharsetParameterIsAccepted_QA02() {
        MockMultipartFile utf8 = file("notes.txt", "text/plain; charset=utf-8", 32);
        MockMultipartFile upper = file("notes.txt", "TEXT/PLAIN; charset=UTF-8", 32);
        assertDoesNotThrow(() -> validator.validate(utf8, AllowedType.DOC));
        assertDoesNotThrow(() -> validator.validate(upper, AllowedType.DOC));
    }

    @Test
    void malformedMimeHeaderIsRejected400_QA02() {
        MockMultipartFile broken = file("notes.txt", "not a valid mime;;;", 32);
        FileStorageException ex = assertThrows(FileStorageException.class,
                () -> validator.validate(broken, AllowedType.DOC));
        assertEquals(400, ex.status());
    }

    @Test
    void sanitizeOriginalFilenameStripsPathAndControlChars_QA09() {
        assertEquals("passwd.pdf", FileValidator.sanitizeOriginalFilename("../../../../etc/passwd.pdf"));
        assertEquals("report.docx", FileValidator.sanitizeOriginalFilename("C:\\fakepath\\dir\\report.docx"));
        assertEquals("cleanname.txt", FileValidator.sanitizeOriginalFilename("  ../bad\r\n/clean\r\nname.txt  "));
        assertNull(FileValidator.sanitizeOriginalFilename(null));

        MockMultipartFile dotOnly = file("../../.pdf", "application/pdf", 16);
        FileStorageException ex = assertThrows(FileStorageException.class,
                () -> validator.validate(dotOnly, AllowedType.DOC));
        assertEquals(400, ex.status());
    }
}
