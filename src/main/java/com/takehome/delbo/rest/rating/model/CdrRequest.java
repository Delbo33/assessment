package com.takehome.delbo.rest.rating.model;

import com.takehome.delbo.core.rating.model.ServiceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

@Value
@Builder
@Jacksonized
public class CdrRequest {

	@NotBlank
	String msisdn;

	@NotNull
	ServiceType serviceType;

	long units;

	String networkNodeId;
}
