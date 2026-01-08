package com.pm.analyticsservice.kafka;

import com.google.protobuf.InvalidProtocolBufferException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

@Service
public class KafkaServiceConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaServiceConsumer.class);

    @KafkaListener(topics = "patient", groupId = "analytics-group")
    public void consumeEvent(byte[] event) {
        try {
            PatientEvent patientEvent = PatientEvent.parseFrom(event);
            // -- Perform any business related to analytics here
            log.info("Received patient event: [PatientId: {}, Name: {}, Email: {}, Event Type: {}]",
                    patientEvent.getPatientId(), patientEvent.getName(), patientEvent.getEmail(), patientEvent.getEventType());
        } catch (InvalidProtocolBufferException e) {
            log.error("Error Deserializing Event {}", e.getMessage());
        }

    }
}
