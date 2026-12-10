package com.candidatehub.candidate.entity;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.BatchSize;

import com.candidatehub.candidate.constants.CandidateStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "candidate", uniqueConstraints = @UniqueConstraint(columnNames = "email"), indexes = {
		@Index(name = "idx_candidate_experience", columnList = "years_of_experience"),
		@Index(name = "idx_candidate_status", columnList = "status"),
		@Index(name = "idx_candidate_created_at", columnList = "created_at, id") })
public class Candidate {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "first_name", nullable = false, length = 100)
	private String firstName;

	@Column(name = "last_name", nullable = false, length = 100)
	private String lastName;

	@Column(name = "email", nullable = false, length = 250)
	private String email;

	@Column(name = "phone")
	private Long phone;

	@Column(name = "current_title", length = 150)
	private String currentTitle;

	@Column(name = "current_company", length = 150)
	private String currentCompany;

	@Column(length = 100)
	private String city;

	@Column(length = 100)
	private String country;

	@Builder.Default
	@Column(name = "years_of_experience", nullable = false)
	private Float yearsOfExperience = 0f;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private CandidateStatus status = CandidateStatus.NEW;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "last_updated_at", nullable = false)
	private LocalDateTime lastUpdatedAt;

	@Builder.Default
	@BatchSize(size = 100)
	@ManyToMany
	@JoinTable(name = "candidate_skills", joinColumns = @JoinColumn(name = "candidate_id"), inverseJoinColumns = @JoinColumn(name = "skill_id"), indexes = @Index(name = "idx_candidate_skills_skill", columnList = "skill_id, candidate_id"))
	private Set<Skill> skillSet = new HashSet<>();

	@PrePersist
	void onCreate() {

		this.createdAt = LocalDateTime.now();
		this.lastUpdatedAt = this.createdAt;
	}

	@PreUpdate
	void onUpdate() {

		this.lastUpdatedAt = LocalDateTime.now();
	}

}
