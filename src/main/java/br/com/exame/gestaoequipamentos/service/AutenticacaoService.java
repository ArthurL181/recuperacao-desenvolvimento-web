package br.com.exame.gestaoequipamentos.service;

import br.com.exame.gestaoequipamentos.dto.LoginRequest;
import br.com.exame.gestaoequipamentos.dto.TokenResponse;
import br.com.exame.gestaoequipamentos.exception.CredenciaisInvalidasException;
import br.com.exame.gestaoequipamentos.security.TokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AutenticacaoService {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AutenticacaoService(AuthenticationManager authenticationManager, TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    public TokenResponse autenticar(LoginRequest requisicao) {
        try {
            Authentication autenticacao = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(requisicao.email().trim(), requisicao.senha()));
            UserDetails usuario = (UserDetails) autenticacao.getPrincipal();
            return TokenResponse.bearer(tokenService.gerarToken(usuario));
        } catch (AuthenticationException excecao) {
            throw new CredenciaisInvalidasException();
        }
    }
}
