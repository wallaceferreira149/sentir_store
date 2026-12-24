package dev.arcanus.api_store.repositorios;

import dev.arcanus.api_store.legacy.catalogo.entity.Catalogo;
import dev.arcanus.api_store.legacy.catalogo.repository.CatalogoRepository;
import dev.arcanus.api_store.legacy.categoria.entity.Categoria;
import dev.arcanus.api_store.legacy.categoria.repository.CategoriaRepository;
import dev.arcanus.api_store.modules.store.entities.Cliente;
import dev.arcanus.api_store.legacy.cliente.repository.ClienteRepository;
import dev.arcanus.api_store.legacy.fabricante.entity.Fabricante;
import dev.arcanus.api_store.legacy.fabricante.repository.FabricanteRepository;
import dev.arcanus.api_store.modules.store.entities.Loja;
import dev.arcanus.api_store.legacy.loja.repository.LojaRepository;
import dev.arcanus.api_store.legacy.peca.entity.Peca;
import dev.arcanus.api_store.legacy.peca.repository.PecaRepository;
import dev.arcanus.api_store.modules.auth.value_objects.Role;
import dev.arcanus.api_store.legacy.usuario.entity.Usuario;
import dev.arcanus.api_store.legacy.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class RepositoriosBaseTest {

    @Autowired
    private LojaRepository lojas;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private ClienteRepository clientes;

    @Autowired
    private FabricanteRepository fabricantes;

    @Autowired
    private CategoriaRepository categorias;

    @Autowired
    private CatalogoRepository catalogos;

    @Autowired
    private PecaRepository pecas;

    @Test
    void salvaAgregadosDaFundacao() {
        Loja loja = lojas.saveAndFlush(loja("11222333000181"));
        Usuario usuario = usuarios.saveAndFlush(usuario(loja, "lojista@renata.local"));
        Cliente cliente = clientes.saveAndFlush(cliente(loja, "+5561999990000"));
        Fabricante fabricante = fabricantes.saveAndFlush(fabricante(loja));
        Categoria categoria = categorias.saveAndFlush(categoria(loja));
        Catalogo catalogo = catalogos.saveAndFlush(catalogo(loja, fabricante));
        Peca peca = pecas.saveAndFlush(peca(catalogo, categoria, "BL-001"));

        assertThat(loja.getId()).isNotNull();
        assertThat(usuario.getPapel()).isEqualTo(Role.LOJISTA);
        assertThat(cliente.getTelefone()).isEqualTo("+5561999990000");
        assertThat(catalogo.getComissao()).isEqualByComparingTo(new BigDecimal("15.00"));
        assertThat(catalogo.getStatus()).isNotNull();
        assertThat(peca.getCusto()).isNull();
    }

    @Test
    void bloqueiaTelefoneDuplicadoNaMesmaLoja() {
        Loja loja = lojas.saveAndFlush(loja("11222333000181"));
        clientes.saveAndFlush(cliente(loja, "+5561999990000"));

        assertThatThrownBy(() -> clientes.saveAndFlush(cliente(loja, "+5561999990000")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void permiteMesmoTelefoneEmLojasDiferentes() {
        Loja primeira = lojas.saveAndFlush(loja("11222333000181"));
        Loja segunda = lojas.saveAndFlush(loja("99888777000166"));
        clientes.saveAndFlush(cliente(primeira, "+5561999990000"));

        Cliente outraLoja = clientes.saveAndFlush(cliente(segunda, "+5561999990000"));

        assertThat(outraLoja.getId()).isNotNull();
    }

    @Test
    void bloqueiaPecaDuplicadaNoMesmoCatalogo() {
        Loja loja = lojas.saveAndFlush(loja("11222333000181"));
        Fabricante fabricante = fabricantes.saveAndFlush(fabricante(loja));
        Categoria categoria = categorias.saveAndFlush(categoria(loja));
        Catalogo catalogo = catalogos.saveAndFlush(catalogo(loja, fabricante));
        pecas.saveAndFlush(peca(catalogo, categoria, "BL-001"));

        assertThatThrownBy(() -> pecas.saveAndFlush(peca(catalogo, categoria, "BL-001")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void permiteMesmoCodigoEmOutroCatalogo() {
        Loja loja = lojas.saveAndFlush(loja("11222333000181"));
        Fabricante fabricante = fabricantes.saveAndFlush(fabricante(loja));
        Categoria categoria = categorias.saveAndFlush(categoria(loja));
        Catalogo primeiro = catalogos.saveAndFlush(catalogo(loja, fabricante));
        Catalogo segundo = catalogos.saveAndFlush(catalogo(loja, fabricante));
        pecas.saveAndFlush(peca(primeiro, categoria, "BL-001"));

        Peca outra = pecas.saveAndFlush(peca(segundo, categoria, "BL-001"));

        assertThat(outra.getId()).isNotNull();
    }

    @Test
    void bloqueiaCustoNegativo() {
        Loja loja = lojas.saveAndFlush(loja("11222333000181"));
        Fabricante fabricante = fabricantes.saveAndFlush(fabricante(loja));
        Categoria categoria = categorias.saveAndFlush(categoria(loja));
        Catalogo catalogo = catalogos.saveAndFlush(catalogo(loja, fabricante));
        Peca peca = peca(catalogo, categoria, "BL-001");
        peca.setCusto(-1L);

        assertThatThrownBy(() -> pecas.saveAndFlush(peca))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Loja loja(String cnpj) {
        Loja loja = new Loja();
        loja.setNome("Renata Store");
        loja.setCnpj(cnpj);
        loja.setEndereco("Brasília/DF");
        loja.setTelefone("+556133334444");
        loja.setChavePix("renata@example.com");
        return loja;
    }

    private Usuario usuario(Loja loja, String email) {
        Usuario usuario = new Usuario();
        usuario.setLoja(loja);
        usuario.setNome("Lojista");
        usuario.setEmail(email);
        usuario.setSenhaHash("hash");
        usuario.setPapel(Role.LOJISTA);
        return usuario;
    }

    private Cliente cliente(Loja loja, String telefone) {
        Cliente cliente = new Cliente();
        cliente.setLoja(loja);
        cliente.setNome("Cliente Teste");
        cliente.setTelefone(telefone);
        cliente.setCodigoAcessoHash("hash");
        cliente.setConsentimentoEm(Instant.now());
        cliente.setConsentimentoTexto("Aceito os termos.");
        return cliente;
    }

    private Fabricante fabricante(Loja loja) {
        Fabricante fabricante = new Fabricante();
        fabricante.setLoja(loja);
        fabricante.setNome("Fabricante Teste");
        fabricante.setContato("(61) 99999-0000");
        return fabricante;
    }

    private Categoria categoria(Loja loja) {
        Categoria categoria = new Categoria();
        categoria.setLoja(loja);
        categoria.setNome("Blusa");
        return categoria;
    }

    private Catalogo catalogo(Loja loja, Fabricante fabricante) {
        Catalogo catalogo = new Catalogo();
        catalogo.setLoja(loja);
        catalogo.setFabricante(fabricante);
        catalogo.setNome("Verão 2026");
        catalogo.setValidadeInicio(LocalDate.of(2026, 11, 1));
        catalogo.setValidadeFim(LocalDate.of(2026, 12, 31));
        catalogo.setComissao(new BigDecimal("15.00"));
        return catalogo;
    }

    private Peca peca(Catalogo catalogo, Categoria categoria, String codigo) {
        Peca peca = new Peca();
        peca.setCatalogo(catalogo);
        peca.setCategoria(categoria);
        peca.setCodigo(codigo);
        peca.setCor("Preto");
        peca.setTamanho("M");
        return peca;
    }
}
