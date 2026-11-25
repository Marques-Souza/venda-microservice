package com.vendas.usuario_service.service;

import com.vendas.usuario_service.dto.UserRequestDto;
import com.vendas.usuario_service.dto.UserResponseDto;
import com.vendas.usuario_service.entity.User;
import com.vendas.usuario_service.exception.EmailAlreadyExistsException;
import com.vendas.usuario_service.mapper.UserMapper;
import com.vendas.usuario_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDto create(UserRequestDto dto){
        if (userRepository.existsByEmail(dto.email())){
            throw new EmailAlreadyExistsException("Email already registered");
        }

        User user = userMapper.toEntity(dto);
        user.setPassword(passwordEncoder.encode(dto.password()));
        User saved;

        try {
            saved = userRepository.saveAndFlush(user);
        }catch (DataIntegrityViolationException ex){
            throw new EmailAlreadyExistsException("Email already registered");
        }
        return userMapper.toResponse(saved);
    }
}
