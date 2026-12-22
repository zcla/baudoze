package zcla71.baudoze.biblia.controller;

import java.util.List;
import java.util.Map;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import lombok.RequiredArgsConstructor;
import zcla71.baudoze.biblia.dto.nv.NvLivro;
import zcla71.baudoze.biblia.dto.nv.NvVersiculo;
import zcla71.baudoze.biblia.entity.Capitulo;
import zcla71.baudoze.biblia.entity.Livro;
import zcla71.baudoze.biblia.service.BibliaListaService;
import zcla71.baudoze.biblia.service.BibliaService;
import zcla71.baudoze.common.controller.BauBaseController;

@RequiredArgsConstructor
@Controller
@RequestMapping("/biblias")
public class BibliaController extends BauBaseController {
	final private BibliaService bibliaService;
	final private BibliaListaService bibliaViewService;

	// Controller

	@GetMapping({"", "/"})
	public ModelAndView biblia() {
		ModelAndView result = getModelAndView("/biblias/index");
		result.addObject("data", Map.of(
			"biblias", bibliaViewService.listarBiblias()
		));
		return result;
	}

	@GetMapping("/nv")
	public ModelAndView novaVulgata() {
		ModelAndView result = getModelAndView("/biblias/nv");
		List<NvLivro> nv = bibliaService.buscaNovaVulgata();
		result.addObject("data", Map.of(
			"nv", nv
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

	@GetMapping("/{idBiblia}")
	public ModelAndView bibliaId(@PathVariable @NonNull Long idBiblia) {
		ModelAndView result = getModelAndView("/biblias/biblia");
		result.addObject("data", Map.of(
			"biblia", bibliaViewService.buscarBiblia(idBiblia),
			"livros", bibliaViewService.listarLivros(idBiblia)
		));
		return result;
	}

	@GetMapping("/livro/{idLivro}")
	public ModelAndView livroId(@PathVariable @NonNull Long idLivro) {
		ModelAndView result = getModelAndView("/biblias/livro");
		Livro livro = bibliaService.buscaLivroPorId(idLivro);
		Long idBiblia = livro.getBiblia().getId();
		result.addObject("data", Map.of(
			"biblia", bibliaViewService.buscarBiblia(idBiblia),
			"livro", bibliaViewService.buscarLivro(idBiblia, idLivro),
			"capitulos", bibliaViewService.listarCapitulos(idLivro)
		));
		return result;
	}

	@GetMapping("/livro/capitulo/{idCapitulo}")
	public ModelAndView capituloId(@PathVariable @NonNull Long idCapitulo) {
		ModelAndView result = getModelAndView("/biblias/capitulo");
		Capitulo capitulo = bibliaService.buscaCapituloPorId(idCapitulo);
		Long idLivro = capitulo.getLivro().getId();
		Long idBiblia = capitulo.getLivro().getBiblia().getId();
		result.addObject("data", Map.of(
			"biblia", bibliaViewService.buscarBiblia(idBiblia),
			"livro", bibliaViewService.buscarLivro(idBiblia, idLivro),
			"capitulo", bibliaViewService.buscarCapitulo(idLivro, idCapitulo),
			"versiculos", bibliaViewService.listarVersiculos(idCapitulo)
		));
		return result;
	}
}
