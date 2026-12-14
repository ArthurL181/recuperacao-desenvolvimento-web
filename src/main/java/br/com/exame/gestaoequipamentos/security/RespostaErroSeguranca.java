package br.com.exame.gestaoequipamentos.security;

import br.com.exame.gestaoequipamentos.dto.ErroResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class RespostaErroSeguranca implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public RespostaErroSeguranca(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException excecao) throws IOException {
        String cabecalho = request.getHeader(HttpHeaders.AUTHORIZATION);
        String mensagem = cabecalho == null || cabecalho.isBlank()
                ? "É necessário estar autenticado para acessar este recurso"
                : "Token de acesso inválido ou expirado";

        escrever(response, ErroResponse.de(HttpStatus.UNAUTHORIZED, "Não autorizado", mensagem));
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException excecao) throws IOException {
        escrever(response, ErroResponse.de(HttpStatus.FORBIDDEN, "Acesso negado",
                "O perfil do usuário não possui permissão para realizar esta operação"));
    }

    private void escrever(HttpServletResponse response, ErroResponse erro) throws IOException {
        response.setStatus(erro.status());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getOutputStream(), erro);
    }
}
