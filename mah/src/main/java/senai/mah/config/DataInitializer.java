package senai.mah.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import senai.mah.entity.ArteProduto;
import senai.mah.entity.Produto;
import senai.mah.entity.User;
import senai.mah.repository.ProdutoRepository;
import senai.mah.repository.UserRepository;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class DataInitializer implements ApplicationRunner {
	private final UserRepository users;
	private final ProdutoRepository produtos;
	private final PasswordEncoder passwordEncoder;
	private final String username;
	private final String password;

	public DataInitializer(UserRepository users, ProdutoRepository produtos, PasswordEncoder passwordEncoder,
			@Value("${app.admin.username}") String username, @Value("${app.admin.password}") String password) {
		this.users = users; this.produtos = produtos; this.passwordEncoder = passwordEncoder;
		this.username = username; this.password = password;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (username == null || username.isBlank() || password == null || password.length() < 12 ||
			password.getBytes(StandardCharsets.UTF_8).length > 72)
			throw new IllegalStateException("Configure ADMIN_USERNAME e ADMIN_PASSWORD (12 a 72 bytes)");
		if (!users.existsByUsernameIgnoreCase(username.trim()))
			users.save(new User(username.trim(), passwordEncoder.encode(password), "ROLE_ADMIN"));
		if (produtos.count() == 0) produtos.saveAll(produtosIniciais());
	}

	private List<Produto> produtosIniciais() {
		return List.of(
			produto("Cartão de visita", "Sua marca apresentada com personalidade em cada detalhe.", "10 a 20 dias úteis", "39.90", "Cartão de visita..png", "Cartões de visita personalizados Mah de Papel em azul e preto", ArteProduto.CARTOES),
			produto("Caneca personalizada", "Um toque de personalidade para cada pausa do dia.", "7 a 12 dias úteis", "45.90", "Caneca personalizada..png", "Caneca azul personalizada com ilustração e logo Mah de Papel", ArteProduto.CANECA),
			produto("Caderno personalizado", "Para suas ideias, histórias e planos terem um lugar só seu.", "10 a 15 dias úteis", "59.90", "Caderno personalizado..png", "Caderno espiral azul personalizado com ilustração na capa", ArteProduto.CADERNO),
			produto("Adesivos personalizados", "Pequenos detalhes que deixam presentes e embalagens ainda mais especiais.", "7 a 12 dias úteis", "29.90", "Adesivos personalizados..png", "Três adesivos personalizados com personagens e logo Mah de Papel", ArteProduto.MEMORIAS),
			produto("Embalagem personalizada", "Um toque autoral para encantar antes mesmo de abrir o presente.", "10 a 20 dias úteis", "49.90", "Embalagem personalizada..png", "Caixa de embalagem azul personalizada com logo Mah de Papel", ArteProduto.CARTOES),
			produto("Tag personalizada", "Um acabamento cheio de carinho para acompanhar cada criação.", "7 a 12 dias úteis", "24.90", "Tag personalizada..png", "Recortes personalizados Mah de Papel como referência visual para tags", ArteProduto.CADERNO)
		);
	}

	private Produto produto(String nome, String descricao, String prazo, String preco, String arquivo, String alt, ArteProduto arte) {
		String imagem = "assets/" + URLEncoder.encode(arquivo, StandardCharsets.UTF_8).replace("+", "%20");
		return new Produto(nome, descricao, prazo, new BigDecimal(preco), imagem, alt, arte);
	}
}
