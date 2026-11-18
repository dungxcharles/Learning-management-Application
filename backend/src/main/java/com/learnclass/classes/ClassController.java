package com.learnclass.classes;

import com.learnclass.classes.dto.ClassResponse;
import com.learnclass.classes.dto.CreateClassRequest;
import com.learnclass.classes.dto.JoinClassRequest;
import com.learnclass.classes.dto.JoinClassResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Class endpoints — /api/v1/classes/** (authenticated, JwtAuthFilter + AU-04).
 *
 * POST /classes      — CL-01: Teacher tạo lớp, trả 201 + ClassResponse (kèm joinCode).
 * POST /classes/join — CL-03: Student tham gia lớp bằng mã, trả 200 + JoinClassResponse.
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

    @PostMapping("/join")
    public ResponseEntity<JoinClassResponse> join(@RequestBody JoinClassRequest request) {
        return ResponseEntity.ok(classService.joinClass(request));
    }
}
