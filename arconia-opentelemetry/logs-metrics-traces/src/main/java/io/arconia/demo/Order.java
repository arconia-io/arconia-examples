package io.arconia.demo;

import java.util.UUID;

record Order(UUID id, String title, int quantity) {}
