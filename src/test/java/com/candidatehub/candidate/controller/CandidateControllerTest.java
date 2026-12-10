package com.candidatehub.candidate.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.candidatehub.candidate.constants.CandidateStatus;
import com.candidatehub.candidate.dto.CandidateRequest;
import com.candidatehub.candidate.dto.CandidateResponse;
import com.candidatehub.candidate.dto.PageResponse;
import com.candidatehub.candidate.dto.Response;
import com.candidatehub.candidate.dto.SkillDto;
import com.candidatehub.candidate.exception.CandidateAlreadyExistsException;
import com.candidatehub.candidate.exception.CandidateNotFoundException;
import com.candidatehub.candidate.exception.DuplicateEmailException;
import com.candidatehub.candidate.exception.InvalidExperienceRangeException;
import com.candidatehub.candidate.service.CandidateService;
import com.candidatehub.constants.AppConstants;
import com.candidatehub.exception.GlobalExceptionHandler;
import com.candidatehub.exception.InvalidRequestException;
import com.candidatehub.security.config.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(CandidateController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class CandidateControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockitoBean
	private CandidateService candidateService;

	@MockitoBean
	private JwtAuthenticationFilter jwtAuthenticationFilter;

	private CandidateRequest validRequest() {
		return new CandidateRequest(null, "Alice", "Smith", "alice@example.com", 9876543210L, "Backend Engineer",
				"Acme Corp", "Bengaluru", "India", 4.5f, CandidateStatus.NEW,
				Set.of(new SkillDto(null, "Java"), new SkillDto(null, "Spring Boot")));
	}

	@Test
	void saveCandidate_validRequest_returnsCreated() throws Exception {
		Response serviceResponse = Response.builder().status(AppConstants.SUCCESS)
				.message("Candidate data successfully saved!").build();
		when(candidateService.saveCandidateDetails(any(CandidateRequest.class))).thenReturn(serviceResponse);

		mockMvc.perform(post("/api/v1/candidates/save").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(validRequest()))).andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value(AppConstants.SUCCESS))
				.andExpect(jsonPath("$.message").value("Candidate data successfully saved!"));

		verify(candidateService).saveCandidateDetails(any(CandidateRequest.class));
	}

	@Test
	void saveCandidate_invalidFields_returnsBadRequest() throws Exception {
		CandidateRequest invalid = validRequest();
		invalid.setFirstName(" ");
		invalid.setEmail("not-an-email");
		invalid.setPhone(12345L);
		invalid.setYearsOfExperience(-1.0f);
		invalid.setStatus(null);
		invalid.setSkillSet(Set.of(new SkillDto(null, " ")));

		mockMvc.perform(post("/api/v1/candidates/save").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(invalid))).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(AppConstants.FAILED))
				.andExpect(jsonPath("$.statusCode").value(400))
				.andExpect(jsonPath("$.message", containsString("First name is required")))
				.andExpect(jsonPath("$.message", containsString("Email must be a valid email address")))
				.andExpect(jsonPath("$.message", containsString("Mobile number must be at least 10 digits")))
				.andExpect(jsonPath("$.message", containsString("Years of experience must be at least 0")))
				.andExpect(jsonPath("$.message", containsString("Candidate status is required")))
				.andExpect(jsonPath("$.message", containsString("Skill name must not be blank")));

		verifyNoInteractions(candidateService);
	}

	@Test
	void saveCandidate_malformedJsonOrInvalidEnum_returnsBadRequest() throws Exception {
		String badJson = """
				{
				  "firstName": "Alice",
				  "lastName": "Smith",
				  "email": "alice@example.com",
				  "yearsOfExperience": 3.0,
				  "status": "INVALID_STATUS"
				}
				""";

		mockMvc.perform(post("/api/v1/candidates/save").contentType(MediaType.APPLICATION_JSON).content(badJson))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(AppConstants.FAILED))
				.andExpect(jsonPath("$.statusCode").value(400))
				.andExpect(jsonPath("$.message").value("Malformed JSON request or invalid field value."));

		verifyNoInteractions(candidateService);
	}

	@Test
	void saveCandidate_duplicateEmail_returnsConflict() throws Exception {
		when(candidateService.saveCandidateDetails(any(CandidateRequest.class)))
				.thenThrow(new DuplicateEmailException("Candidate details already exists for given email-id."));

		mockMvc.perform(post("/api/v1/candidates/save")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(validRequest())))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(AppConstants.FAILED))
				.andExpect(jsonPath("$.statusCode").value(409))
				.andExpect(jsonPath("$.message").value("Candidate details already exists for given email-id."));
	}

	@Test
	void saveCandidate_constraintViolationConflict_returnsConflict() throws Exception {
		when(candidateService.saveCandidateDetails(any(CandidateRequest.class)))
				.thenThrow(new CandidateAlreadyExistsException("Candidate already exists for the given email."));

		mockMvc.perform(post("/api/v1/candidates/save")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(validRequest())))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(AppConstants.FAILED))
				.andExpect(jsonPath("$.statusCode").value(409));
	}

	@Test
	void getCandidateByEmail_found_returnsOk() throws Exception {
		UUID id = UUID.randomUUID();
		CandidateResponse candidateData = CandidateResponse.builder().id(id).firstName("Alice").lastName("Smith")
				.email("alice@example.com").yearsOfExperience(4.5f).status(CandidateStatus.NEW)
				.createdAt(LocalDateTime.now()).lastUpdatedAt(LocalDateTime.now())
				.skillSet(Set.of(new SkillDto(1L, "java"))).build();

		Response response = Response.builder().status(AppConstants.SUCCESS)
				.message("Candidate data fetched successfully!").data(candidateData).build();

		when(candidateService.getCandidateDetails("alice@example.com")).thenReturn(response);

		mockMvc.perform(get("/api/v1/candidates/{email}", "alice@example.com")).andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value(AppConstants.SUCCESS))
				.andExpect(jsonPath("$.data.id").value(id.toString()))
				.andExpect(jsonPath("$.data.email").value("alice@example.com"));
	}

	@Test
	void getCandidateByEmail_notFound_returnsNotFound() throws Exception {
		when(candidateService.getCandidateDetails("missing@example.com"))
				.thenThrow(new CandidateNotFoundException("No candidate details found for given email-id!"));

		mockMvc.perform(get("/api/v1/candidates/{email}", "missing@example.com"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(AppConstants.FAILED))
				.andExpect(jsonPath("$.statusCode").value(404));
	}

	@Test
	void getCandidateByEmail_blankEmail_returnsBadRequest() throws Exception {
		when(candidateService.getCandidateDetails("   "))
				.thenThrow(new InvalidRequestException("Email must not be null or empty."));

		mockMvc.perform(get("/api/v1/candidates/{email}", "   "))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(AppConstants.FAILED))
				.andExpect(jsonPath("$.statusCode").value(400));
	}

	@Test
	void updateCandidate_validRequest_returnsOk() throws Exception {
		CandidateRequest updateReq = validRequest();
		updateReq.setId(UUID.randomUUID().toString());
		Response response = Response.builder().status(AppConstants.SUCCESS)
				.message("Candidate data successfully modified!").build();

		when(candidateService.updateCandidateDetails(any(CandidateRequest.class))).thenReturn(response);

		mockMvc.perform(put("/api/v1/candidates/update").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updateReq))).andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value(AppConstants.SUCCESS))
				.andExpect(jsonPath("$.message").value("Candidate data successfully modified!"));
	}

	@Test
	void updateCandidate_notFound_returnsNotFound() throws Exception {
		CandidateRequest updateReq = validRequest();
		updateReq.setId(UUID.randomUUID().toString());
		when(candidateService.updateCandidateDetails(any(CandidateRequest.class)))
				.thenThrow(new CandidateNotFoundException("No candidate details found to update!"));

		mockMvc.perform(put("/api/v1/candidates/update").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updateReq))).andExpect(status().isNotFound())
				.andExpect(jsonPath("$.statusCode").value(404));
	}

	@Test
	void updateCandidate_invalidId_returnsBadRequest() throws Exception {
		CandidateRequest updateReq = validRequest();
		updateReq.setId("not-a-uuid");
		when(candidateService.updateCandidateDetails(any(CandidateRequest.class)))
				.thenThrow(new InvalidRequestException("Invalid candidate id."));

		mockMvc.perform(put("/api/v1/candidates/update").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updateReq))).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.statusCode").value(400));
	}

	@Test
	void deleteCandidate_validId_returnsOk() throws Exception {
		String id = UUID.randomUUID().toString();
		Response response = Response.builder().status(AppConstants.SUCCESS)
				.message("Candidate data successfully deleted!").build();
		when(candidateService.deleteCandidateDetails(id)).thenReturn(response);

		mockMvc.perform(delete("/api/v1/candidates/delete/{id}", id)).andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value(AppConstants.SUCCESS))
				.andExpect(jsonPath("$.message").value("Candidate data successfully deleted!"));
	}

	@Test
	void deleteCandidate_notFound_returnsNotFound() throws Exception {
		String id = UUID.randomUUID().toString();
		when(candidateService.deleteCandidateDetails(id))
				.thenThrow(new CandidateNotFoundException("No candidate found to remove."));

		mockMvc.perform(delete("/api/v1/candidates/delete/{id}", id)).andExpect(status().isNotFound())
				.andExpect(jsonPath("$.statusCode").value(404));
	}

	@Test
	void filterCandidates_withParamsAndDefaults_returnsOk() throws Exception {
		CandidateResponse item = CandidateResponse.builder().id(UUID.randomUUID()).firstName("Alice").lastName("Smith")
				.email("alice@example.com").yearsOfExperience(4.5f).status(CandidateStatus.INTERVIEWING).build();
		PageResponse<CandidateResponse> pageData = new PageResponse<>(List.of(item), 0, 35, 1L, 1, false, false);
		Response response = Response.builder().status(AppConstants.SUCCESS)
				.message("Candidate details fetched successfully!").data(pageData).build();

		when(candidateService.filterCandidateDetails(eq("India"), eq("Bengaluru"), eq(2.0f), eq(8.0f),
				eq(List.of(CandidateStatus.INTERVIEWING)), eq(List.of("java")), eq(0), eq(35))).thenReturn(response);

		mockMvc.perform(get("/api/v1/candidates").param("country", "India").param("city", "Bengaluru")
				.param("minExp", "2.0").param("maxExp", "8.0").param("status", "INTERVIEWING").param("skills", "java"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.status").value(AppConstants.SUCCESS))
				.andExpect(jsonPath("$.data.totalElements").value(1))
				.andExpect(jsonPath("$.data.content[0].email").value("alice@example.com"));
	}

	@Test
	void filterCandidates_negativePage_returnsBadRequest() throws Exception {
		mockMvc.perform(get("/api/v1/candidates").param("page", "-1")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(AppConstants.FAILED))
				.andExpect(jsonPath("$.statusCode").value(400))
				.andExpect(jsonPath("$.message", containsString("Page number must be 0 or greater.")));

		verifyNoInteractions(candidateService);
	}

	@Test
	void filterCandidates_pageSizeZero_returnsBadRequest() throws Exception {
		mockMvc.perform(get("/api/v1/candidates").param("pageSize", "0")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(AppConstants.FAILED))
				.andExpect(jsonPath("$.statusCode").value(400))
				.andExpect(jsonPath("$.message", containsString("Page size must be at least 1.")));

		verifyNoInteractions(candidateService);
	}

	@Test
	void filterCandidates_pageSizeOverMax_returnsBadRequest() throws Exception {
		mockMvc.perform(get("/api/v1/candidates").param("pageSize", "101")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(AppConstants.FAILED))
				.andExpect(jsonPath("$.statusCode").value(400))
				.andExpect(jsonPath("$.message", containsString("Page size cannot exceed 100.")));

		verifyNoInteractions(candidateService);
	}

	@Test
	void filterCandidates_invalidExperienceRange_returnsBadRequest() throws Exception {
		when(candidateService.filterCandidateDetails(any(), any(), any(), any(), any(), any(), any(), any()))
				.thenThrow(new InvalidExperienceRangeException("Experience range must between >= 0 and <=100"));

		mockMvc.perform(get("/api/v1/candidates")
				.param("minExp", "10")
				.param("maxExp", "2"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.statusCode").value(400));
	}

	@Test
	void getCandidateByEmail_unexpectedException_returnsInternalServerError() throws Exception {
		when(candidateService.getCandidateDetails("alice@example.com"))
				.thenThrow(new RuntimeException("Database down"));

		mockMvc.perform(get("/api/v1/candidates/{email}", "alice@example.com"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.status").value(AppConstants.FAILED))
				.andExpect(jsonPath("$.statusCode").value(500))
				.andExpect(jsonPath("$.message").value("Something went wrong at server side. Please try again later."));
	}

	@Test
	void saveCandidate_wrongHttpMethod_returnsMethodNotAllowed() throws Exception {
		mockMvc.perform(put("/api/v1/candidates/save")).andExpect(status().isMethodNotAllowed())
				.andExpect(jsonPath("$.status").value(AppConstants.FAILED))
				.andExpect(jsonPath("$.statusCode").value(405));
	}

	@Test
	void saveCandidate_unsupportedMediaType_returnsUnsupportedMediaType() throws Exception {
		mockMvc.perform(post("/api/v1/candidates/save").contentType(MediaType.TEXT_PLAIN).content("plain text"))
				.andExpect(status().isUnsupportedMediaType()).andExpect(jsonPath("$.status").value(AppConstants.FAILED))
				.andExpect(jsonPath("$.statusCode").value(415));
	}
}
