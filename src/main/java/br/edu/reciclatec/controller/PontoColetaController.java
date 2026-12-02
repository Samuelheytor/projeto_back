package br.edu.reciclatec.controller;
import br.edu.reciclatec.model.PontoColeta;
import br.edu.reciclatec.service.PontoColetaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
@Controller
public class PontoColetaController {
 private final PontoColetaService service;
 public PontoColetaController(PontoColetaService service){this.service=service;}
 @InitBinder("ponto") void campos(WebDataBinder binder){binder.setAllowedFields("nome","cidade","endereco","categoria","observacao");}
 @GetMapping({"/pontos-coleta","/pontos-coleta.html"}) public String publico(@RequestParam(defaultValue="") String cidade,Model m){m.addAttribute("pontos",service.listar(cidade));m.addAttribute("cidade",cidade);return "pontos-coleta";}
 @GetMapping("/admin/pontos") public String admin(Model m){m.addAttribute("pontos",service.listar(""));return "admin/pontos";}
 @GetMapping("/admin/pontos/novo") public String novo(Model m){m.addAttribute("ponto",new PontoColeta());return "admin/form";}
 @GetMapping("/admin/pontos/{id}/editar") public String editar(@PathVariable Long id,Model m){m.addAttribute("ponto",service.buscar(id));m.addAttribute("idEdicao",id);return "admin/form";}
 @PostMapping("/admin/pontos") public String criar(@Valid @ModelAttribute("ponto") PontoColeta p,BindingResult errors){if(errors.hasErrors())return "admin/form";service.criar(p);return "redirect:/admin/pontos";}
 @PostMapping("/admin/pontos/{id}") public String atualizar(@PathVariable Long id,@Valid @ModelAttribute("ponto") PontoColeta p,BindingResult errors,Model m){if(errors.hasErrors()){m.addAttribute("idEdicao",id);return "admin/form";}service.atualizar(id,p);return "redirect:/admin/pontos";}
 @PostMapping("/admin/pontos/{id}/excluir") public String excluir(@PathVariable Long id){service.excluir(id);return "redirect:/admin/pontos";}
}
