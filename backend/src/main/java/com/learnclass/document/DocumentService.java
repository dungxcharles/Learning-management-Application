package com.learnclass.document;

import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.notification.NotificationProducer;
import com.learnclass.storage.AllowedType;
import com.learnclass.storage.FileStorageException;
import com.learnclass.storage.FileStorageService;
import com.learnclass.storage.FileValidator;
import com.learnclass.storage.StoredFile;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;

import java.util.LinkedHashMap;
import java.util.Map;
import java.io.IOException;

/**
 * DOC module service — Spec §7.3, §5.3, §8.4.
 *
 * DOC-01 upload:
 *  - DOC-01.02: PESSIMISTIC_WRITE lock dòng `classes` (bàn giao CL-05.02) → chủ lớp (403/404)
 *    → validate title 3–200 (trim), description ≤ 5000, file bắt buộc (pdf/docx/txt, ≤ 10 MB,
 *    không rỗng, MIME khớp đuôi — FileValidator STO-01) → 400 fieldErrors / 413.
 *  - DOC-01.03: ghi file (UUID) TRƯỚC, rồi insert bản ghi trong cùng transaction. Đăng ký
 *    TransactionSynchronization: nếu transaction KHÔNG commit (lỗi DB/rollback) → xóa file vừa ghi
 *    ⇒ không có tài liệu khả dụng sai và không có file mồ côi. Chỉ trả 201 sau khi commit.
 */
@Service
public class DocumentService {

    private static final int MAX_FILENAME = 255;

    private final DocumentRepository documentRepository;
    private final ClassRepository classRepository;
    private final ClassMemberRepository classMemberRepository;
    private final FileStorageService storage;
    private final FileValidator validator;
    private final NotificationProducer notificationProducer;

    public DocumentService(DocumentRepository documentRepository, ClassRepository classRepository,
                           ClassMemberRepository classMemberRepository,
                           FileStorageService storage, FileValidator validator,
                           NotificationProducer notificationProducer) {
        this.documentRepository = documentRepository;
        this.classRepository = classRepository;
        this.classMemberRepository = classMemberRepository;
        this.storage = storage;
        this.validator = validator;
        this.notificationProducer = notificationProducer;
    }

    // ================= DOC-01 =================

    // ================= DOC-02 =================

    @Transactional(readOnly = true)
    public java.util.List<DocumentResponse> list(Long classId) {
        Clazz clazz = classRepository.findById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        User user = CurrentUser.get();
        boolean owner = user.getRole() == Role.TEACHER && clazz.getTeacherId().equals(user.getId());
        boolean member = user.getRole() == Role.STUDENT
                && classMemberRepository.existsByClassIdAndStudentId(classId, user.getId());
        if (!owner && !member) {
            throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền xem tài liệu của lớp này");
        }
        return documentRepository.findByClassIdOrderByCreatedAtDescIdDesc(classId)
                .stream().map(DocumentResponse::from).toList();
    }

    // ================= DOC-03 =================

    @Transactional(readOnly = true)
    public DocumentDownload download(Long documentId) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy tài liệu"));
        Clazz clazz = classRepository.findById(doc.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        User user = CurrentUser.get();
        boolean owner = user.getRole() == Role.TEACHER && clazz.getTeacherId().equals(user.getId());
        boolean member = user.getRole() == Role.STUDENT
                && classMemberRepository.existsByClassIdAndStudentId(clazz.getId(), user.getId());
        if (!owner && !member) {
            throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền tải tài liệu này");
        }
        try {
            return new DocumentDownload(new InputStreamResource(storage.openStream(doc.getStoredFilePath())),
                    doc.getOriginalFileName(), doc.getFileSize());
        } catch (IOException e) {
            throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy file tài liệu");
        }
    }

    // ================= DOC-04 =================

    @Transactional
    public DocumentResponse update(Long documentId, String rawTitle, String rawDescription, MultipartFile file) {
        Document doc = documentRepository.lockById(documentId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy tài liệu"));
        Clazz clazz = classRepository.findById(doc.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireOwner(clazz);

        Map<String, String> errors = validateMeta(rawTitle, rawDescription);
        throwIfErrors(errors);
        if (file != null && !file.isEmpty()) validateFile(file);
        else if (file != null) throwIfErrors(Map.of("file", "File rỗng không được phép tải lên"));

        String oldStoredPath = doc.getStoredFilePath();
        StoredFile replacement = null;
        if (file != null) {
            replacement = storage.writeNewVersion(file, AllowedType.DOC);
            deleteFileIfRolledBack(replacement.storedPath());
        }

        doc.setTitle(rawTitle.trim());
        doc.setDescription(normalizeDescription(rawDescription));
        doc.touch();
        if (replacement != null) {
            doc.replaceFile(replacement.originalName(), replacement.storedPath(),
                    replacement.contentType(), replacement.size());
            deleteFileAfterCommit(oldStoredPath);
        }
        return DocumentResponse.from(documentRepository.saveAndFlush(doc));
    }

    // ================= DOC-05 =================

    @Transactional
    public void delete(Long documentId) {
        Document doc = documentRepository.lockById(documentId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy tài liệu"));
        Clazz clazz = classRepository.findById(doc.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireOwner(clazz);
        String storedPath = doc.getStoredFilePath();
        documentRepository.delete(doc);
        documentRepository.flush();
        deleteFileAfterCommit(storedPath);
    }

    @Transactional
    public DocumentResponse upload(Long classId, String rawTitle, String rawDescription, MultipartFile file) {
        Clazz clazz = classRepository.lockById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireOwner(clazz);

        Map<String, String> errors = validateMeta(rawTitle, rawDescription);
        if (file == null || file.isEmpty()) {
            errors.put("file", file == null ? "Vui lòng chọn file tài liệu" : "File rỗng không được phép tải lên");
        }
        throwIfErrors(errors);
        validateFile(file);

        StoredFile stored = storage.store(file, AllowedType.DOC);
        deleteFileIfRolledBack(stored.storedPath());

        Document doc = new Document(clazz.getId(), rawTitle.trim(), normalizeDescription(rawDescription),
                stored.originalName(), stored.storedPath(), stored.contentType(), stored.size());
        Document saved = documentRepository.saveAndFlush(doc);
        notificationProducer.onDocumentUploaded(saved, CurrentUser.get().getId());
        return DocumentResponse.from(saved);
    }

    // ================= helpers =================

    /** Ma trận §4.2: Tạo/Sửa/Xóa tài liệu — chỉ Teacher chủ lớp. */
    private static void requireOwner(Clazz clazz) {
        User user = CurrentUser.get();
        if (user.getRole() != Role.TEACHER || !clazz.getTeacherId().equals(user.getId())) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher chủ lớp mới có quyền này");
        }
    }

    /** §5.1: Title bắt buộc 3–200 sau trim; Description tùy chọn ≤ 5000. */
    static Map<String, String> validateMeta(String rawTitle, String rawDescription) {
        Map<String, String> errors = new LinkedHashMap<>();
        String title = rawTitle == null ? "" : rawTitle.trim();
        if (title.isEmpty()) {
            errors.put("title", "Tiêu đề không được để trống");
        } else if (title.length() < 3 || title.length() > 200) {
            errors.put("title", "Tiêu đề phải từ 3 đến 200 ký tự");
        }
        if (rawDescription != null && rawDescription.trim().length() > 5000) {
            errors.put("description", "Mô tả tối đa 5000 ký tự");
        }
        return errors;
    }

    static String normalizeDescription(String raw) {
        if (raw == null) return null;
        String d = raw.trim();
        return d.isEmpty() ? null : d;
    }

    private static void throwIfErrors(Map<String, String> errors) {
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
        }
    }

    /** STO-01 FileValidator → lỗi §10.2: 400 fieldErrors.file hoặc 413 PAYLOAD_TOO_LARGE. */
    private void validateFile(MultipartFile file) {
        String name = file.getOriginalFilename();
        if (name != null && name.length() > MAX_FILENAME) {
            throwIfErrors(new LinkedHashMap<>(Map.of("file", "Tên file tối đa 255 ký tự")));
        }
        try {
            validator.validate(file, AllowedType.DOC);
        } catch (FileStorageException e) {
            if (e.status() == 413) {
                throw new BusinessException(413, "PAYLOAD_TOO_LARGE", e.getMessage(),
                        Map.of("file", e.getMessage()));
            }
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ",
                    Map.of("file", e.getMessage()));
        }
    }

    /** DOC-01.03 / DOC-04.03: file mới đã ghi nhưng transaction không commit → xóa file mới. */
    private void deleteFileIfRolledBack(String storedPath) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    storage.delete(storedPath);
                }
            }
        });
    }

    private void deleteFileAfterCommit(String storedPath) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                storage.delete(storedPath);
            }
        });
    }
}
