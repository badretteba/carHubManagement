package com.renault.web.rest;

import com.renault.service.VehicleService;
import com.renault.repository.VehicleRepository;
import com.renault.service.dto.VehicleDTO;
import com.renault.domain.enumeration.FuelType;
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

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class VehicleResourceTest {

    @InjectMocks
    private VehicleResource vehicleResource;

    @Mock
    private VehicleService vehicleService;

    @Mock
    private VehicleRepository vehicleRepository;

    private MockMvc mockMvc;

    private VehicleDTO vehicleDTO;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(vehicleResource)
            .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
            .build();

        vehicleDTO = new VehicleDTO();
        vehicleDTO.setId(1L);
        vehicleDTO.setBrand("Renault");
        vehicleDTO.setModel("Clio");
        vehicleDTO.setManufactureYear(2020);
        vehicleDTO.setFuelType(FuelType.DIESEL);
        vehicleDTO.setGarageId(1L);
    }

    // -------------------- CREATE --------------------
    @Test
    void createVehicle_shouldReturn201() throws Exception {
        VehicleDTO newVehicle = new VehicleDTO();
        newVehicle.setBrand("Peugeot");
        newVehicle.setModel("208");
        newVehicle.setManufactureYear(2022);
        newVehicle.setFuelType(FuelType.DIESEL);
        newVehicle.setGarageId(2L);

        when(vehicleService.save(any(VehicleDTO.class))).thenAnswer(invocation -> {
            VehicleDTO dto = invocation.getArgument(0);
            dto.setId(2L);
            return dto;
        });

        mockMvc.perform(post("/api/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtil.convertObjectToJsonBytes(newVehicle))) // implement convertObjectToJsonBytes in TestUtil or use your mapper
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.brand").value("Peugeot"));

        verify(vehicleService, times(1)).save(any(VehicleDTO.class));
    }

    @Test
    void createVehicle_withId_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtil.convertObjectToJsonBytes(vehicleDTO)))
            .andExpect(status().isBadRequest());

        verify(vehicleService, never()).save(any(VehicleDTO.class));
    }

    // -------------------- UPDATE --------------------
    @Test
    void updateVehicle_shouldReturn200() throws Exception {
        when(vehicleRepository.existsById(vehicleDTO.getId())).thenReturn(true);
        when(vehicleService.update(any(VehicleDTO.class))).thenReturn(vehicleDTO);

        mockMvc.perform(put("/api/vehicles/{id}", vehicleDTO.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtil.convertObjectToJsonBytes(vehicleDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(vehicleDTO.getId()));

        verify(vehicleService, times(1)).update(any(VehicleDTO.class));
    }

    @Test
    void updateVehicle_idMismatch_shouldReturn400() throws Exception {
        mockMvc.perform(put("/api/vehicles/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestUtil.convertObjectToJsonBytes(vehicleDTO)))
            .andExpect(status().isBadRequest());

        verify(vehicleService, never()).update(any(VehicleDTO.class));
    }

    // -------------------- PARTIAL UPDATE --------------------
    @Test
    void partialUpdateVehicle_shouldReturn200() throws Exception {
        // Make sure the DTO has an id
        VehicleDTO partialUpdate = new VehicleDTO();
        partialUpdate.setId(vehicleDTO.getId());
        partialUpdate.setBrand("Updated Brand");

        when(vehicleRepository.existsById(vehicleDTO.getId())).thenReturn(true);
        when(vehicleService.partialUpdate(any(VehicleDTO.class))).thenReturn(Optional.of(vehicleDTO));

        mockMvc.perform(patch("/api/vehicles/{id}", vehicleDTO.getId())
                .contentType("application/merge-patch+json")
                .content(TestUtil.convertObjectToJsonBytes(partialUpdate)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(vehicleDTO.getId()));

        verify(vehicleService, times(1)).partialUpdate(any(VehicleDTO.class));
    }

    // -------------------- GET --------------------
    @Test
    void getAllVehicles_shouldReturn200() throws Exception {
        when(vehicleService.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(vehicleDTO)));

        mockMvc.perform(get("/api/vehicles"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(vehicleDTO.getId()))
            .andExpect(jsonPath("$[0].brand").value(vehicleDTO.getBrand()));
    }

    @Test
    void getVehicle_shouldReturn200() throws Exception {
        when(vehicleService.findOne(vehicleDTO.getId())).thenReturn(Optional.of(vehicleDTO));

        mockMvc.perform(get("/api/vehicles/{id}", vehicleDTO.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(vehicleDTO.getId()));
    }

    @Test
    void getVehicle_notFound_shouldReturn404() throws Exception {
        when(vehicleService.findOne(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/vehicles/{id}", 999L))
            .andExpect(status().isNotFound());
    }

    // -------------------- DELETE --------------------
    @Test
    void deleteVehicle_shouldReturn204() throws Exception {
        doNothing().when(vehicleService).delete(vehicleDTO.getId());

        mockMvc.perform(delete("/api/vehicles/{id}", vehicleDTO.getId()))
            .andExpect(status().isNoContent());

        verify(vehicleService, times(1)).delete(vehicleDTO.getId());
    }
}
