package zcla71.baudoze.biblia.controller;

import java.util.List;
import java.util.Map;

import org.springframework.lang.NonNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import lombok.RequiredArgsConstructor;
import zcla71.baudoze.auth_user.entity.AuthRole;
import zcla71.baudoze.auth_user.entity.AuthUser;
import zcla71.baudoze.biblia.dto.VersiculoLista;
import zcla71.baudoze.biblia.dto.nv.NvVersiculo;
import zcla71.baudoze.biblia.service.BibliaListaService;
import zcla71.baudoze.biblia.service.BibliaService;
import zcla71.baudoze.common.controller.BauBaseController;

@RequiredArgsConstructor
@Controller
@RequestMapping("/biblias")
public class BibliaController extends BauBaseController {
	final private BibliaService bibliaService;
	final private BibliaListaService bibliaListaService;

	// Index

	@GetMapping({"", "/"})
	public ModelAndView biblia() {
		ModelAndView result = getModelAndView("/biblias/index");
		result.addObject("data", Map.of(
			"biblias", bibliaListaService.listarBiblias()
		));
		return result;
	}

	// Nova Vulgata

	@GetMapping("/nv")
	public ModelAndView novaVulgata() {
		ModelAndView result = getModelAndView("/biblias/nv");
		result.addObject("data", Map.of(
			"nv", bibliaService.buscaNovaVulgata()
		));
		return result;
	}

	@ResponseBody
	@GetMapping("/nv/texto")
	public List<NvVersiculo> novaVulgataTexto(
			@RequestParam String livro,
			@RequestParam(required = false, defaultValue = "") String capitulo) {
		return bibliaService.buscaNovaVulgata(livro, capitulo);
	}

	// Outras Bíblias

	@GetMapping("/{idBiblia}")
	public ModelAndView bibliaId(
			@PathVariable @NonNull Long idBiblia,
			@AuthenticationPrincipal AuthUser authUser) {
		ModelAndView result = getModelAndView("/biblias/biblia");
		result.addObject("data", Map.of(
			"biblia", bibliaListaService.buscarBiblia(idBiblia),
			"livros", bibliaListaService.listarLivrosNavegacao(idBiblia),
			"livrosNovaVulgata", bibliaService.buscaNovaVulgataSelecao(),
			"podeEditarMapeamento", podeEditarMapeamento(authUser)
		));
		return result;
	}

	private static boolean podeEditarMapeamento(AuthUser authUser) {
		return authUser != null && authUser.getAuthorities().stream()
				.map(authority -> authority.getAuthority())
				.anyMatch(("ROLE_" + AuthRole.ADMIN)::equals);
	}

	@ResponseBody
	@GetMapping("/capitulo/{idCapitulo}")
	public List<VersiculoLista> capituloTexto(@PathVariable @NonNull Long idCapitulo) {
		return bibliaListaService.listarVersiculos(idCapitulo);
	}
}
