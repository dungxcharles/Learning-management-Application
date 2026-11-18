package com.learnclass.classes;

import com.learnclass.classes.dto.ClassResponse;
import com.learnclass.classes.dto.CreateClassRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Class endpoints — /api/v1/classes/** (authenticated, JwtAuthFilter + AU-04).
 *
 * POST /classes — CL-01: Teacher tạo lớp, trả 201 + ClassResponse (kèm joinCode).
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
}
