package io.arconia.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.arconia.multitenancy.core.tenantdetails.TenantDetailsService;
import io.arconia.multitenancy.web.context.TenantIdentifier;

@SpringBootApplication
public class Application {

	static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}

record Shop(String tenant, String name, String currency) {}

@RestController
class ShopController {

	private final TenantDetailsService tenantDetailsService;

	ShopController(TenantDetailsService tenantDetailsService) {
		this.tenantDetailsService = tenantDetailsService;
	}

	// Arconia only lets requests from known and enabled tenants get here.
	@GetMapping("/shop")
	ResponseEntity<Shop> shop(@TenantIdentifier String tenantIdentifier) {
		var tenant = tenantDetailsService.loadTenantByIdentifier(tenantIdentifier);
		if (tenant == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(new Shop(tenant.identifier(), tenant.attribute("name", String.class),
				tenant.attribute("currency", String.class)));
	}

}
