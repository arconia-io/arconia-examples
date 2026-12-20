package io.arconia.demo;

import java.util.UUID;

// The message published to RabbitMQ when a customer places an order.
record OrderAccepted(UUID orderId, String isbn, int quantity) {}
