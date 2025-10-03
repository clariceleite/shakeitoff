package shakeitoffcontrollers;
import java.time.LocalDate;

public class ShakeItOffFacade {
	private UsuarioController usuario;
	private DesafioCheckInController desafiochk;
	
	public ShakeItOffFacade(){
		this.usuario = new UsuarioController();
		this.desafiochk = new DesafioCheckInController(usuario);
	}
	
	// Gestão de Usuário
	public String registrarUsuario(String nome, String email, String bio, String senha) {
		return usuario.cadastrarUsuario(nome, email, bio, senha);
	}
	public String editarPerfil(String idUsuario, String senha, String novaSenha, String novoNome, String novoEmail, String novabio) {
		return usuario.editarUsuario(idUsuario, senha, novaSenha, novoNome, novoEmail, novabio);
	}
	public String listarUsuarios(String idUsuario, String senha) {
		return usuario.listarUsuarios(idUsuario, senha);
	}
	
	
	
	// Gestão de Desafios
	public String criarDesafio(String idUsuario, String senha, String titulo, String descricao, 
	String inicio, String fim, int metaDiariaMin,String estrategiaPontuacao) {
		return desafiochk.criacaoDesafio(idUsuario, senha, usuario.obterNomeUsuario(idUsuario), titulo, descricao, inicio, 
				fim, metaDiariaMin, estrategiaPontuacao);
	}
	public String ingressarNoDesafio(String idUsuario,String senha, String idDesafio) {
		return desafiochk.ingressoNoDesafio(idUsuario, senha, idDesafio);
	}
	public String listarDesafios(String idUsuario, String senha) {
		return desafiochk.listarDesafiosCriados(idUsuario, senha);
	}
	public String listarDesafiosAtivos(String idUsuario, String senha) {
		return desafiochk.listarDesafiosCriadosAtivos(idUsuario, senha);
	}

	
	
	// Registro de Check-ins
	public String registrarCheckin(String idUsuario, String senha,String idDesafio, String dataHora, 
	String atividade, int duracaoMin, String intensidade, String calorias, String distancia) {
		return desafiochk.registrarCheckIn(idUsuario, senha, dataHora, idDesafio, dataHora, atividade, duracaoMin, 
				intensidade, calorias, distancia);
	}
	public String listarCheckinsDoDesafio(String idUsuario, String senha, String idDesafio) {
		return desafiochk.listarCheckinsDoDesafio(idUsuario, senha, idDesafio);
	}
	public String listarCheckinsDoUsuario(String idUsuario, String senha, String idUsuarioList) {
		return desafiochk.listarCheckInsDoUsuario(idUsuario, senha, idUsuarioList);
	}
	
	
	
	
	// Ranking e Relatórios
	public String finalizarDesafio(String idUsuario, String senha, String idDesafio) {
		return desafiochk.finalizarDesafio(idUsuario, senha, idDesafio);
	}
	public String calcularRankingDesafio(String idUsuario, String senha, String idDesafio) {
		return desafiochk.calcularRanking(idUsuario, senha, idDesafio);
	}
	public String visualizarRankingDesafio(String idUsuario, String senha, String idDesafio, int topN) {
		return desafiochk.visualizarRankingDesafio(idUsuario, senha, idDesafio, topN);
	}
	public String gerarRelatorioAtividades(String idUsuario, String senha, LocalDate inicio, LocalDate fim) {
		return desafiochk.gerarRelatorioAtividades(idUsuario, senha, inicio, fim);
	}

	
	
	// Interações Sociais
	public void curtirCheckin(String idUsuario, String senha, String idDesafio, String idCheckin) {
		desafiochk.curtirCheckIn(idUsuario, senha, idDesafio, idCheckin);
	}
	public String comentarCheckin(String idUsuario, String senha, String idDesafio, String idCheckin, String comentario) {
		 return desafiochk.adicionarComentario(idUsuario, senha, idDesafio, idCheckin, usuario.obterNomeUsuario(idUsuario), comentario);
	}
}

