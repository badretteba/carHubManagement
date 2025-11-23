package com.renault.service;

import com.renault.domain.Accessory;
import com.renault.repository.AccessoryRepository;
import com.renault.service.dto.AccessoryDTO;
import com.renault.service.mapper.AccessoryMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class AccessoryServiceTest {

    @Mock
    private AccessoryRepository accessoryRepository;

    @Mock
    private AccessoryMapper accessoryMapper;

    @InjectMocks
    private AccessoryService accessoryService;

    private Accessory accessory;
    private AccessoryDTO accessoryDTO;

    @BeforeEach
    void setup() {
        accessory = new Accessory();
        accessory.setId(1L);
        accessory.setName("GPS");

        accessoryDTO = new AccessoryDTO();
        accessoryDTO.setId(1L);
        accessoryDTO.setName("GPS");
    }

    @Test
    void save_shouldReturnSavedDTO() {
        when(accessoryMapper.toEntity(accessoryDTO)).thenReturn(accessory);
        when(accessoryRepository.save(accessory)).thenReturn(accessory);
        when(accessoryMapper.toDto(accessory)).thenReturn(accessoryDTO);

        AccessoryDTO result = accessoryService.save(accessoryDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(accessoryDTO.getId());
        verify(accessoryRepository, times(1)).save(accessory);
    }

    @Test
    void update_shouldReturnUpdatedDTO() {
        when(accessoryMapper.toEntity(accessoryDTO)).thenReturn(accessory);
        when(accessoryRepository.save(accessory)).thenReturn(accessory);
        when(accessoryMapper.toDto(accessory)).thenReturn(accessoryDTO);

        AccessoryDTO result = accessoryService.update(accessoryDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(accessoryDTO.getId());
        verify(accessoryRepository, times(1)).save(accessory);
    }

    @Test
    void partialUpdate_shouldReturnUpdatedDTO() {
        when(accessoryRepository.findById(accessoryDTO.getId())).thenReturn(Optional.of(accessory));
        doNothing().when(accessoryMapper).partialUpdate(accessory, accessoryDTO);
        when(accessoryRepository.save(accessory)).thenReturn(accessory);
        when(accessoryMapper.toDto(accessory)).thenReturn(accessoryDTO);

        Optional<AccessoryDTO> result = accessoryService.partialUpdate(accessoryDTO);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(accessoryDTO.getId());
        verify(accessoryRepository, times(1)).findById(accessoryDTO.getId());
        verify(accessoryRepository, times(1)).save(accessory);
        verify(accessoryMapper, times(1)).partialUpdate(accessory, accessoryDTO);
    }

    @Test
    void findAll_shouldReturnPagedDTO() {
        Page<Accessory> page = new PageImpl<>(List.of(accessory));
        when(accessoryRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(accessoryMapper.toDto(accessory)).thenReturn(accessoryDTO);

        Page<AccessoryDTO> result = accessoryService.findAll(Pageable.unpaged());

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(accessoryDTO.getId());
        verify(accessoryRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void findOne_shouldReturnDTO() {
        when(accessoryRepository.findById(1L)).thenReturn(Optional.of(accessory));
        when(accessoryMapper.toDto(accessory)).thenReturn(accessoryDTO);

        Optional<AccessoryDTO> result = accessoryService.findOne(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(accessoryDTO.getId());
        verify(accessoryRepository, times(1)).findById(1L);
    }

    @Test
    void delete_shouldCallRepository() {
        doNothing().when(accessoryRepository).deleteById(1L);

        accessoryService.delete(1L);

        verify(accessoryRepository, times(1)).deleteById(1L);
    }

    @Test
    void findByVehicleId_shouldReturnPagedDTO() {
        Page<Accessory> page = new PageImpl<>(List.of(accessory));
        when(accessoryRepository.findByVehicleId(eq(1L), any(Pageable.class))).thenReturn(page);
        when(accessoryMapper.toDto(accessory)).thenReturn(accessoryDTO);

        Page<AccessoryDTO> result = accessoryService.findByVehicleId(1L, Pageable.unpaged());

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(accessoryDTO.getId());
        verify(accessoryRepository, times(1)).findByVehicleId(eq(1L), any(Pageable.class));
    }
}
