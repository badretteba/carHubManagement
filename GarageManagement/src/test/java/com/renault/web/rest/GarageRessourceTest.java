package com.renault.web.rest;

import com.renault.service.GarageService;
import com.renault.repository.GarageRepository;
import com.renault.service.dto.GarageDTO;
import com.renault.web.rest.errors.ExceptionTranslator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class GarageResourceTest {

    @InjectMocks
    private GarageResource garageResource;

    @Mock
    private GarageService garageService;

    @Mock
    private GarageRepository garageRepository;

    private MockMvc mockMvc;

    private GarageDTO garageDTO;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(garageResource)
            .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
            .build();

        garageDTO = new GarageDTO();
        garageDTO.setId(1L);
        garageDTO.setName("Renault Garage");
        garageDTO.setEmail("contact@renaultgarage.com");
        garageDTO.setTelephone("+33123456789");
        garageDTO.setAddress("123 Main Street");
    }


    // -------------------- CREATE --------------------
    @Test
    void createGarage_shouldReturn201() throws Exception {
        GarageDTO newGarage = new GarageDTO();
        newGarage.setName("New Garage");
        newGarage.setEmail("newgarage@example.com");
        newGarage.setTelephone("+33123456789");
        newGarage.setAddress("123 Main St, Paris");

        when(garageService.save(any(GarageDTO.class))).thenAnswer(invocation -> {
            GarageDTO dto = invocation.getArgument(0);
            dto.setId(2L);
            return dto;
        });

        mockMvc.perform(post("/api/garages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtil.convertObjectToJsonBytes(newGarage))) // or mapper.toJson(newGarage)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.name").value("New Garage"));

        verify(garageService, times(1)).save(any(GarageDTO.class));
    }


    @Test
    void createGarage_withId_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/garages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtil.convertObjectToJsonBytes(garageDTO)))
            .andExpect(status().isBadRequest());

        verify(garageService, never()).save(any(GarageDTO.class));
    }

    // -------------------- UPDATE --------------------
    @Test
    void updateGarage_shouldReturn200() throws Exception {
        when(garageRepository.existsById(garageDTO.getId())).thenReturn(true);
        when(garageService.update(any(GarageDTO.class))).thenReturn(garageDTO);

        mockMvc.perform(put("/api/garages/{id}", garageDTO.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtil.convertObjectToJsonBytes(garageDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(garageDTO.getId()));

        verify(garageService, times(1)).update(any(GarageDTO.class));
    }

    @Test
    void updateGarage_idMismatch_shouldReturn400() throws Exception {
        mockMvc.perform(put("/api/garages/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtil.convertObjectToJsonBytes(garageDTO)))
            .andExpect(status().isBadRequest());

        verify(garageService, never()).update(any(GarageDTO.class));
    }

    // -------------------- PARTIAL UPDATE --------------------
    @Test
    void partialUpdateGarage_shouldReturn200() throws Exception {
        garageDTO.setId(1L);
        garageDTO.setEmail("contact@renault.com");
        garageDTO.setTelephone("+33123456789");
        garageDTO.setAddress("123 Main Street");

        when(garageRepository.existsById(garageDTO.getId())).thenReturn(true);
        when(garageService.partialUpdate(any(GarageDTO.class))).thenAnswer(invocation -> {
            GarageDTO dto = invocation.getArgument(0);
            GarageDTO updated = new GarageDTO();
            updated.setId(dto.getId());
            updated.setName(dto.getName());
            updated.setEmail(garageDTO.getEmail());
            updated.setTelephone(garageDTO.getTelephone());
            updated.setAddress(garageDTO.getAddress());
            return Optional.of(updated);
        });

        String patchJson = """
    {
        "id": 1,
        "name": "Updated Name"
    }
    """;

        mockMvc.perform(patch("/api/garages/{id}", garageDTO.getId())
                .contentType("application/merge-patch+json")
                .content(patchJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(garageDTO.getId()))
            .andExpect(jsonPath("$.name").value("Updated Name"));

        verify(garageService, times(1)).partialUpdate(any(GarageDTO.class));
    }



    // -------------------- GET --------------------
    @Test
    void getAllGarages_shouldReturn200() throws Exception {
        when(garageService.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(garageDTO)));

        mockMvc.perform(get("/api/garages"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(garageDTO.getId()))
            .andExpect(jsonPath("$[0].name").value("Renault Garage"));
    }

    @Test
    void getGarage_shouldReturn200() throws Exception {
        when(garageService.findOne(garageDTO.getId())).thenReturn(Optional.of(garageDTO));

        mockMvc.perform(get("/api/garages/{id}", garageDTO.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(garageDTO.getId()));
    }

    @Test
    void getGarage_notFound_shouldReturn404() throws Exception {
        when(garageService.findOne(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/garages/{id}", 999L))
            .andExpect(status().isNotFound());
    }

    // -------------------- DELETE --------------------
    @Test
    void deleteGarage_shouldReturn204() throws Exception {
        doNothing().when(garageService).delete(garageDTO.getId());

        mockMvc.perform(delete("/api/garages/{id}", garageDTO.getId()))
            .andExpect(status().isNoContent());

        verify(garageService, times(1)).delete(garageDTO.getId());
    }

    // -------------------- SEARCH --------------------
    @Test
    void searchGarages_shouldReturn200() throws Exception {
        when(garageService.searchGarages("Renault", "GPS")).thenReturn(List.of(garageDTO));

        mockMvc.perform(get("/api/garages/search")
                .param("brand", "Renault")
                .param("accessoryName", "GPS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(garageDTO.getId()));
    }
}
