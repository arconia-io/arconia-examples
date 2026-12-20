package io.arconia.demo;

import org.springframework.data.repository.ListCrudRepository;

interface PurchaseRepository extends ListCrudRepository<Purchase, Long> {}
