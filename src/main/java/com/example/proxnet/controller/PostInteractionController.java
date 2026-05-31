package com.example.proxnet.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.example.proxnet.domain.post.PostComment;
import com.example.proxnet.domain.post.PostLike;
import com.example.proxnet.dto.PostActionResponse;
import com.example.proxnet.repository.jpa.PostCommentRepository;
import com.example.proxnet.repository.jpa.PostLikeRepository;

@RestController
@RequestMapping("/api/posts")
public class PostInteractionController {

    private final PostLikeRepository postLikeRepository;
    private final PostCommentRepository postCommentRepository;

    public PostInteractionController(
            PostLikeRepository postLikeRepository,
            PostCommentRepository postCommentRepository) {
        this.postLikeRepository = postLikeRepository;
        this.postCommentRepository = postCommentRepository;
    }

    @Transactional
    @PostMapping("/{postId}/like")
    public ResponseEntity<PostActionResponse> likePost(
            @PathVariable Long postId,
            @RequestParam Long userId) {
        var existing = postLikeRepository.findByPostIdAndUserId(postId, userId);
        boolean liked;
        if (existing.isPresent()) {
            postLikeRepository.delete(existing.get());
            liked = false;
        } else {
            postLikeRepository.save(new PostLike(postId, userId, Instant.now()));
            liked = true;
        }
        long count = postLikeRepository.countByPostId(postId);
        return ResponseEntity.ok(new PostActionResponse(count, liked));
    }

    @GetMapping("/{postId}/likes/count")
    public ResponseEntity<Long> countLikes(@PathVariable Long postId) {
        long count = postLikeRepository.countByPostId(postId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/{postId}/likes/check")
    public ResponseEntity<Boolean> checkLike(
            @PathVariable Long postId,
            @RequestParam Long userId) {
        boolean liked = postLikeRepository.findByPostIdAndUserId(postId, userId).isPresent();
        return ResponseEntity.ok(liked);
    }

    @GetMapping("/{postId}/comments")
    public ResponseEntity<List<PostComment>> getComments(@PathVariable Long postId) {
        return ResponseEntity.ok(postCommentRepository.findByPostId(postId));
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<PostComment> addComment(
            @PathVariable Long postId,
            @RequestParam Long userId,
            @RequestParam String text) {
        PostComment comment = new PostComment(postId, userId, text, Instant.now());
        return ResponseEntity.ok(postCommentRepository.save(comment));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long commentId) {
        postCommentRepository.deleteById(commentId);
        return ResponseEntity.noContent().build();
    }
}
