package com.takehome.delbo.spi.rating.repository.jpa;

import com.takehome.delbo.spi.rating.repository.entity.RatePlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RatePlanJPARepository extends JpaRepository<RatePlanEntity, Long> {


}
