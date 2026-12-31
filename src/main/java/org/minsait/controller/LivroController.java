package org.minsait.controller;

import java.net.URI;
import java.util.List;

import org.minsait.dto.LivroRequestDTO;
import org.minsait.dto.LivroResponseDTO;
import org.minsait.entity.Livro;
import org.minsait.service.LivroService;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.DefaultValue;

@Path("/livros")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class LivroController {

    @Inject
    LivroService service;

    @POST
    public Response cadastrar(@Valid LivroRequestDTO request) {
        Livro livro = service.cadastrar(request);
        LivroResponseDTO response = LivroResponseDTO.from(livro);
        return Response.created(URI.create("/livros/" + livro.id))
                .entity(response)
                .build();
    }

    @GET
    public List<LivroResponseDTO> listar(
            @QueryParam("autor") String autor,
            @QueryParam("pagina") @DefaultValue("0") @Min(0) int pagina,
            @QueryParam("tamanho") @DefaultValue("10") @Min(1) int tamanho) {
        return service.listar(autor, pagina, tamanho).stream()
                .map(LivroResponseDTO::from)
                .toList();
    }

    @GET
    @Path("/disponiveis")
    public List<LivroResponseDTO> listarDisponiveis() {
        return service.listarDisponiveis().stream()
                .map(LivroResponseDTO::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    public LivroResponseDTO buscar(@PathParam("id") Long id) {
        return LivroResponseDTO.from(service.buscar(id));
    }

    @PUT
    @Path("/{id}")
    public LivroResponseDTO atualizar(
            @PathParam("id") Long id,
            @Valid LivroRequestDTO request) {
        return LivroResponseDTO.from(service.atualizar(id, request));
    }

    @PATCH
    @Path("/{id}/emprestar")
    public LivroResponseDTO emprestar(@PathParam("id") Long id) {
        return LivroResponseDTO.from(service.emprestar(id));
    }

    @PATCH
    @Path("/{id}/devolver")
    public LivroResponseDTO devolver(@PathParam("id") Long id) {
        return LivroResponseDTO.from(service.devolver(id));
    }

    @DELETE
    @Path("/{id}")
    public Response remover(@PathParam("id") Long id) {
        service.remover(id);
        return Response.noContent().build();
    }
}
