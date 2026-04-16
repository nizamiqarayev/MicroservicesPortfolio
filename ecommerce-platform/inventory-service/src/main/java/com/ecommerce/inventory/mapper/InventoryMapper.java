package com.ecommerce.inventory.mapper;

import com.ecommerce.inventory.domain.Inventory;
import com.ecommerce.inventory.domain.StockMovement;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.StockMovementDTO;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Inventory entity and DTO conversion.
 */
@Mapper(componentModel = "spring")
public interface InventoryMapper {

    InventoryResponse toResponse(Inventory inventory);

    List<InventoryResponse> toResponseList(List<Inventory> inventories);

    StockMovementDTO toMovementDTO(StockMovement movement);

    List<StockMovementDTO> toMovementDTOList(List<StockMovement> movements);
}
