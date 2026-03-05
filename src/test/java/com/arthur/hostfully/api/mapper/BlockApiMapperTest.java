package com.arthur.hostfully.api.mapper;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.api.request.CreateBlockRequest;
import com.arthur.hostfully.api.request.UpdateBlockRequest;
import com.arthur.hostfully.application.dto.block.CreateBlockOutputDTO;
import com.arthur.hostfully.application.dto.block.DeleteBlockOutputDTO;
import com.arthur.hostfully.application.dto.block.UpdateBlockOutputDTO;

class BlockApiMapperTest {

  private BlockApiMapper mapper;

  @BeforeEach
  void setup() {
    mapper = new BlockApiMapper();
  }

  @Test
  void shouldMapCreateBlockInput() {

    CreateBlockRequest request = new CreateBlockRequest();
    request.setPropertyId(10L);
    request.setStartDate("2026-01-01");
    request.setEndDate("2026-01-05");
    request.setReason("Maintenance");

    var result = mapper.toInputDTO(request, 5L, "OWNER");

    assertEquals(10L, result.getPropertyId());
    assertEquals(5L, result.getOwnerId());
    assertEquals("OWNER", result.getUserType());
    assertEquals("2026-01-01", result.getStartDate());
    assertEquals("2026-01-05", result.getEndDate());
    assertEquals("Maintenance", result.getReason());
  }

  @Test
  void shouldMapCreateBlockResponse() {

    var output = CreateBlockOutputDTO.builder().blockId(1L).propertyId(2L).startDate("2026-01-01")
        .endDate("2026-01-05").status("ACTIVE").build();

    var response = mapper.toResponse(output);

    assertEquals(1L, response.getBlockId());
    assertEquals(2L, response.getPropertyId());
    assertEquals("2026-01-01", response.getStartDate());
    assertEquals("ACTIVE", response.getStatus());
  }

  @Test
  void shouldMapUpdateBlockInput() {

    UpdateBlockRequest request = new UpdateBlockRequest();
    request.setStartDate("2026-02-01");
    request.setEndDate("2026-02-10");
    request.setReason("Vacation");
    request.setStatus("ACTIVE");

    var result = mapper.toUpdateInputDTO(1L, 2L, "OWNER", request);

    assertEquals(1L, result.getBlockId());
    assertEquals(2L, result.getUserId());
    assertEquals("OWNER", result.getUserType());
    assertEquals("2026-02-01", result.getStartDate());
    assertEquals("2026-02-10", result.getEndDate());
    assertEquals("Vacation", result.getReason());
    assertEquals("ACTIVE", result.getStatus());
  }

  @Test
  void shouldMapUpdateBlockResponse() {

    var output = UpdateBlockOutputDTO.builder().blockId(1L).propertyId(2L).startDate("2026-01-01")
        .endDate("2026-01-05").reason("Maintenance").status("ACTIVE").build();

    var response = mapper.toUpdateResponse(output);

    assertEquals(1L, response.getBlockId());
    assertEquals(2L, response.getPropertyId());
    assertEquals("Maintenance", response.getReason());
    assertEquals("ACTIVE", response.getStatus());
  }

  @Test
  void shouldMapDeleteBlockInput() {

    var result = mapper.toDeleteInputDTO(1L, 2L, "OWNER");

    assertEquals(1L, result.getBlockId());
    assertEquals(2L, result.getUserId());
    assertEquals("OWNER", result.getUserType());
  }

  @Test
  void shouldMapDeleteBlockResponse() {

    var output = DeleteBlockOutputDTO.builder().blockId(1L).build();

    var response = mapper.toDeleteResponse(output);

    assertEquals(1L, response.getBlockId());
    assertEquals("Block deleted successfully", response.getMessage());
  }
}
