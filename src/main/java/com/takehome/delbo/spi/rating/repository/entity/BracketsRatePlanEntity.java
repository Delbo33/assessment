package com.takehome.delbo.spi.rating.repository.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@DiscriminatorValue( "BRACKET" )
public class BracketsRatePlanEntity extends RatePlanEntity {

	@JdbcTypeCode( SqlTypes.JSON )
	@Column( name = "brackets", columnDefinition = "jsonb" )
	private List<BracketEntity> brackets;

}
