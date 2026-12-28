package com.fiapx.core.shared.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("Deve responder 422 com a mensagem da regra violada")
    void shouldReturn422WhenDomainRuleIsViolated() {
        ProblemDetail problem = handler.handleDomain(new DomainException("Nome é obrigatório"));

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY.value());
        assertThat(problem.getDetail()).isEqualTo("Nome é obrigatório");
    }
}
