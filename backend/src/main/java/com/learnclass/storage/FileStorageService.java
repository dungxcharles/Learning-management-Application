package com.learnclass.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Shared secure file storage service — Spec §5.3, §8.4, NFR-03, NFR-05.
 *
 * Responsibilities (STO-01.02 → STO-01.06):
 *  - store(file): write file to disk as UUID, return metadata (STO-01.02/03)
 *  - replace(oldStoredPath, newFile): atomic replace — write new first,
 *    DB update is caller's job inside @Transactional; on any failure the old
 *    file + metadata are untouched (STO-01.04)
 *  - delete(storedPath): remove physical file after successful DB commit (STO-01.05)
 *  - openStream(storedPath): read current file via API only, never public static (STO-01.05)
 *  - findOrphans(referencedPaths): list files on disk with no DB reference —
 *    log only, never auto-delete (STO-01.06)
 *
 * The uploads/ directory is NOT exposed as a public static resource (Spec §5.3).
 */
@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    private final Path storageDir;
    private final FileValidator validator;

    public FileStorageService(
            @Value("${app.storage.dir:./uploads}") String storageDir,
            FileValidator validator) {
        this.storageDir = Paths.get(storageDir).toAbsolutePath().normalize();
        this.validator = validator;
        try {
            Files.createDirectories(this.storageDir);
        } catch (IOException e) {
            throw FileStorageException.storageError("Không tạo được thư mục lưu file: " + this.storageDir, e);
        }
    }

    /**
     * STO-01.02/03 — Store a new file.
     * Validates, writes to disk as UUID, returns metadata.
     * DB update is the caller's responsibility inside a @Transactional method.
     */
    public StoredFile store(MultipartFile file, AllowedType type) {
        validator.validate(file, type);
        String uuid = UUID.randomUUID().toString();
        Path target = storageDir.resolve(uuid);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            // Clean up partial file on failure
            try { Files.deleteIfExists(target); } catch (IOException ignored) {}
            throw FileStorageException.storageError("Ghi file lên đĩa thất bại", e);
        }
        String safeOriginalName = FileValidator.sanitizeOriginalFilename(file.getOriginalFilename());
        String normalizedMime = FileValidator.normalizeMime(file.getContentType());
        log.info("Stored file {} ({} bytes) as {}", safeOriginalName, file.getSize(), uuid);
        return new StoredFile(uuid, safeOriginalName, file.getSize(),
                normalizedMime != null ? normalizedMime : file.getContentType());
    }

    /**
     * STO-01.04 — Atomic replace helper: write the new file to disk first.
     * Returns the new StoredFile. The caller updates DB in a transaction;
     * if the DB update fails, the caller must call delete(newStoredPath) to
     * clean up the new file — the old file is never touched here.
     */
    public StoredFile writeNewVersion(MultipartFile file, AllowedType type) {
        return store(file, type);
    }

    /**
     * STO-01.05 — Delete a physical file after DB commit succeeded.
     * Used for both revoke-on-replace and delete-record cleanup.
     */
    public void delete(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) return;
        try {
            Path target = storageDir.resolve(storedPath).normalize();
            // Guard: must stay inside storageDir
            if (!target.startsWith(storageDir)) {
                log.warn("Từ chối xóa file ngoài thư mục lưu trữ: {}", storedPath);
                return;
            }
            Files.deleteIfExists(target);
            log.info("Deleted physical file {}", storedPath);
        } catch (IOException e) {
            // Spec §8.4: log and continue — never fail the DB transaction because of file cleanup
            log.error("Không xóa được file {}: {}", storedPath, e.getMessage());
        }
    }

    /**
     * STO-01.05 — Open a read stream for the current stored file.
     * Only called from a secured API endpoint after permission check (Spec §5.3).
     */
    public InputStream openStream(String storedPath) throws IOException {
        Path target = storageDir.resolve(storedPath).normalize();
        if (!target.startsWith(storageDir) || !Files.exists(target)) {
            throw new NoSuchFileException(storedPath);
        }
        return Files.newInputStream(target);
    }

    /**
     * STO-01.06 — Find orphan files: on disk but not in the referenced set.
     * Does NOT delete them — only returns the list for logging / later cleanup.
     */
    public List<String> findOrphans(List<String> referencedPaths) {
        List<String> orphans = new ArrayList<>();
        try (Stream<Path> stream = Files.list(storageDir)) {
            stream.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .filter(name -> !referencedPaths.contains(name))
                    .forEach(orphans::add);
        } catch (IOException e) {
            log.error("Lỗi khi quét file mồ côi: {}", e.getMessage());
        }
        if (!orphans.isEmpty()) {
            log.warn("Phát hiện {} file mồ côi (trên disk nhưng không có tham chiếu DB): {}",
                    orphans.size(), orphans);
        }
        return orphans;
    }

    public Path storageDir() {
        return storageDir;
    }
}
