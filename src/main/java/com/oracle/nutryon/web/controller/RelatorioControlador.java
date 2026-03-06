package com.oracle.nutryon.web.controller;

import com.oracle.nutryon.repository.RelatorioRepo;
<<<<<<< HEAD
import com.oracle.nutryon.repository.RelatorioRepo.RelatorioItemDTO;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
=======
import com.oracle.nutryon.repository.RelatorioItemDTO;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
>>>>>>> ba30162f7022525b8c2020a90ee6257151e94b96
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

<<<<<<< HEAD
/**
 * Controlador que expõe o relatório de refeições para um usuário em um dia
 * específico. Este endpoint delega a consulta para {@link RelatorioRepo}
 * e retorna uma coleção de itens com links HATEOAS.
 */
@RestController
@RequestMapping("/api/usuarios/{usuarioId}/relatorio")
=======
/* End point para consulta do relatório de refeições de um usuário. Esse
    relatório corresponde à função pipelined {@code FN_REL_REFEICOES_USUARIO},
    retornando para cada refeição do dia os totais de calorias e
    macronutrientes. */
    
@RestController
@RequestMapping("/api/usuarios")
>>>>>>> ba30162f7022525b8c2020a90ee6257151e94b96
public class RelatorioControlador {

  private final RelatorioRepo repo;

  public RelatorioControlador(RelatorioRepo repo) {
    this.repo = repo;
  }

<<<<<<< HEAD
  /**
   * Retorna o relatório agregando os macronutrientes consumidos por um
   * usuário em um determinado dia. O parâmetro dia deve estar no formato
   * ISO (yyyy-MM-dd).
   *
   * @param usuarioId identificador do usuário
   * @param dia data a ser consultada (obrigatória)
   * @return coleção de itens de relatório com links
   */
  @GetMapping
  public CollectionModel<EntityModel<RelatorioItemDTO>> porDia(
      @PathVariable Long usuarioId,
      @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate dia
  ) {
    List<RelatorioItemDTO> itens = repo.listarPorUsuarioEDia(usuarioId, dia);
    var models = itens.stream().map(item -> EntityModel.of(
        item,
        WebMvcLinkBuilder.linkTo(
            WebMvcLinkBuilder.methodOn(RelatorioControlador.class).porDia(usuarioId, dia)
        ).withSelfRel()
    )).toList();
    return CollectionModel.of(
        models,
        WebMvcLinkBuilder.linkTo(
            WebMvcLinkBuilder.methodOn(RelatorioControlador.class).porDia(usuarioId, dia)
        ).withSelfRel()
    );
=======
/*  Consulta o relatório de refeições de um usuário para o dia
  especificado. Se nenhum dia for informado, utiliza a data atual.*/

  @GetMapping("/{id}/relatorio")
  public CollectionModel<EntityModel<RelatorioItemDTO>> report(
      @PathVariable long id,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dia) {
    List<RelatorioItemDTO> items = repo.listByUserAndDay(id, dia);

    // Mapeia cada item para EntityModel com link de self
    List<EntityModel<RelatorioItemDTO>> models = items.stream()
        .map(item -> EntityModel.of(item,
            WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(RelatorioControlador.class)
                .report(id, dia)).withSelfRel()))
        .toList();
    return CollectionModel.of(models,
        WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(RelatorioControlador.class)
            .report(id, dia)).withSelfRel());
>>>>>>> ba30162f7022525b8c2020a90ee6257151e94b96
  }
}