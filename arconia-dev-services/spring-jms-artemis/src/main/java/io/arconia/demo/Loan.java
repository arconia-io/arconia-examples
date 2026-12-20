package io.arconia.demo;

import java.time.Instant;

record Loan(String book, String reader, Instant dueAt) {}
