package com.renault.service;

import com.renault.service.dto.VehicleDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class VehicleEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(VehicleEventConsumer.class);

    @KafkaListener(topics = "vehicle-topic", groupId = "garage-consumer-group")
    public void consumeVehicleEvent(VehicleDTO vehicleDTO) {
        log.info("Received Vehicle Event: {}", vehicleDTO);
    }
}
