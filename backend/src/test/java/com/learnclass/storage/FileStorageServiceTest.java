package com.learnclass.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for FileStorageService — STO-01.02 → STO-01.06, Spec §5.3, §8.4, NFR-05.
 */
class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    private FileStorageService service;

    @BeforeEach
    void setUp() {
        service = new FileStorageService(tempDir.toString(), new FileValidator());
    }

    private MockMultipartFile pdf(String name, long size) {
        return new MockMultipartFile("file", name, "application/pdf", new byte[(int) size]);
    }

    @Test
    void storeWritesUuidFileAndReturnsMetadata() throws Exception {
        StoredFile stored = service.store(pdf("lecture.pdf", 1024), AllowedType.DOC);
        assertNotNull(stored.storedPath());
        assertTrue(stored.storedPath().matches("[0-9a-f-]{36}"));
        assertEquals("lecture.pdf", stored.originalName());
        assertEquals(1024, stored.size());
        assertTrue(Files.exists(tempDir.resolve(stored.storedPath())));
    }

    @Test
    void replaceFailureKeepsOldFileIntact() throws Exception {
        // Simulate: store old file
        StoredFile oldFile = service.store(pdf("old.pdf", 100), AllowedType.DOC);
        Path oldPath = tempDir.resolve(oldFile.storedPath());
        assertTrue(Files.exists(oldPath));

        // New file written to disk (atomic replace step 1 succeeds)
        StoredFile newFile = service.writeNewVersion(pdf("new.pdf", 200), AllowedType.DOC);
        assertTrue(Files.exists(tempDir.resolve(newFile.storedPath())));

        // Simulate DB failure → caller rolls back by deleting the NEW file only
        service.delete(newFile.storedPath());

        // Old file must still be there and readable (NFR-05)
        assertTrue(Files.exists(oldPath));
        assertEquals(100, Files.size(oldPath));
        assertFalse(Files.exists(tempDir.resolve(newFile.storedPath())));
    }

    @Test
    void deleteRemovesPhysicalFile() throws Exception {
        StoredFile stored = service.store(pdf("to-delete.pdf", 50), AllowedType.DOC);
        Path p = tempDir.resolve(stored.storedPath());
        assertTrue(Files.exists(p));
        service.delete(stored.storedPath());
        assertFalse(Files.exists(p));
    }

    @Test
    void deleteIgnoresPathOutsideStorageDir() throws Exception {
        // Path traversal guard
        service.delete("../../etc/passwd");
        // No exception, no deletion outside dir
    }

    @Test
    void findOrphansListsUnreferencedFiles() throws Exception {
        StoredFile a = service.store(pdf("a.pdf", 10), AllowedType.DOC);
        StoredFile b = service.store(pdf("b.pdf", 10), AllowedType.DOC);
        service.store(pdf("c.pdf", 10), AllowedType.DOC); // orphan (not referenced)

        List<String> orphans = service.findOrphans(List.of(a.storedPath(), b.storedPath()));
        assertEquals(1, orphans.size());
    }

    @Test
    void openStreamReadsCurrentFile() throws Exception {
        StoredFile stored = service.store(pdf("read.pdf", 42), AllowedType.AS);
        var in = service.openStream(stored.storedPath());
        assertEquals(42, in.readAllBytes().length);
        in.close();
    }

    @Test
    void storeSanitizesOriginalFilenameAndNormalizesMime_QA02_QA09() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "../../dir/evil\r\nnotes.txt",
                "text/plain; charset=utf-8",
                "hello world".getBytes()
        );
        StoredFile stored = service.store(file, AllowedType.DOC);
        assertEquals("evilnotes.txt", stored.originalName());
        assertEquals("text/plain", stored.contentType());
        assertTrue(Files.exists(tempDir.resolve(stored.storedPath())));
    }
}
