package com.takehome.delbo;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;


@Testcontainers
public abstract class AbstractTestContainerTest {

	@Container
	protected static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>( "postgres:16" )
			.withDatabaseName( "test_db" )
			.withUsername( "test" )
			.withPassword( "test" )
			.withStartupTimeout( Duration.ofMinutes( 2 ) );

	@Container
	protected static GenericContainer<?> redis = new GenericContainer<>( "redis:7-alpine" )
			.withExposedPorts( 6379 );


	@DynamicPropertySource
	static void configureProperties( DynamicPropertyRegistry registry ) {
		registry.add( "spring.datasource.url", postgres::getJdbcUrl );
		registry.add( "spring.datasource.username", postgres::getUsername );
		registry.add( "spring.datasource.password", postgres::getPassword );
		registry.add( "spring.jpa.hibernate.ddl-auto", () -> "create" );

		registry.add( "spring.data.redis.host", redis::getHost );
		registry.add( "spring.data.redis.port", () -> redis.getMappedPort( 6379 ) );
		registry.add( "spring.data.redis.timeout", () -> "5s" );
		registry.add( "spring.data.redis.connect-timeout", () -> "5000" );

	}

}
