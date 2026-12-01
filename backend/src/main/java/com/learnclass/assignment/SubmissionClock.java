package com.learnclass.assignment;

import org.springframework.stereotype.Component;
import java.time.Clock;

@Component
class SubmissionClock {
    SubmissionReceipt capture() { return SubmissionReceipt.capture(Clock.systemUTC()); }
}
