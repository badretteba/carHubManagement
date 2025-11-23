package com.renault.service;

import com.renault.domain.Garage;
import com.renault.repository.GarageRepository;
import com.renault.service.dto.GarageDTO;
import com.renault.service.dto.OpeningTimeDTO;
import com.renault.service.mapper.GarageMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class GarageServiceTest {

    @Mock
    private GarageRepository garageRepository;

    @Mock
    private GarageMapper garageMapper;

    @Mock
    private OpeningTimeService openingTimeService;

    @InjectMocks
    private GarageService garageService;

    private Garage garage;
    private GarageDTO garageDTO;
    private OpeningTimeDTO openingTimeDTO;

    @BeforeEach
    void setup() {
        garage = new Garage();
        garage.setId(1L);
        garage.setName("Renault Garage");

        openingTimeDTO = new OpeningTimeDTO();
        openingTimeDTO.setId(1L);
        openingTimeDTO.setGarageId(1L);

        garageDTO = new GarageDTO();
        garageDTO.setId(1L);
        garageDTO.setName("Renault Garage");
        garageDTO.setOpeningTimes(Set.of(openingTimeDTO));
    }

    @Test
    void save_shouldReturnSavedDTOAndSaveOpeningTimes() {
        when(garageMapper.toEntity(garageDTO)).thenReturn(garage);
        when(garageRepository.save(garage)).thenReturn(garage);
        when(garageMapper.toDto(garage)).thenReturn(garageDTO);

        GarageDTO result = garageService.save(garageDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(garageDTO.getId());
        verify(garageRepository, times(1)).save(garage);
        verify(openingTimeService, times(1)).save(openingTimeDTO);
    }

    @Test
    void update_shouldReturnUpdatedDTO() {
        when(garageMapper.toEntity(garageDTO)).thenReturn(garage);
        when(garageRepository.save(garage)).thenReturn(garage);
        when(garageMapper.toDto(garage)).thenReturn(garageDTO);

        GarageDTO result = garageService.update(garageDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(garageDTO.getId());
        verify(garageRepository, times(1)).save(garage);
    }

    @Test
    void partialUpdate_shouldReturnUpdatedDTO() {
        when(garageRepository.findById(garageDTO.getId())).thenReturn(Optional.of(garage));
        doNothing().when(garageMapper).partialUpdate(garage, garageDTO);
        when(garageRepository.save(garage)).thenReturn(garage);
        when(garageMapper.toDto(garage)).thenReturn(garageDTO);

        Optional<GarageDTO> result = garageService.partialUpdate(garageDTO);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(garageDTO.getId());
        verify(garageRepository, times(1)).findById(garageDTO.getId());
        verify(garageRepository, times(1)).save(garage);
        verify(garageMapper, times(1)).partialUpdate(garage, garageDTO);
    }

    @Test
    void findAll_shouldReturnPagedDTO() {
        Page<Garage> page = new PageImpl<>(List.of(garage));
        when(garageRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(garageMapper.toDto(garage)).thenReturn(garageDTO);

        Page<GarageDTO> result = garageService.findAll(Pageable.unpaged());

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(garageDTO.getId());
        verify(garageRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void findOne_shouldReturnDTO() {
        when(garageRepository.findById(1L)).thenReturn(Optional.of(garage));
        when(garageMapper.toDto(garage)).thenReturn(garageDTO);

        Optional<GarageDTO> result = garageService.findOne(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(garageDTO.getId());
        verify(garageRepository, times(1)).findById(1L);
    }

    @Test
    void delete_shouldCallRepository() {
        doNothing().when(garageRepository).deleteById(1L);

        garageService.delete(1L);

        verify(garageRepository, times(1)).deleteById(1L);
    }

    @Test
    void searchGarages_shouldReturnDTOList() {
        when(garageRepository.searchGarages("Renault", "GPS")).thenReturn(List.of(garage));
        when(garageMapper.toDto(garage)).thenReturn(garageDTO);

        List<GarageDTO> result = garageService.searchGarages("Renault", "GPS");

        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(garageDTO.getId());
        verify(garageRepository, times(1)).searchGarages("Renault", "GPS");
    }
}
