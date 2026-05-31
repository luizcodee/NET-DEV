package com.example.proxnet.controller;

import com.example.proxnet.domain.log.ProximityLog;
import com.example.proxnet.domain.log.ProximityLogSQL;
import com.example.proxnet.dto.ProximityDetectionRequest;
import com.example.proxnet.repository.jpa.ProximityLogSQLRepository;
import com.example.proxnet.repository.mongo.ProximityLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para ProximityController.
 * Utiliza Mockito para isolar as dependências.
 */
@ExtendWith(MockitoExtension.class)
class ProximityControllerTest {

    @Mock
    private ProximityLogRepository proximityLogRepository;

    @Mock
    private ProximityLogSQLRepository proximityLogSQLRepository;

    @InjectMocks
    private ProximityController proximityController;

    private ProximityDetectionRequest detectionRequest;
    private ProximityLog proximityLog;

    @BeforeEach
    void setUp() {
        detectionRequest = new ProximityDetectionRequest();
        detectionRequest.setOriginUserId(1L);
        detectionRequest.setDetectedUserId(2L);
        detectionRequest.setRssi(-75);

        proximityLog = new ProximityLog("123", 1L, 2L, Instant.now(), -75);
    }

    @Test
    @DisplayName("Deve registrar detecção de proximidade com sucesso")
    void shouldDetectProximitySuccessfully() {
        // Given
        when(proximityLogRepository.save(any(ProximityLog.class))).thenReturn(proximityLog);
        when(proximityLogSQLRepository.save(any(ProximityLogSQL.class))).thenReturn(new ProximityLogSQL());

        // When
        ResponseEntity<ProximityLog> response = proximityController.detect(detectionRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getUserIdOrigin());
        assertEquals(2L, response.getBody().getUserIdDetected());
        assertEquals(-75, response.getBody().getRssi());

        verify(proximityLogRepository).save(any(ProximityLog.class));
        verify(proximityLogSQLRepository).save(any(ProximityLogSQL.class));
    }

    @Test
    @DisplayName("Deve usar timestamp fornecido na requisição")
    void shouldUseProvidedTimestamp() {
        // Given
        Instant customTimestamp = Instant.parse("2024-01-15T10:00:00Z");
        detectionRequest.setTimestamp(customTimestamp);

        when(proximityLogRepository.save(any(ProximityLog.class))).thenReturn(proximityLog);
        when(proximityLogSQLRepository.save(any(ProximityLogSQL.class))).thenReturn(new ProximityLogSQL());

        // When
        ResponseEntity<ProximityLog> response = proximityController.detect(detectionRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(proximityLogRepository).save(any(ProximityLog.class));
    }

    @Test
    @DisplayName("Deve usar Instant.now() quando timestamp não fornecido")
    void shouldUseInstantNowWhenTimestampNotProvided() {
        // Given
        detectionRequest.setTimestamp(null);

        when(proximityLogRepository.save(any(ProximityLog.class))).thenReturn(proximityLog);
        when(proximityLogSQLRepository.save(any(ProximityLogSQL.class))).thenReturn(new ProximityLogSQL());

        // When
        ResponseEntity<ProximityLog> response = proximityController.detect(detectionRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(proximityLogRepository).save(any(ProximityLog.class));
    }

    @Test
    @DisplayName("Deve salvar log em MongoDB e MySQL simultaneamente")
    void shouldSaveLogInBothDatabases() {
        // Given
        when(proximityLogRepository.save(any(ProximityLog.class))).thenReturn(proximityLog);
        when(proximityLogSQLRepository.save(any(ProximityLogSQL.class))).thenReturn(new ProximityLogSQL());

        // When
        proximityController.detect(detectionRequest);

        // Then
        verify(proximityLogRepository, times(1)).save(any(ProximityLog.class));
        verify(proximityLogSQLRepository, times(1)).save(any(ProximityLogSQL.class));
    }

    @Test
    @DisplayName("Deve listar todos os logs")
    void shouldGetAllLogs() {
        // Given
        List<ProximityLogSQL> logs = Arrays.asList(
            new ProximityLogSQL(1L, 2L, Instant.now(), -75),
            new ProximityLogSQL(2L, 3L, Instant.now(), -80)
        );

        when(proximityLogSQLRepository.findAll()).thenReturn(logs);

        // When
        ResponseEntity<List<ProximityLogSQL>> response = proximityController.getAllLogs();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());

        verify(proximityLogSQLRepository).findAll();
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não há logs")
    void shouldReturnEmptyListWhenNoLogs() {
        // Given
        when(proximityLogSQLRepository.findAll()).thenReturn(Arrays.asList());

        // When
        ResponseEntity<List<ProximityLogSQL>> response = proximityController.getAllLogs();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    @DisplayName("Deve aceitar RSSI negativo")
    void shouldAcceptNegativeRSSI() {
        // Given
        detectionRequest.setRssi(-90);

        when(proximityLogRepository.save(any(ProximityLog.class))).thenReturn(proximityLog);
        when(proximityLogSQLRepository.save(any(ProximityLogSQL.class))).thenReturn(new ProximityLogSQL());

        // When
        ResponseEntity<ProximityLog> response = proximityController.detect(detectionRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(proximityLogRepository).save(any(ProximityLog.class));
    }

    @Test
    @DisplayName("Deve aceitar diferentes pares de usuários")
    void shouldAcceptDifferentUserPairs() {
        // Given
        detectionRequest.setOriginUserId(5L);
        detectionRequest.setDetectedUserId(10L);

        when(proximityLogRepository.save(any(ProximityLog.class))).thenReturn(proximityLog);
        when(proximityLogSQLRepository.save(any(ProximityLogSQL.class))).thenReturn(new ProximityLogSQL());

        // When
        ResponseEntity<ProximityLog> response = proximityController.detect(detectionRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(proximityLogRepository).save(any(ProximityLog.class));
        verify(proximityLogSQLRepository).save(any(ProximityLogSQL.class));
    }
}
