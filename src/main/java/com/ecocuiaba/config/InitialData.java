package com.ecocuiaba.config;

import com.ecocuiaba.category.entity.Category;
import com.ecocuiaba.category.repository.CategoryRepository;
import com.ecocuiaba.user.entity.Role;
import com.ecocuiaba.user.entity.User;
import com.ecocuiaba.user.repository.RoleRepository;
import com.ecocuiaba.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.Set;

@Component
public class InitialData implements ApplicationRunner {
    private final RoleRepository roles;
    private final CategoryRepository categories;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    @Value("${RECICLATEC_ADMIN_EMAIL:}") private String adminEmail;
    @Value("${RECICLATEC_ADMIN_PASSWORD:}") private String adminPassword;
    public InitialData(RoleRepository roles, CategoryRepository categories, UserRepository users, PasswordEncoder encoder) {
        this.roles=roles; this.categories=categories; this.users=users; this.encoder=encoder;
    }
    @Override @Transactional
    public void run(ApplicationArguments args) {
        for (String name : new String[]{"ROLE_CITIZEN","ROLE_COMPANY","ROLE_ADMIN"})
            if (roles.findByName(name).isEmpty()) roles.save(Role.builder().name(name).build());
        String[][] data={{"SMARTPHONE","Smartphones e celulares"},{"COMPUTER","Computadores e notebooks"},{"BATTERY","Baterias e pilhas"},{"TV","Televisores e monitores"},{"WHITE_GOODS","Linha branca"},{"AUDIO_VIDEO","Áudio e vídeo"},{"NETWORK","Rede e telecomunicações"},{"OTHER","Outros eletroeletrônicos"}};
        for (String[] item : data) if (categories.findByCode(item[0]).isEmpty())
            categories.save(Category.builder().code(item[0]).name(item[1]).build());
        if (!adminEmail.isBlank() || !adminPassword.isBlank()) {
            if (adminEmail.isBlank() || adminPassword.length()<12) throw new IllegalStateException("Configure o e-mail e uma senha administrativa de pelo menos 12 caracteres.");
            if (!users.existsByEmail(adminEmail)) users.save(User.builder().email(adminEmail).fullName("Administrador").enabled(true)
                .passwordHash(encoder.encode(adminPassword)).roles(new HashSet<>(Set.of(roles.findByName("ROLE_ADMIN").orElseThrow()))).build());
        }
    }
}
