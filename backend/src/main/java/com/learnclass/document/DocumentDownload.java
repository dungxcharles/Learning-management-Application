package com.learnclass.document;

import org.springframework.core.io.Resource;

public record DocumentDownload(Resource resource, String originalFileName, long fileSize) {
}
