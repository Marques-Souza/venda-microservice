package com.vendas.usuario_service.service.client.service;

import com.vendas.usuario_service.dto.client.dto.ClientRequestDto;
import com.vendas.usuario_service.dto.client.dto.ClientRequestUpdateDto;
import com.vendas.usuario_service.dto.client.dto.ClientResponseDto;
import com.vendas.usuario_service.entity.Client;
import com.vendas.usuario_service.entity.User;
import com.vendas.usuario_service.exception.ClientAlreadyExistsException;
import com.vendas.usuario_service.exception.ClientNotFoundException;
import com.vendas.usuario_service.exception.UserNotFoundException;
import com.vendas.usuario_service.mapper.client.mapper.ClientMapper;
import com.vendas.usuario_service.repository.ClientRepository;
import com.vendas.usuario_service.repository.UserRepository;
import com.vendas.usuario_service.util.DatabaseConstraintUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final ClientMapper clientMapper;

    @Transactional
    public ClientResponseDto create(UUID userId, ClientRequestDto dto) {
        User user = findUser(userId);

        if (clientRepository.existsByCpf(dto.cpf()) || clientRepository.findByUserId(userId).isPresent()) {
            throw new ClientAlreadyExistsException("Client already exists.");
        }

        Client client = clientMapper.toEntity(dto);
        client.setUser(user);

        try {
            return clientMapper.toResponse(clientRepository.saveAndFlush(client));
        } catch (DataIntegrityViolationException ex) {
            if (DatabaseConstraintUtils.isUniqueViolation(ex)) {
                throw new ClientAlreadyExistsException("Client already exists.");
            }
            throw ex;
        }
    }

    @Transactional
    public ClientResponseDto update(UUID userId, ClientRequestUpdateDto dto) {
        Client client = clientRepository.findByUserId(userId)
                .orElseThrow(() -> new ClientNotFoundException("Client not found."));
        clientMapper.updateEntity(dto, client);
        return clientMapper.toResponse(clientRepository.save(client));
    }

    @Transactional(readOnly = true)
    public ClientResponseDto findByUserId(UUID userId) {
        Client client = clientRepository.findByUserId(userId)
                .orElseThrow(() -> new ClientNotFoundException("Client not found."));
        return clientMapper.toResponse(client);
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
