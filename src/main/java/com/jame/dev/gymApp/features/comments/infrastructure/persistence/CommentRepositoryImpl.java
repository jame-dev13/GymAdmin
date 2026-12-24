package com.jame.dev.gymApp.features.comments.infrastructure.persistence;

import com.jame.dev.gymApp.domain.repository.CustomMongoSpecification;
import com.jame.dev.gymApp.features.comments.domain.model.CommentDocument;
import com.jame.dev.gymApp.features.comments.domain.model.CommentType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CommentRepositoryImpl implements
   CustomMongoSpecification<CommentDocument>,
   CommentAuthorSpecification,
   CommentPublicSpecification {
   private final MongoTemplate mt;

   @Override
   public Page<CommentDocument> search(Pageable pageable, String search) {
      final Query query = new Query();
      query.with(pageable);
      applySearchCriteria(query, search);

      return toPage(query, pageable);
   }

   @Override
   public Page<CommentDocument> searchByAuthor(UUID authorId, Pageable pageable, String search) {
      final Query query = new Query(Criteria.where("authorId").is(authorId));
      query.with(pageable);
      applySearchCriteria(query, search);

      return toPage(query, pageable);
   }

   @Override
   public Set<CommentDocument> findBestRatedLimited(int limit) {
      final Query qr = new Query(Criteria.where("commentType").is(CommentType.OPINION))
         .with(Sort.by(Sort.Order.desc("rate"), Sort.Order.desc("createdAt")))
         .limit(limit);
      return new HashSet<>(mt.find(qr, CommentDocument.class));
   }

   private void applySearchCriteria(final Query query, final String search) {
      if (search != null && !search.isBlank()) {
         query.addCriteria(
            new Criteria()
               .orOperator(
                  Criteria.where("from").regex(search, "i"),
                  Criteria.where("comment").regex(search, "i"),
                  Criteria.where("commentType").regex(search, "i")
               )
         );
      }
   }

   private Page<CommentDocument> toPage(final Query query, final Pageable pageable) {
      final List<CommentDocument> content = mt.find(query, CommentDocument.class);
      final long totalElements = mt.count(
         Query.of(query)
            .skip(-1)
            .limit(-1),
         CommentDocument.class
      );
      return new PageImpl<>(content, pageable, totalElements);
   }
}
