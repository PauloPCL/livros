package org.minsait.service;

import java.util.List;

import org.minsait.dto.LivroRequestDTO;
import org.minsait.entity.Livro;
import org.minsait.repository.LivroRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class LivroService {

    @Inject
    LivroRepository repository;

    @Transactional
    public Livro cadastrar(LivroRequestDTO request) {
        if (repository.count("isbn = ?1", request.getIsbn()) > 0) {
            throw new LivroConflictException("Já existe um livro com o ISBN informado");
        }

        Livro livro = new Livro();
        livro.titulo = request.getTitulo();
        livro.autor = request.getAutor();
        livro.isbn = request.getIsbn();
        livro.anoPublicacao = request.getAnoPublicacao();
        livro.disponivel = true;
        repository.persistAndFlush(livro);
        return livro;
    }

    public List<Livro> listar(String autor) {
        return listar(autor, 0, 10);
    }

    public List<Livro> listar(String autor, int pagina, int tamanho) {
        return repository.listar(autor, pagina, tamanho);
    }

    public List<Livro> listarDisponiveis() {
        return repository.listarDisponiveis();
    }

    public Livro buscar(Long id) {
        Livro livro = repository.findById(id);
        if (livro == null) {
            throw new LivroNotFoundException();
        }
        return livro;
    }

    @Transactional
    public Livro atualizar(Long id, LivroRequestDTO request) {
        Livro livro = buscar(id);

        if (!livro.isbn.equals(request.getIsbn())
                && repository.count("isbn = ?1", request.getIsbn()) > 0) {
            throw new LivroConflictException("Já existe um livro com o ISBN informado");
        }

        livro.titulo = request.getTitulo();
        livro.autor = request.getAutor();
        livro.isbn = request.getIsbn();
        livro.anoPublicacao = request.getAnoPublicacao();
        repository.persistAndFlush(livro);
        return livro;
    }

    @Transactional
    public Livro emprestar(Long id) {
        Livro livro = buscar(id);
        if (!Boolean.TRUE.equals(livro.disponivel)) {
            throw new LivroConflictException("Livro já está emprestado");
        }
        livro.disponivel = false;
        return livro;
    }

    @Transactional
    public Livro devolver(Long id) {
        Livro livro = buscar(id);
        if (Boolean.TRUE.equals(livro.disponivel)) {
            throw new LivroConflictException("Livro não está emprestado");
        }
        livro.disponivel = true;
        return livro;
    }

    @Transactional
    public void remover(Long id) {
        Livro livro = buscar(id);
        if (!Boolean.TRUE.equals(livro.disponivel)) {
            throw new LivroConflictException("Não é possível remover um livro emprestado");
        }
        repository.delete(livro);
    }
}
