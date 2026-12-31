package org.minsait.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Entity
public class Livro extends PanacheEntity {

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    public String titulo;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    public String autor;

    @NotBlank
    @Size(min = 13, max = 13)
    @Column(nullable = false, unique = true, length = 13)
    public String isbn;

    @NotNull
    @Min(1500)
    @AnoPublicacaoValido
    @Column(nullable = false)
    public Integer anoPublicacao;

    @NotNull
    @Column(nullable = false)
    public Boolean disponivel = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    public Categoria categoria;

    @PrePersist
    public void inicializarDisponibilidade() {
        if (disponivel == null) {
            disponivel = true;
        }
    }
}

@Documented
@Constraint(validatedBy = AnoPublicacaoValidoValidator.class)
@Target({ ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@interface AnoPublicacaoValido {
    String message() default "anoPublicacao deve estar entre 1500 e o ano atual";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
