package org.minsait.entity;

import java.time.Year;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AnoPublicacaoValidoValidator implements ConstraintValidator<AnoPublicacaoValido, Integer> {
    @Override
    public boolean isValid(Integer anoPublicacao, ConstraintValidatorContext context) {
        if (anoPublicacao == null) {
            return true;
        }
        return anoPublicacao >= 1500 && anoPublicacao <= Year.now().getValue();
    }
}
