package com.generation.projeto_final_bloco_02.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.generation.projeto_final_bloco_02.model.Usuario;
import com.generation.projeto_final_bloco_02.model.UsuarioLogin;
import com.generation.projeto_final_bloco_02.repository.UsuarioRepository;
import com.generation.projeto_final_bloco_02.security.JwtService;
import com.generation.projeto_final_bloco_02.security.UserDetailsServiceImpl;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    public Optional<Usuario> cadastrarUsuario(Usuario usuario) {

        if (usuarioRepository.findByUsuario(usuario.getUsuario()).isPresent())
            return Optional.empty();

        usuario.setSenha(criptografarSenha(usuario.getSenha()));

        return Optional.of(usuarioRepository.save(usuario));
    }

    public Optional<UsuarioLogin> autenticarUsuario(UsuarioLogin usuarioLogin) {

        Optional<Usuario> usuario = usuarioRepository.findByUsuario(usuarioLogin.getUsuario());

        if (usuario.isPresent()) {

            if (compararSenhas(usuarioLogin.getSenha(), usuario.get().getSenha())) {

                usuarioLogin.setId(usuario.get().getId());
                usuarioLogin.setNome(usuario.get().getNome());
                usuarioLogin.setFoto(usuario.get().getFoto());

                // Gera token JWT real
                UserDetails userDetails = userDetailsService
                        .loadUserByUsername(usuarioLogin.getUsuario());

                String token = jwtService.generateToken((com.generation.projeto_final_bloco_02.security.UserDetailsImpl) userDetails);
                usuarioLogin.setToken(token);

                return Optional.of(usuarioLogin);
            }
        }

        return Optional.empty();
    }

    private String criptografarSenha(String senha) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.encode(senha);
    }

    private boolean compararSenhas(String senhaDigitada, String senhaBanco) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.matches(senhaDigitada, senhaBanco);
    }
}