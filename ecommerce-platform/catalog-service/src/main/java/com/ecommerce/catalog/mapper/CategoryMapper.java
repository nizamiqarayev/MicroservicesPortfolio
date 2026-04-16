package com.ecommerce.catalog.mapper;

import com.ecommerce.catalog.domain.Category;
import com.ecommerce.catalog.dto.CategoryDTO;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Category entity and DTO conversion.
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CategoryMapper {

    CategoryDTO toDto(Category category);

    Category toEntity(CategoryDTO dto);

    List<CategoryDTO> toDtoList(List<Category> categories);

    List<Category> toEntityList(List<CategoryDTO> dtos);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parentCategory", ignore = true)
    @Mapping(target = "subCategories", ignore = true)
    @Mapping(target = "products", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    Category partialUpdate(Category existingCategory, @MappingTarget CategoryDTO dto);
}
