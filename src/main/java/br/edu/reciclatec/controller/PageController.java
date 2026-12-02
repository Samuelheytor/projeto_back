package br.edu.reciclatec.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
@Controller
public class PageController {
 @GetMapping({"/","/index","/index.html","/Default.html"}) public String inicio(){return "index";}
 @GetMapping("/{page:lixo-eletronico|materiais-metais|impactos-ambientais|saude-seguranca|reciclagem-processo|logistica-reversa|descarte-correto|pilhas-baterias|computadores|celulares-perifericos|economia-circular|consumo-consciente}") public String pagina(@PathVariable String page){return page;}
 @GetMapping("/{page:lixo-eletronico|materiais-metais|impactos-ambientais|saude-seguranca|reciclagem-processo|logistica-reversa|descarte-correto|pilhas-baterias|computadores|celulares-perifericos|economia-circular|consumo-consciente}.html") public String antigo(@PathVariable String page){return "redirect:/"+page;}
}
