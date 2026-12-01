package com.learnclass.assignment;

import org.springframework.core.io.Resource;

public record AssignmentDownload(Resource resource, String originalFileName, long fileSize, String fileVersion) {
    public AssignmentDownload(Resource resource, String originalFileName, long fileSize) {
        this(resource, originalFileName, fileSize, null);
    }
}
