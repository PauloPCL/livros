package org.minsait.service;

public class LivroNotFoundException extends RuntimeException {
    public LivroNotFoundException() {
        super("Livro não encontrado");
    }
}
