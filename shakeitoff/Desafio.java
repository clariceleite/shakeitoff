package shakeitoff;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class Desafio implements Comparable<Desafio> {
	private Set<String> participantesDesafio;
	private String idCriador;
	private String nomeCriador;
	private String titulo;
	private String descricao;
	private LocalDate inicio;
	private LocalDate fim;
	private int metaDiariaMin;
	private String estrategiaPontuacao;
	private String idDesafio;
	private String finalizacao;

	public Desafio(String idUsuario, String nome, String titulo, String descricao, LocalDate inicio, LocalDate fim,
			int metaDiariaMin, String estrategiaPontuacao, String idDesafio) {
		this.participantesDesafio = new HashSet<> ();
		participantesDesafio.add(idUsuario);
		this.idCriador = idUsuario;
		this.nomeCriador = nome;
		this.titulo = titulo;
		this.descricao = descricao;
		this.inicio = inicio;
		this.metaDiariaMin = metaDiariaMin;
		this.fim = fim;
		this.estrategiaPontuacao = estrategiaPontuacao;
		this.idDesafio = idDesafio;
		this.finalizacao = "";
	}
	
	public boolean estaDentroPeriodoDesafio(LocalDate hoje) {
		return !hoje.isBefore(inicio) && !hoje.isAfter(fim);
	}
	public boolean existeUsuarioDesafio(String idUsuario) {
		return participantesDesafio.contains(idUsuario);
	}
	public Set<String> getParticipantesDesafio(){
		return participantesDesafio;
	}
	public int quantParticipantes() {
		return participantesDesafio.size();
	}
	public String getEstrategiaPontuacao() {
		return estrategiaPontuacao;
	}
	
	public void setParticipantesDesafio(String idUsuario) {
		participantesDesafio.add(idUsuario);
	}
	public void setFinalizacao(String finalizacao) {
		this.finalizacao = finalizacao.toUpperCase();
	}
	
	public boolean desafioFinalizado() {
		return finalizacao.equals("FINALIZADO");
	}
	
	public String getIdCriador() {
		return idCriador;
	}
	
	public String getIdDesafio() {
		return idDesafio;
	}
	public String getTitulo() {
		return titulo;
	}
	public LocalDate getInicio() {
		return inicio;
	}
	public LocalDate getFim() {
		return fim;
	}

	@Override
	public int compareTo(Desafio outro) {
		return this.idDesafio.compareTo(outro.getIdDesafio());
	}

	@Override
	public String toString() {
		String representacaoDesafio = "";
		if (desafioFinalizado()) {
			representacaoDesafio += "[FINALIZADO]";
		}
		representacaoDesafio += "[" + idDesafio + "] " + titulo + " (" + inicio + " a " + fim + "), criado por: "
				+ nomeCriador + "\n" + descricao + "\nMeta diária mínima: " 
				+ metaDiariaMin + "min; Pontuação por: " + estrategiaPontuacao;	
		return representacaoDesafio;
	}	
}