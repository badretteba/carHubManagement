package com.renault.service.publisher;

import com.renault.service.dto.VehicleDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class VehicleEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(VehicleEventPublisher.class);
    private static final String TOPIC = "vehicle-topic";

    private final KafkaTemplate<String, VehicleDTO> kafkaTemplate;

    public VehicleEventPublisher(KafkaTemplate<String, VehicleDTO> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishVehicleCreatedEvent(VehicleDTO vehicleDTO) {
        log.info("Publishing Vehicle Created Event: {}", vehicleDTO);
        kafkaTemplate.send(TOPIC, vehicleDTO);
    }
}

