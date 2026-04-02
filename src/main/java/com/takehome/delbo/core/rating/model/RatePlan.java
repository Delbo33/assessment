package com.takehome.delbo.core.rating.model;


import lombok.Data;
import lombok.experimental.SuperBuilder;

/**
 * Rate plan abstract model
 */
@Data
@SuperBuilder
public abstract class RatePlan {
	Long id;
}
