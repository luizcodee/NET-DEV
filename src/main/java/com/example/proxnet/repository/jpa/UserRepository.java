package com.example.proxnet.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import com.example.proxnet.domain.user.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
	// Busca usuário pelo UID do Firebase (único no banco).
	Optional<User> findByFirebaseUid(String firebaseUid);
}
