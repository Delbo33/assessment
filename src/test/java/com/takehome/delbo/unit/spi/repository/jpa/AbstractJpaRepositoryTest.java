package com.takehome.delbo.unit.spi.repository.jpa;

import com.takehome.delbo.AbstractTestContainerTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

@DataJpaTest
public abstract class AbstractJpaRepositoryTest extends AbstractTestContainerTest {

	@Autowired
	protected TestEntityManager em;
}
