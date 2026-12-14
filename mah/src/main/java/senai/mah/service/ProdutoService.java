package senai.mah.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import senai.mah.dto.ProdutoRequestDTO;
import senai.mah.dto.ProdutoResponseDTO;
import senai.mah.entity.Produto;
import senai.mah.exception.DuplicateProductException;
import senai.mah.exception.ResourceNotFoundException;
import senai.mah.repository.ProdutoRepository;
import java.util.List;

@Service
public class ProdutoService {
	private final ProdutoRepository repository;
	public ProdutoService(ProdutoRepository repository) { this.repository = repository; }

	@Transactional(readOnly = true)
	public List<ProdutoResponseDTO> listar() { return repository.findAllByOrderByNomeAsc().stream().map(ProdutoResponseDTO::from).toList(); }

	@Transactional(readOnly = true)
	public ProdutoResponseDTO buscar(Long id) {
		return ProdutoResponseDTO.from(repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado")));
	}

	@Transactional
	public ProdutoResponseDTO criar(ProdutoRequestDTO request) {
		validarNomeUnico(request.nome(), null);
		Produto produto = new Produto(request.nome(), request.descricao(), request.prazo(), request.preco(), request.imagem(), request.alt(), request.arte());
		return ProdutoResponseDTO.from(repository.save(produto));
	}

	@Transactional
	public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO request) {
		Produto produto = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado"));
		validarNomeUnico(request.nome(), id);
		produto.atualizar(request.nome(), request.descricao(), request.prazo(), request.preco(), request.imagem(), request.alt(), request.arte());
		return ProdutoResponseDTO.from(repository.save(produto));
	}

	@Transactional
	public void excluir(Long id) {
		Produto produto = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado"));
		repository.delete(produto);
	}

	private void validarNomeUnico(String nome, Long id) {
		String normalizado = Produto.normalizarNome(nome);
		boolean existe = id == null ? repository.existsByNomeNormalizado(normalizado)
			: repository.existsByNomeNormalizadoAndIdNot(normalizado, id);
		if (existe) throw new DuplicateProductException("Já existe um produto com esse nome");
	}
}
