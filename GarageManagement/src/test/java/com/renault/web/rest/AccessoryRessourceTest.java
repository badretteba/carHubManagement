package com.renault.web.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.renault.domain.enumeration.AccessoryType;
import com.renault.repository.AccessoryRepository;
import com.renault.service.AccessoryService;
import com.renault.service.dto.AccessoryDTO;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.data.domain.PageImpl;

@WebMvcTest(AccessoryResource.class)
@Import(AccessoryResourceTest.MockConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class AccessoryResourceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    AccessoryService accessoryService; // mocked from config

    @Autowired
    AccessoryRepository accessoryRepository; // mocked from config

    @TestConfiguration
    static class MockConfig {

        @Bean
        public AccessoryService accessoryService() {
            return mock(AccessoryService.class);
        }

        @Bean
        public AccessoryRepository accessoryRepository() {
            return mock(AccessoryRepository.class);
        }
    }

    // -------------------------------------------------------------------------
    // POST: relevant tests
    // -------------------------------------------------------------------------
    @Test
    void createAccessory_shouldRejectIfIdExists() throws Exception {
        AccessoryDTO dto = new AccessoryDTO();
        dto.setId(1L);

        mockMvc.perform(post("/api/accessories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void createAccessory_shouldCreateSuccessfully() throws Exception {
        AccessoryDTO dto = new AccessoryDTO();
        dto.setName("GPS");
        dto.setDescription("Updated");
        dto.setPrice(BigDecimal.valueOf(10));
        dto.setType(AccessoryType.EXTERIOR);

        AccessoryDTO saved = new AccessoryDTO();
        saved.setId(1L);
        saved.setName("GPS");

        when(accessoryService.save(any())).thenReturn(saved);

        mockMvc.perform(post("/api/accessories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1L));
    }

    // -------------------------------------------------------------------------
    // PUT: relevant tests
    // -------------------------------------------------------------------------
    @Test
    void updateAccessory_shouldRejectIfBodyIdNull() throws Exception {
        AccessoryDTO dto = new AccessoryDTO(); // id null

        mockMvc.perform(put("/api/accessories/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void updateAccessory_shouldRejectIfIdMismatch() throws Exception {
        AccessoryDTO dto = new AccessoryDTO();
        dto.setId(2L);

        mockMvc.perform(put("/api/accessories/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void updateAccessory_shouldRejectIfNotFound() throws Exception {
        AccessoryDTO dto = new AccessoryDTO();
        dto.setId(1L);

        when(accessoryRepository.existsById(1L)).thenReturn(false);

        mockMvc.perform(put("/api/accessories/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void updateAccessory_shouldUpdateSuccessfully() throws Exception {
        AccessoryDTO dto = new AccessoryDTO();
        dto.setId(1L);
        dto.setName("Updated");
        dto.setDescription("Updated");
        dto.setPrice(BigDecimal.valueOf(10));
        dto.setType(AccessoryType.EXTERIOR);

        when(accessoryRepository.existsById(1L)).thenReturn(true);
        when(accessoryService.update(any())).thenReturn(dto);

        mockMvc.perform(put("/api/accessories/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Updated"));
    }

    // -------------------------------------------------------------------------
    // PATCH
    // -------------------------------------------------------------------------
    @Test
    void partialUpdateAccessory_shouldRejectIfIdNull() throws Exception {
        AccessoryDTO dto = new AccessoryDTO(); // no id

        mockMvc.perform(patch("/api/accessories/1")
                .contentType("application/merge-patch+json")
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void partialUpdateAccessory_shouldRejectIfNotFound() throws Exception {
        AccessoryDTO dto = new AccessoryDTO();
        dto.setId(1L);

        when(accessoryRepository.existsById(1L)).thenReturn(false);

        mockMvc.perform(patch("/api/accessories/1")
                .contentType("application/merge-patch+json")
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void partialUpdateAccessory_shouldReturnUpdatedValue() throws Exception {
        AccessoryDTO dto = new AccessoryDTO();
        dto.setId(1L);
        dto.setName("Patched");

        when(accessoryRepository.existsById(1L)).thenReturn(true);
        when(accessoryService.partialUpdate(any())).thenReturn(Optional.of(dto));

        mockMvc.perform(patch("/api/accessories/1")
                .contentType("application/merge-patch+json")
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Patched"));
    }

    // -------------------------------------------------------------------------
    // GET
    // -------------------------------------------------------------------------
    @Test
    void getAllAccessories_shouldCallFindByVehicleIdWhenVehicleIdProvided() throws Exception {
        when(accessoryService.findByVehicleId(eq(10L), any()))
            .thenReturn(new PageImpl<>(List.of(new AccessoryDTO())));

        mockMvc.perform(get("/api/accessories?vehicleId=10"))
            .andExpect(status().isOk());
    }

    @Test
    void getAccessory_shouldReturn404WhenNotFound() throws Exception {
        when(accessoryService.findOne(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/accessories/1"))
            .andExpect(status().isNotFound());
    }

    @Test
    void getAccessory_shouldReturn200() throws Exception {
        AccessoryDTO dto = new AccessoryDTO();
        dto.setId(1L);

        when(accessoryService.findOne(1L)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/accessories/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L));
    }

    // -------------------------------------------------------------------------
    // DELETE
    // -------------------------------------------------------------------------
    @Test
    void deleteAccessory_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/accessories/1"))
            .andExpect(status().isNoContent());

        verify(accessoryService).delete(1L);
    }
}
