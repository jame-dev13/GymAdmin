package com.jame.dev.gymApp.features.comments.application.support.mapper;

import com.jame.dev.gymApp.features.auth.domain.model.AuthPrincipal;
import com.jame.dev.gymApp.features.comments.application.model.CommentPublic;
import com.jame.dev.gymApp.features.comments.application.response.CommentReplyResponse;
import com.jame.dev.gymApp.features.comments.application.response.CommentResponse;
import com.jame.dev.gymApp.features.comments.application.response.CommunityCommentResponse;
import com.jame.dev.gymApp.features.comments.domain.model.CommentDocument;
import com.jame.dev.gymApp.features.comments.domain.model.CommentReply;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.Objects;

@Mapper(componentModel = "spring")
public interface CommentMapper {

   @Mapping(target = "commentId", source = "id")
   @Mapping(target = "editedAt", source = "updatedAt")
   @Mapping(target = "hasReplies", expression = "java(mapHasReplies(commentDocument))")
   CommentResponse toResponse(CommentDocument commentDocument);

   @Mapping(target = "commentId", source = "commentDocument.id")
   @Mapping(target = "editedAt", source = "commentDocument.updatedAt")
   @Mapping(target = "hasReplies", expression = "java(mapHasReplies(commentDocument))")
   @Mapping(target = "isOwner", expression = "java(mapIsOwner(commentDocument, principal))")
   CommentResponse toResponse(CommentDocument commentDocument, AuthPrincipal principal);

   @Mappings(value = {
      @Mapping(target = "replyId", source = "reply.replyId"),
      @Mapping(target = "editedAt", source = "reply.updatedAt"),
      @Mapping(target = "isOwner", expression = "java(mapIsReplyOwner(reply, principal))"),
   })
   CommentReplyResponse replyToResponse(CommentReply reply, AuthPrincipal principal);

   @Mapping(target = "editedAt", source = "updatedAt")
   CommentPublic toPublicResponse(CommentDocument commentDocument);

   @Deprecated
   @Mapping(target = "commentId", source = "commentDocument.id")
   @Mapping(target = "editedAt", source = "commentDocument.updatedAt")
   @Mapping(target = "hasReplies", expression = "java(mapHasReplies(commentDocument))")
   @Mapping(target = "isOwner", expression = "java(mapIsOwner(commentDocument, principal))")
   CommunityCommentResponse toCommunityCommentResponse(CommentDocument commentDocument, AuthPrincipal principal);

   default boolean mapHasReplies(CommentDocument commentDocument) {
      return !commentDocument.getReplies().isEmpty();
   }

   default boolean mapIsOwner(CommentDocument commentDocument, AuthPrincipal principal) {
      return Objects.equals(commentDocument.getAuthorId(), principal.id());
   }

   default boolean mapIsReplyOwner(CommentReply reply, AuthPrincipal principal) {
      return reply.from().equals(principal.username());
   }
}
