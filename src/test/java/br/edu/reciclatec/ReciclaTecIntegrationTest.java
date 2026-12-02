package br.edu.reciclatec;

import br.edu.reciclatec.repository.PontoColetaRepository;
import br.edu.reciclatec.repository.TentativaQuizRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:reciclatec-test;DB_CLOSE_DELAY=-1","spring.security.user.password=test-only"})
@AutoConfigureMockMvc
@Transactional
class ReciclaTecIntegrationTest {
 @Autowired MockMvc mvc;
 @Autowired PontoColetaRepository pontos;
 @Autowired TentativaQuizRepository tentativas;
 @Test void todasAsPaginasERecursos() throws Exception {
  for(String rota : new String[]{"/","/index.html","/Default.html","/lixo-eletronico","/materiais-metais","/impactos-ambientais","/saude-seguranca","/reciclagem-processo","/logistica-reversa","/descarte-correto","/pilhas-baterias","/computadores","/celulares-perifericos","/economia-circular","/consumo-consciente","/pontos-coleta","/quiz"}){
   mvc.perform(get(rota)).andExpect(status().isOk()).andExpect(content().string(containsString("Recicla Tec")));
  }
  mvc.perform(get("/materiais-metais.html")).andExpect(redirectedUrl("/materiais-metais"));
  mvc.perform(get("/assets/css/style.css")).andExpect(status().isOk());
  mvc.perform(get("/assets/js/script.js")).andExpect(status().isOk());
  mvc.perform(get("/assets/img/logo-recicla-tec.svg")).andExpect(status().isOk());
  mvc.perform(get("/assets/img/photos/collection-point.webp")).andExpect(status().isOk());
 }
 @Test void listaEFiltraPontos() throws Exception {
  assertThat(pontos.count()).isEqualTo(8);
  mvc.perform(get("/pontos-coleta").param("cidade","Várzea Grande"))
    .andExpect(status().isOk()).andExpect(content().string(containsString("ASMATS")))
    .andExpect(content().string(not(containsString("Pantanal Shopping"))));
 }
 @Test void adminExigeAutenticacao() throws Exception {
  mvc.perform(get("/admin/pontos")).andExpect(status().is3xxRedirection());
  mvc.perform(post("/admin/pontos").with(csrf())).andExpect(status().is3xxRedirection());
 }
 @Test @WithMockUser(roles="USER") void usuarioSemPerfilNaoAdministra() throws Exception {
  mvc.perform(get("/admin/pontos")).andExpect(status().isForbidden());
 }
 @Test @WithMockUser(roles="ADMIN") void cadastroEdicaoExclusaoEValidacao() throws Exception {
  mvc.perform(get("/admin/pontos")).andExpect(status().isOk());
  mvc.perform(get("/admin/pontos/novo")).andExpect(status().isOk());
  mvc.perform(post("/admin/pontos").with(csrf()).param("nome","").param("cidade","Outra"))
   .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("ponto","nome","cidade"));
  mvc.perform(post("/admin/pontos").with(csrf()).param("nome","Teste").param("cidade","Cuiabá").param("endereco","Rua de teste").param("categoria","Pilhas").param("observacao","Somente demonstração"))
   .andExpect(redirectedUrl("/admin/pontos"));
  var p=pontos.findByCidadeOrderByNomeAsc("Cuiabá").stream().filter(x->x.getNome().equals("Teste")).findFirst().orElseThrow();
  mvc.perform(get("/admin/pontos/{id}/editar",p.getId())).andExpect(status().isOk());
  mvc.perform(post("/admin/pontos/{id}",p.getId()).with(csrf()).param("nome","Teste atualizado").param("cidade","Várzea Grande").param("endereco","Rua de teste").param("categoria","Pilhas").param("observacao","Somente demonstração"))
   .andExpect(redirectedUrl("/admin/pontos"));
  assertThat(pontos.findById(p.getId()).orElseThrow().getNome()).isEqualTo("Teste atualizado");
  mvc.perform(post("/admin/pontos/{id}/excluir",p.getId())).andExpect(status().isForbidden());
  mvc.perform(post("/admin/pontos/{id}/excluir",p.getId()).with(csrf())).andExpect(redirectedUrl("/admin/pontos"));
  assertThat(pontos.findById(p.getId())).isEmpty();
  mvc.perform(get("/admin/pontos/999999/editar")).andExpect(status().isNotFound());
 }
 @Test void corrigeQuizEPersisteTentativa() throws Exception {
  long antes=tentativas.count();
  mvc.perform(post("/quiz").with(csrf()).param("q0","1").param("q1","0").param("q2","2").param("q3","1").param("q4","0").param("q5","2"))
    .andExpect(status().isOk()).andExpect(content().string(containsString("6/6 acertos")));
  assertThat(tentativas.count()).isEqualTo(antes+1);
  mvc.perform(post("/quiz").with(csrf()).param("q0","99")).andExpect(status().isOk()).andExpect(model().attributeExists("erro"));
  assertThat(tentativas.count()).isEqualTo(antes+1);
 }
}
