package com.vendas.usuario_service.service;

import com.vendas.usuario_service.dto.LoginRequestDto;
import com.vendas.usuario_service.dto.LoginResponseDto;
import com.vendas.usuario_service.dto.UserRequestDto;
import com.vendas.usuario_service.dto.UserResponseDto;
import com.vendas.usuario_service.entity.User;
import com.vendas.usuario_service.exception.EmailAlreadyExistsException;
import com.vendas.usuario_service.exception.InvalidCredentialsException;
import com.vendas.usuario_service.exception.UserNotFoundException;
import com.vendas.usuario_service.mapper.UserMapper;
import com.vendas.usuario_service.repository.UserRepository;
import com.vendas.usuario_service.util.DatabaseConstraintUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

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
            if (DatabaseConstraintUtils.isUniqueViolation(ex)) {
                throw new EmailAlreadyExistsException("Email already registered");
            }
            throw ex;
        }
        return userMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public LoginResponseDto login(LoginRequestDto dto){
        User user = userRepository.findByEmail(dto.email())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password."));

        if (!passwordEncoder.matches(dto.password(), user.getPassword())){
            throw new InvalidCredentialsException("Invalid email or password.");
        }
        String token = tokenService.generateToken(user);
        return new LoginResponseDto(token, "Bearer");
    }

    @Transactional(readOnly = true)
    public UserResponseDto findById(UUID id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found."));
        return userMapper.toResponse(user);
    }
}
