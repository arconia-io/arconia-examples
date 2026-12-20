package io.arconia.demo;

// The event published to Kafka for each sale.
record BookSold(String isbn, int quantity) {}
