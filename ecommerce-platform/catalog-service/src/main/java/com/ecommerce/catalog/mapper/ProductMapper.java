package com.ecommerce.catalog.mapper;

import com.ecommerce.catalog.domain.Product;
import com.ecommerce.catalog.dto.ProductDTO;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Product entity and DTO conversion.
 * 
 * Provides type-safe and efficient mapping between domain objects and DTOs.
 */
@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {CategoryMapper.class})
public interface ProductMapper {

    ProductDTO toDto(Product product);

    Product toEntity(ProductDTO dto);

    List<ProductDTO> toDtoList(List<Product> products);

    List<Product> toEntityList(List<ProductDTO> dtos);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    Product partialUpdate(Product existingProduct, @MappingTarget ProductDTO dto);
}
