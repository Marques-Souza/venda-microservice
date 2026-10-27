package com.vendas.cadastro_service.service;

import com.vendas.cadastro_service.dto.ClientRequestDto;
import com.vendas.cadastro_service.dto.ClientRequestUpdateDto;
import com.vendas.cadastro_service.dto.ClientResponseDto;
import com.vendas.cadastro_service.exception.ClientAlreadyExistsException;
import com.vendas.cadastro_service.exception.ClientNotFoundException;
import com.vendas.cadastro_service.mapper.ClientMapper;
import com.vendas.cadastro_service.model.Client;
import com.vendas.cadastro_service.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ClientMapper clientMapper;

    @InjectMocks
    private ClientService clientService;

    private UUID id;
    private UUID userId;
    private ClientRequestDto requestDto;
    private ClientRequestUpdateDto updateDto;
    private Client client;
    private ClientResponseDto responseDto;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        userId = UUID.randomUUID();
        requestDto = new ClientRequestDto("Carlos Santos", "52998224725", "619999999");
        updateDto = new ClientRequestUpdateDto("Carlos Sampaio", null);

        client = new Client();
        client.setId(id);
        client.setName("Carlos Santos");
        client.setCpf("52998224725");
        client.setPhone("619999999");
        client.setUserId(userId);

        responseDto = new ClientResponseDto(id, "Carlos Santos", "52998224725", "619999999", userId);
    }

    @Test
    void shouldThrowWhenCpfAlreadyExists() {
        when(clientRepository.existsByCpf(requestDto.cpf())).thenReturn(true);

        assertThrows(ClientAlreadyExistsException.class, () -> clientService.create(requestDto, userId));

        verify(clientRepository, never()).save(any());
        verify(clientMapper, never()).toEntity(any());
    }

    @Test
    void shouldThrowWhenUserAlreadyHasClient() {
        when(clientRepository.existsByCpf(requestDto.cpf())).thenReturn(false);
        when(clientRepository.existsByUserId(userId)).thenReturn(true);

        assertThrows(ClientAlreadyExistsException.class, () -> clientService.create(requestDto, userId));

        verify(clientRepository, never()).save(any());
        verify(clientMapper, never()).toEntity(any());
    }

    @Test
    void shouldCreateClientWhenDataIsValid() {
        when(clientRepository.existsByCpf(requestDto.cpf())).thenReturn(false);
        when(clientRepository.existsByUserId(userId)).thenReturn(false);
        when(clientMapper.toEntity(requestDto)).thenReturn(client);
        when(clientRepository.save(client)).thenReturn(client);
        when(clientMapper.toResponse(client)).thenReturn(responseDto);

        ClientResponseDto result = clientService.create(requestDto, userId);

        assertEquals(responseDto, result);
        assertEquals(userId, client.getUserId());
        verify(clientRepository).save(client);
    }

    @Test
    void shouldReturnClientWhenIdExists() {
        when(clientRepository.findById(id)).thenReturn(Optional.of(client));
        when(clientMapper.toResponse(client)).thenReturn(responseDto);

        assertEquals(responseDto, clientService.findById(id));
    }

    @Test
    void shouldThrowNotFoundWhenIdDoesNotExist() {
        when(clientRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ClientNotFoundException.class, () -> clientService.findById(id));
        verify(clientMapper, never()).toResponse(any());
    }

    @Test
    void shouldReturnAllClientsWhenSearchIsBlank() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Client> clients = new PageImpl<>(List.of(client), pageable, 1);
        when(clientRepository.findAll(pageable)).thenReturn(clients);
        when(clientMapper.toResponse(client)).thenReturn(responseDto);

        Page<ClientResponseDto> result = clientService.findAll("  ", pageable);

        assertEquals(List.of(responseDto), result.getContent());
        verify(clientRepository).findAll(pageable);
        verify(clientRepository, never()).findBySearch(anyString(), any());
    }

    @Test
    void shouldReturnFilteredClientsWhenSearchIsProvided() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Client> clients = new PageImpl<>(List.of(client), pageable, 1);
        when(clientRepository.findBySearch("Carlos", pageable)).thenReturn(clients);
        when(clientMapper.toResponse(client)).thenReturn(responseDto);

        Page<ClientResponseDto> result = clientService.findAll("Carlos", pageable);

        assertEquals(List.of(responseDto), result.getContent());
        verify(clientRepository).findAll(pageable);
        verify(clientRepository).findBySearch("Carlos", pageable);
    }

    @Test
    void shouldUpdateClientWhenIdAndUserIdExist() {
        when(clientRepository.findByIdAndUserId(id, userId)).thenReturn(Optional.of(client));
        when(clientRepository.save(client)).thenReturn(client);
        when(clientMapper.toResponse(client)).thenReturn(responseDto);

        ClientResponseDto result = clientService.update(id, updateDto, userId);

        assertEquals(responseDto, result);
        verify(clientMapper).updateEntity(updateDto, client);
        verify(clientRepository).save(client);
    }

    @Test
    void shouldThrowNotFoundWhenClientDoesNotBelongToUser() {
        when(clientRepository.findByIdAndUserId(id, userId)).thenReturn(Optional.empty());

        assertThrows(ClientNotFoundException.class, () -> clientService.update(id, updateDto, userId));

        verify(clientMapper, never()).updateEntity(any(), any());
        verify(clientRepository, never()).save(any());
    }
}
