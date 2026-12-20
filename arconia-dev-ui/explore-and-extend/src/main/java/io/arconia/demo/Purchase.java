package io.arconia.demo;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table
record Purchase(@Id Long id, String isbn, int quantity, Instant purchasedAt) {}
