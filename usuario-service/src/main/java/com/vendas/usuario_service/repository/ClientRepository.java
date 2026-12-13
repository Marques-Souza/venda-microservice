package com.vendas.usuario_service.repository;

import com.vendas.usuario_service.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID> {

    Optional<Client> findByUserId(UUID userId);

    boolean existsByCpf(String cpf);
}
