package com.learnclass.assignment;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** STO writes each file to a fresh UUID, even when the original filename is unchanged. */
final class SubmissionFileVersion {
    private SubmissionFileVersion() {}
    static String of(Submission submission) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(submission.getStoredFilePath().getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}
