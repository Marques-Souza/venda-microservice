package com.vendas.usuario_service.repository;

import com.vendas.usuario_service.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AddressRepository extends JpaRepository<Address, UUID> {

    Optional<Address> findByUserId(UUID userId);
}
