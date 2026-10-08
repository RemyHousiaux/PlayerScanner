package org.example.repository;

import org.example.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<Player,Long> {
}
