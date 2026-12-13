package com.vendas.usuario_service.service.client.service;

import com.vendas.usuario_service.client.ViaCepClient;
import com.vendas.usuario_service.client.ViaCepResponse;
import com.vendas.usuario_service.dto.client.dto.AddressRequestDto;
import com.vendas.usuario_service.dto.client.dto.AddressResponseDto;
import com.vendas.usuario_service.entity.Address;
import com.vendas.usuario_service.entity.User;
import com.vendas.usuario_service.exception.AddressNotFoundException;
import com.vendas.usuario_service.exception.UserNotFoundException;
import com.vendas.usuario_service.exception.ZipCodeServiceUnavailableException;
import com.vendas.usuario_service.mapper.client.mapper.AddressMapper;
import com.vendas.usuario_service.repository.AddressRepository;
import com.vendas.usuario_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final AddressMapper addressMapper;
    private final ViaCepClient viaCepClient;

    public AddressResponseDto save(UUID userId, AddressRequestDto dto){
        ViaCepResponse viaCep = lookupZipCode(dto.zipCode());

        Address address = addressRepository.findByUserId(userId)
                .orElseGet(() -> newAddressFor(userId));

        addressMapper.updateEntity(dto, address);
        address.setStreet(viaCep.logradouro());
        address.setNeighborhood(viaCep.bairro());
        address.setCity(viaCep.localidade());
        address.setState(viaCep.uf());

        return addressMapper.toResponse(addressRepository.save(address));

    }

    @Transactional(readOnly = true)
    public AddressResponseDto findByUserId(UUID userId){
        Address address = addressRepository.findByUserId(userId)
                .orElseThrow(() -> new AddressNotFoundException("Address not found for user with ID: " + userId));
        return addressMapper.toResponse(address);
    }

    private ViaCepResponse lookupZipCode(String zipCode){
        try {
            return viaCepClient.findByZipCode(zipCode)
                    .orElseThrow(() -> new ZipCodeServiceUnavailableException("Zip code service is unavailable."));
        } catch (RestClientException ex) {
            log.error("ViaCEP lookup failed for zip code {}", zipCode, ex);
            throw new ZipCodeServiceUnavailableException("Zip code service is unavailable.");
        }
    }

    private Address newAddressFor(UUID userId){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        Address address = new Address();
        address.setUser(user);
        return address;
    }
}
