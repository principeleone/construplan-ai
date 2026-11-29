package com.construplan.admin.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.construplan.admin.model.entity.Usuario;
import com.construplan.admin.repository.UsuarioRepository;
import com.construplan.model.entity.Rol;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void encodesPasswordBeforeSavingNewUser() {
        Usuario newUser = Usuario.builder()
                .username("portero2")
                .password("clave123")
                .rol(Rol.PORTERO)
                .activo(true)
                .build();

        when(usuarioRepository.existsByUsername("portero2")).thenReturn(false);
        when(passwordEncoder.encode("clave123")).thenReturn("$2a$10$hashedPasswordValue");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        boolean saved = usuarioService.registrarUsuario(newUser);

        assertTrue(saved);
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertEquals("$2a$10$hashedPasswordValue", captor.getValue().getPassword());
        assertNotEquals("clave123", captor.getValue().getPassword());
        verify(passwordEncoder).encode("clave123");
    }

    @Test
    void rejectsShortPasswordBeforeEncoding() {
        Usuario shortPassUser = Usuario.builder()
                .username("portero3")
                .password("12345")
                .rol(Rol.PORTERO)
                .activo(true)
                .build();

        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(shortPassUser));
        verify(passwordEncoder, never()).encode(any());
        verify(usuarioRepository, never()).save(any());
    }
}
