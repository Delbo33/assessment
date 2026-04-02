package com.takehome.delbo.spi.rating.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BracketEntity {

	private Long startUnits;
	private Long endUnits;
	private Long costPerUnit;

}
