package com.jame.dev.gymApp.application.support.mapper;

import com.jame.dev.gymApp.application.dto.PageDto;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;

@Mapper(componentModel = "spring")
public interface PageMapper {

   default <T> PageDto<T> toPageDto(Page<T> page) {
      return PageDto.<T>builder()
         .content(page.getContent())
         .page(page.getNumber())
         .size(page.getSize())
         .totalElements(page.getTotalElements())
         .sortProperty(mapSortProperty(page))
         .sortDirection(mapSortDirection(page))
         .build();
   }

   default <T> String mapSortProperty(Page<T> page) {
      return page.getSort()
         .stream()
         .findFirst()
         .map(Sort.Order::getProperty)
         .orElse("");
   }

   default <T> String mapSortDirection(Page<T> page) {
      return page.getSort()
         .stream()
         .findFirst()
         .map(order -> order.getDirection().name())
         .orElse(Sort.Direction.ASC.name());
   }
}