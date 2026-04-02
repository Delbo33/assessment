package com.takehome.delbo.core.rating.model;

import lombok.Builder;
import lombok.Value;


@Value
@Builder
public class Cdr {
	String msisdn;

	ServiceType serviceType;
	long units;
	String networkNodeId;
}
