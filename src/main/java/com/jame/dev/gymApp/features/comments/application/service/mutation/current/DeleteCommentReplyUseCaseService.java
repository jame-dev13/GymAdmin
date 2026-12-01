package com.jame.dev.gymApp.features.comments.application.service.mutation.current;

import com.jame.dev.gymApp.domain.exception.NotFoundException;
import com.jame.dev.gymApp.domain.exception.UnrelatedDataAccessException;
import com.jame.dev.gymApp.features.auth.domain.model.AuthPrincipal;
import com.jame.dev.gymApp.features.comments.application.usecase.mutation.current.DeleteCommentReplyUseCase;
import com.jame.dev.gymApp.features.comments.domain.model.CommentReply;
import com.jame.dev.gymApp.features.comments.domain.repository.CommentMutationRepository;
import com.jame.dev.gymApp.features.comments.domain.repository.CommentQueryRepository;
import com.jame.dev.gymApp.features.comments.infrastructure.cache.EvictReplies;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
public class DeleteCommentReplyUseCaseService implements DeleteCommentReplyUseCase {
   private final CommentQueryRepository queryRepository;
   private final CommentMutationRepository mutationRepository;

   @Override
   @EvictReplies
   public void deleteCommentReply(UUID commentId, String replyId, AuthPrincipal principal) {
      final var comment = queryRepository.findById(commentId)
         .orElseThrow(() -> new NotFoundException("Comment not found."));

      final Predicate<CommentReply> matchingOwnerPredicate =
         r -> r.replyId().equals(replyId) && principal.username().equals(r.from());

      final var isOwnerTryingToEdit = comment.getReplies()
         .stream()
         .anyMatch(matchingOwnerPredicate);

      if(!isOwnerTryingToEdit) {
         throw new UnrelatedDataAccessException("Cannot edit replies from other users.");
      }

      final boolean removed = comment.removeReply(replyId);

      if (!removed) {
         throw new UnsupportedOperationException("Could not remove reply.");
      }

      mutationRepository.save(comment);
   }
}
