package com.jame.dev.gymApp.features.user.application.service.query;

import com.jame.dev.gymApp.application.dto.PageDto;
import com.jame.dev.gymApp.application.model.CacheValues;
import com.jame.dev.gymApp.application.support.mapper.PageMapper;
import com.jame.dev.gymApp.features.user.api.response.UserMinimalInfoResponse;
import com.jame.dev.gymApp.features.user.application.usecases.query.GetPageUserUC;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.domain.repository.UserQueryRepository;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import com.jame.dev.gymApp.features.user.infrastructure.specification.UserSpecifications;
import com.jame.dev.gymApp.infrastructure.security.lock.CheckLockProcess;
import com.jame.dev.gymApp.infrastructure.security.lock.LockKeys;
import com.jame.dev.gymApp.infrastructure.sort.SortPropertyResolver;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@CheckLockProcess(keys = {LockKeys.PG_RESTORE})
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class GetPageUserUCService implements GetPageUserUC {
   UserQueryRepository userQueryRepository;
   SortPropertyResolver userSortApplicationResolver;
   PageMapper pageMapper;

   @Override
   @Cacheable(
      value = CacheValues.USERS,
      keyGenerator = "pageKeyGenerator",
      unless = "#result == null || #result.content.isEmpty()"
   )
   public PageDto<User> getPage(Pageable pageable, String search) {
      final Pageable pageableWrapped = userSortApplicationResolver.resolve(pageable);
      final Specification<UserEntity> spec = UserSpecifications.hasSearchIn(search);
      final Page<User> page = userQueryRepository.findAll(pageableWrapped, spec);
      return pageMapper.toPageDto(page);
   }

   @Override
   @Cacheable(
      value = CacheValues.USERS_INACTIVE,
      keyGenerator = "pageKeyGenerator",
      unless = "#result == null || #result.content.isEmpty()"
   )
   public PageDto<UserMinimalInfoResponse> getInactivePage(Pageable pageable, String search) {
      final Pageable pageableWrapped = userSortApplicationResolver.resolve(pageable);
      final Page<UserMinimalInfoResponse> page = userQueryRepository.findAllDeactivated(pageableWrapped, search);
      return pageMapper.toPageDto(page);
   }
}
