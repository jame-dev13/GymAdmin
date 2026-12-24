package com.jame.dev.gymApp.features.comments.infrastructure.persistence;

import com.jame.dev.gymApp.features.comments.domain.model.CommentDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CommentAuthorSpecification {
   Page<CommentDocument> searchByAuthor(final UUID authorId, final Pageable pageable, final String search);
}
