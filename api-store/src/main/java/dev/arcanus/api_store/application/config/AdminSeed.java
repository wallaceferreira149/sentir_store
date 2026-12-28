//package dev.arcanus.api_store.application.config;
//
//import dev.arcanus.api_store.modules.store.entities.Loja;
//import dev.arcanus.api_store.legacy.loja.repository.LojaRepository;
//import dev.arcanus.api_store.modules.auth.value_objects.Role;
//import dev.arcanus.api_store.legacy.usuario.entity.Usuario;
//import dev.arcanus.api_store.legacy.usuario.repository.UsuarioRepository;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.boot.ApplicationArguments;
//import org.springframework.boot.ApplicationRunner;
//import org.springframework.context.annotation.Profile;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
//
/// **
// * Garante uma Loja e um ADMIN inicial no ambiente de desenvolvimento.
// */
//@Component
//@Profile("dev")
//public class AdminSeed implements ApplicationRunner {
//
//    private static final Logger log = LoggerFactory.getLogger(AdminSeed.class);
//
//    private final UsuarioRepository usuarios;
//    private final LojaRepository lojas;
//    private final PasswordEncoder senhas;
//    private final AdminProperties admin;
//
//    public AdminSeed(UsuarioRepository usuarios, LojaRepository lojas, PasswordEncoder senhas, AdminProperties admin) {
//        this.usuarios = usuarios;
//        this.lojas = lojas;
//        this.senhas = senhas;
//        this.admin = admin;
//    }
//
//    @Override
//    @Transactional
//    public void run(ApplicationArguments args) {
//        Loja loja = lojas.findFirstByOrderByCriadoEmAsc().orElseGet(() -> {
//            Loja nova = new Loja();
//            nova.setNome("Renata Store");
//            nova.setCnpj("11222333000181");
//            nova.setEndereco("Brasília/DF");
//            nova.setTelefone("+5561999990000");
//            return lojas.save(nova);
//        });
//
//        if (usuarios.existsByEmailIgnoreCase(admin.email())) {
//            return;
//        }
//
//        Usuario usuario = new Usuario();
//        usuario.setLoja(loja);
//        usuario.setNome("Administrador");
//        usuario.setEmail(admin.email().toLowerCase());
//        usuario.setSenhaHash(senhas.encode(admin.senha()));
//        usuario.setPapel(Role.PLATAFORM_ADMIN);
//        usuarios.save(usuario);
//        log.info("ADMIN inicial criado: {}", usuario.getEmail());
//    }
//}
