package com.learnclass.assignment;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ContentDisposition;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.Instant;
import java.util.List;
import java.nio.charset.StandardCharsets;
import com.learnclass.common.CurrentUser;
import com.learnclass.common.BusinessException;
import com.learnclass.user.User;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import java.util.Map;

@RestController
public class AssignmentController {
    private final AssignmentService service;
    private final SubmissionService submissions;
    private final SubmissionClock submissionClock;
    private final SubmissionProcessingRegistry processing;
    private final SubmissionGradingService grading;

    public AssignmentController(AssignmentService service, SubmissionService submissions,
                                SubmissionClock submissionClock, SubmissionProcessingRegistry processing,
                                SubmissionGradingService grading) {
        this.service = service; this.submissions = submissions;
        this.submissionClock = submissionClock; this.processing = processing;
        this.grading = grading;
    }

    @PutMapping("/submissions/{id}/grade")
    public GradeResponse grade(@PathVariable Long id, @RequestBody GradeRequest request) {
        return grading.grade(id, CurrentUser.get(), request);
    }

    @PostMapping(value = "/assignments/{id}/submission", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AssignmentResponse.OwnSubmission> submit(@PathVariable Long id, MultipartHttpServletRequest request) {
        User user = CurrentUser.get();
        try (var received = processing.captureAndRegister(id, user.getId(), submissionClock)) {
            var allFiles = request.getMultiFileMap();
            if (allFiles.size() != 1 || !allFiles.containsKey("file") || allFiles.get("file").size() != 1) {
                throw new BusinessException(400, "VALIDATION_ERROR", "Cần đúng một file", Map.of("file", "Cần đúng một file"));
            }
            SubmissionService.SubmitResult result = submissions.submit(id, user, allFiles.getFirst("file"), received.receipt());
            return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK).body(result.submission());
        }
    }

    @GetMapping("/submissions/{id}/download")
    public ResponseEntity<Resource> downloadOwnSubmission(@PathVariable Long id) {
        AssignmentDownload file = submissions.download(id, CurrentUser.get());
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(file.fileSize())
                .header("X-Submission-File-Version", file.fileVersion())
                .header("Content-Disposition", ContentDisposition.attachment()
                        .filename(file.originalFileName(), StandardCharsets.UTF_8).build().toString())
                .body(file.resource());
    }

    @GetMapping("/assignments/{id}/submissions")
    public List<TeacherSubmissionResponse> listEligibleMembers(@PathVariable Long id) {
        return submissions.eligibleMembers(id);
    }

    @GetMapping("/classes/{classId}/assignments")
    public List<AssignmentResponse> listDrafts(@PathVariable Long classId) {
        return service.listDrafts(classId);
    }

    @GetMapping("/assignments/{id}")
    public AssignmentResponse getDraft(@PathVariable Long id) {
        return service.getDraft(id);
    }

    @PostMapping("/assignments/{id}/publish")
    public AssignmentResponse publish(@PathVariable Long id) {
        return service.publish(id);
    }

    @GetMapping("/assignments/{id}/attachment/download")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long id) {
        AssignmentDownload file = service.downloadAttachment(id);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(file.fileSize())
                .header("Content-Disposition", ContentDisposition.attachment()
                        .filename(file.originalFileName(), StandardCharsets.UTF_8).build().toString())
                .body(file.resource());
    }

    @PutMapping(value = "/assignments/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AssignmentResponse update(@PathVariable Long id, @RequestParam(required = false) String title,
                                          @RequestParam(required = false) String instructions,
                                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant deadline,
                                          @RequestParam(required = false) MultipartFile file,
                                          @RequestParam(defaultValue = "false") boolean removeAttachment) {
        return service.update(id, title, instructions, deadline, file, removeAttachment);
    }

    @DeleteMapping("/assignments/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/classes/{classId}/assignments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AssignmentResponse> createDraft(
            @PathVariable Long classId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String instructions,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant deadline,
            @RequestParam(required = false) MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDraft(classId, title, instructions, deadline, file));
    }
}
