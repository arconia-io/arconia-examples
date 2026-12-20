package io.arconia.demo;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

// Public, like the repository, since the code Spring generates for native executables uses both from another package.
@Node
public record Book(@Id String title, String author) {}
