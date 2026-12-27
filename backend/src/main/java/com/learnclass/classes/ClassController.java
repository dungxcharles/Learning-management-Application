package com.learnclass.classes;

import com.learnclass.classes.dto.ClassDetailResponse;
import com.learnclass.classes.dto.ClassListItemResponse;
import com.learnclass.classes.dto.ClassResponse;
import com.learnclass.classes.dto.CreateClassRequest;
import com.learnclass.classes.dto.JoinClassRequest;
import com.learnclass.classes.dto.JoinClassResponse;
import com.learnclass.classes.dto.MemberResponse;
import com.learnclass.classes.dto.MessageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Class endpoints — /api/v1/classes/** (authenticated, JwtAuthFilter + AU-04).
 *
 * POST /classes            — CL-01: Teacher tạo lớp, trả 201 + ClassResponse (kèm joinCode).
 * GET  /classes            — CL-02.01: danh sách theo vai trò (teacher: sở hữu / student: đã join).
 * GET  /classes/{id}       — CL-02.02: chi tiết theo vai trò (owner đủ joinCode; member không có).
 * PUT  /classes/{id}       — CL-02.03: sửa lớp, chỉ chủ lớp.
 * GET  /classes/{id}/members — CL-02.02: danh sách thành viên, chỉ Teacher chủ lớp (U-14).
 * POST /classes/join       — CL-03: Student tham gia lớp bằng mã, trả 200 + JoinClassResponse.
 * POST /classes/{id}/leave — CL-04.01: Student tự rời lớp (409 nếu đã có attempt/submission).
 * DELETE /classes/{id}/members/{studentId} — CL-04.01: Teacher chủ lớp xóa thành viên (cùng rule 409).
 * DELETE /classes/{id}     — CL-05: Teacher chủ lớp xóa lớp RỖNG (409 CLASS_NOT_EMPTY nếu còn dữ liệu).
 */
@RestController
@RequestMapping("/classes")
public class ClassController {

    private final ClassService classService;

    public ClassController(ClassService classService) {
        this.classService = classService;
    }

    @PostMapping
    public ResponseEntity<ClassResponse> create(@RequestBody CreateClassRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(classService.createClass(request));
    }

    @GetMapping
    public ResponseEntity<List<ClassListItemResponse>> list(
            @RequestParam(name = "includeHidden", defaultValue = "false") boolean includeHidden) {
        return ResponseEntity.ok(classService.listClasses(includeHidden));
    }

    @PostMapping("/{id}/hide")
    public ResponseEntity<Void> hide(@PathVariable Long id) {
        classService.hideClass(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/hide")
    public ResponseEntity<Void> unhide(@PathVariable Long id) {
        classService.unhideClass(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClassDetailResponse> detail(@PathVariable Long id) {
        return ResponseEntity.ok(classService.getClassDetail(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClassResponse> update(@PathVariable Long id, @RequestBody CreateClassRequest request) {
        return ResponseEntity.ok(classService.updateClass(id, request));
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<List<MemberResponse>> members(@PathVariable Long id) {
        return ResponseEntity.ok(classService.getMembers(id));
    }

    @PostMapping("/join")
    public ResponseEntity<JoinClassResponse> join(@RequestBody JoinClassRequest request) {
        return ResponseEntity.ok(classService.joinClass(request));
    }

    @PostMapping("/{id}/leave")
    public ResponseEntity<MessageResponse> leave(@PathVariable Long id) {
        classService.leaveClass(id);
        return ResponseEntity.ok(new MessageResponse("Bạn đã rời lớp học"));
    }

    @DeleteMapping("/{id}/members/{studentId}")
    public ResponseEntity<MessageResponse> removeMember(@PathVariable Long id, @PathVariable Long studentId) {
        classService.removeMember(id, studentId);
        return ResponseEntity.ok(new MessageResponse("Đã xóa thành viên khỏi lớp"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        classService.deleteClass(id);
        return ResponseEntity.ok(new MessageResponse("Đã xóa lớp học"));
    }
}
