package com.takehome.delbo.spi.rating.repository.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table( name = "subscriber" )
public class SubscriberEntity {

	@Id
	@Column( name = "msisdn", nullable = false, length = 20 )
	private String msisdn;

	@Column( name = "voice_rate_plan_id", nullable = false, length = 20 )
	private Long voiceRatePlanId;

	@Column( name = "sms_rate_plan_id", nullable = false, length = 20 )
	private Long smsRatePlanId;

	@Column( name = "data_rate_plan_id", nullable = false, length = 20 )
	private Long dataRatePlanId;

	@Column( name = "credit", precision = 19, scale = 2 )
	private long credit;

	@Version
	@Column( nullable = false )
	private Long version;
}
