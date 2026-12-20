package io.arconia.demo;

import java.util.Map;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.arconia.multitenancy.core.resolution.TenantIdentifierValidator;
import io.arconia.multitenancy.core.tenantdetails.TenantDetailsService;
import io.arconia.multitenancy.web.context.TenantIdentifier;

@SpringBootApplication
public class Application {

	static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	@Bean
	ApplicationRunner registerTenants(TenantRepository tenantRepository) {
		return _ -> {
			tenantRepository.save("dukes", true, Map.of("name", "Dukes Books", "currency", "EUR"));
			tenantRepository.save("beans", true, Map.of("name", "Beans & Books", "currency", "DKK"));
			tenantRepository.save("pixie", false, Map.of("name", "Pixie Tales", "currency", "GBP"));
		};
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

record TenantRegistration(boolean enabled, Map<String, String> attributes) {}

// Not resolved to a tenant, since it manages all of them. In a real application, only let administrators use it.
@RestController
class TenantAdminController {

	private final TenantRepository tenantRepository;
	private final TenantIdentifierValidator tenantIdentifierValidator;

	TenantAdminController(TenantRepository tenantRepository, TenantIdentifierValidator tenantIdentifierValidator) {
		this.tenantRepository = tenantRepository;
		this.tenantIdentifierValidator = tenantIdentifierValidator;
	}

	@PutMapping("/admin/tenants/{identifier}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void saveTenant(@PathVariable String identifier, @RequestBody TenantRegistration registration) {
		tenantIdentifierValidator.validate(identifier);
		tenantRepository.save(identifier, registration.enabled(), registration.attributes());
	}

}

// Writes to the tables Arconia reads the tenants from.
@Repository
class TenantRepository {

	private final JdbcClient jdbcClient;

	TenantRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	@Transactional
	public void save(String identifier, boolean enabled, Map<String, String> attributes) {
		Integer tenantId = jdbcClient.sql("""
			INSERT INTO tenant_details (identifier, enabled)
			VALUES (:identifier, :enabled)
			ON CONFLICT (identifier) DO UPDATE SET enabled = excluded.enabled
			RETURNING id
			""")
			.param("identifier", identifier)
			.param("enabled", enabled)
			.query(Integer.class)
			.single();

		attributes.forEach((name, value) -> jdbcClient.sql("""
			INSERT INTO tenant_details_attributes (tenant_id, attribute_name, attribute_value)
			VALUES (:tenantId, :name, :value)
			ON CONFLICT (tenant_id, attribute_name) DO UPDATE SET attribute_value = excluded.attribute_value
			""")
			.param("tenantId", tenantId)
			.param("name", name)
			.param("value", value)
			.update());
	}

}
