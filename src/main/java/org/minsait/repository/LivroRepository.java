package org.minsait.repository;

import java.util.List;

import org.minsait.entity.Livro;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class LivroRepository implements PanacheRepository<Livro> {

    public List<Livro> listar(String autor, int pagina, int tamanho) {
        Page page = Page.of(pagina, tamanho);
        if (autor == null || autor.isBlank()) {
            return findAll().page(page).list();
        }

        String autorBusca = "%" + autor.trim().toLowerCase() + "%";
        return find("lower(autor) like ?1", autorBusca).page(page).list();
    }

    public List<Livro> listarDisponiveis() {
        return list("disponivel", true);
    }
}
