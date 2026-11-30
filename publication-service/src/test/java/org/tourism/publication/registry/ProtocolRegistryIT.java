package org.tourism.publication.registry;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.tourism.publication.registry.dto.AssignmentResponse;
import org.tourism.publication.registry.dto.ProtocolResponse;

@JdbcTest
@Sql("/test-data.sql")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ProtocolRegistry.class)
@Testcontainers
@TestPropertySource(
        properties = {
            "logging.level.org.springframework.jdbc.core.JdbcTemplate=DEBUG",
            "logging.level.org.springframework.jdbc.core.StatementCreatorUtils=TRACE"
        })
class ProtocolRegistryIT {

    @Container @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired ProtocolRegistry protocolRegistry;

    @Test
    void testGetProtocolByNumber_whenProtocolExists_thenResponseNotEmpty() {
        Optional<ProtocolResponse> responseOpt = protocolRegistry.findProtocolByNumber("15");
        assertTrue(responseOpt.isPresent());
        ProtocolResponse response = responseOpt.get();
        assertEquals("15", response.number());
        assertEquals(LocalDate.of(2026, 3, 14), response.date());
        assertEquals("7", response.orderNumber());
        assertEquals(3, response.assignments().size());
        assertEquals("Петрова", response.assignments().get(0).lastName());
        assertEquals("Иванов", response.assignments().get(1).lastName());
        assertEquals("Сидоров", response.assignments().get(2).lastName());
    }

    @Test
    void testFindProtocolsInPeriod_whenProtocolInsidePeriod_thenReturnsTwoProtocols() {
        List<ProtocolResponse> result =
                protocolRegistry.findProtocolsInPeriod(
                        LocalDate.parse("2026-04-01"), LocalDate.parse("2026-04-03"));
        assertEquals(2, result.size());
        validateProtocol102(result.get(0));
        validateProtocol103(result.get(1));
    }

    @Test
    void testFindProtocolsInPeriod_whenProtocolOnSinceDate_thenReturnsTwoProtocolsInPerios() {
        List<ProtocolResponse> result =
                protocolRegistry.findProtocolsInPeriod(
                        LocalDate.parse("2026-04-02"), LocalDate.parse("2026-04-03"));
        assertEquals(2, result.size());
        validateProtocol102(result.get(0));
        validateProtocol103(result.get(1));
    }

    @Test
    void testFindProtocolsInPeriod_whenProtocolOnTillDate_thenReturnsOneProtocolOnThisDate() {
        List<ProtocolResponse> result =
                protocolRegistry.findProtocolsInPeriod(
                        LocalDate.parse("2026-04-01"), LocalDate.parse("2026-04-02"));
        assertEquals(1, result.size());
        validateProtocol102(result.getFirst());
    }

    @Test
    void testFindProtocolsInPeriod_whenSinceEqualsTillDate_thenReturnsOneProtocolOfThisDate() {
        List<ProtocolResponse> result =
                protocolRegistry.findProtocolsInPeriod(
                        LocalDate.parse("2026-04-02"), LocalDate.parse("2026-04-02"));
        assertEquals(1, result.size());
        validateProtocol102(result.getFirst());
    }

    private void validateProtocol102(ProtocolResponse protocolResponse) {
        assertEquals("16", protocolResponse.number());
        assertEquals(LocalDate.parse("2026-04-02"), protocolResponse.date());
        assertEquals("9", protocolResponse.orderNumber());
        List<AssignmentResponse> assignments = protocolResponse.assignments();
        assertEquals(1, assignments.size());
        AssignmentResponse assignment = assignments.getFirst();
        assertEquals("Кузнецов", assignment.lastName());
        assertEquals("Алексей", assignment.firstName());
        assertEquals("Викторович", assignment.middleName());
    }

    private void validateProtocol103(ProtocolResponse protocolResponse) {
        assertEquals("17", protocolResponse.number());
        assertEquals(LocalDate.parse("2026-04-03"), protocolResponse.date());
        assertEquals("10", protocolResponse.orderNumber());
        List<AssignmentResponse> assignments = protocolResponse.assignments();
        assertEquals(1, assignments.size());
        AssignmentResponse assignment = assignments.getFirst();
        assertEquals("Ефремов", assignment.lastName());
        assertEquals("Сергей", assignment.firstName());
        assertNull(assignment.middleName());
    }
}
