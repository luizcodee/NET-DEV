package com.example.proxnet.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.proxnet.domain.post.Post;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
	// Repositório JPA para entidade `Post`.
	java.util.List<Post> findByUserId(Long userId);
	void deleteByUserId(Long userId);
}
