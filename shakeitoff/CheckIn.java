package shakeitoff;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CheckIn implements Comparable<CheckIn> {
	private String idCheckIn;
	private String idUsuario;
	private String nomeUser;
	private String idDesafio;
	private LocalDateTime dataHora;
	private String atividade;
	private int duracaoMin;
	private String intensidade;
	private String calorias;
	private String distancia;
	private Set<String> usuariosCurtiram;
	private List<String> comentarios;
	
	public CheckIn(String idCheckIn, String idUsuario, String nomeUser, String idDesafio, String dataHora, 
			String atividade, int duracaoMin, String intensidade, String calorias, String distancia) {
		this.idCheckIn = idCheckIn;
		this.idUsuario = idUsuario;
		this.nomeUser = nomeUser;
		this.idDesafio = idDesafio;
		this.dataHora = LocalDateTime.now();
		this.atividade = atividade;
		this.duracaoMin = duracaoMin;
		this.intensidade = intensidade;
		this.calorias = calorias;
		this.distancia = distancia;
		this.usuariosCurtiram = new HashSet<>();
		this.comentarios = new ArrayList<>();
	}
	
	public boolean adicionarComentario(String idUsuario, String nomeUsuario, String comentario) {
		return comentarios.add("- " + idUsuario + " " + nomeUsuario + ": " + comentario);
	}
	
    public boolean adicionarCurtida(String idUsuario) {
        return this.usuariosCurtiram.add(idUsuario);
    }
    
    public int getNumeroDeCurtidas() {
        return this.usuariosCurtiram.size();
    }
    
    public String getNomeUser() {
    	return this.nomeUser;
    }
    
    public String getAtividade() {
    	return this.atividade;
    }
    

	public String getIdCheckIn() {
		return idCheckIn;
	}
	
	public String getIdDesafio() {
		return idDesafio;
	}
	
	public String getIdUsuario() {
		return idUsuario;
	}
	
	public LocalDateTime getDataHora() {
		return dataHora;
	}
	
	public int getDuracaoMin() {
		return duracaoMin;
	}

	public String getDistancia(){
		return distancia;
	}
	
	public String getIntensidade() {
		return intensidade;
	}

	@Override
	public int compareTo(CheckIn outro) {
		return this.dataHora.compareTo(outro.dataHora);
	}

	@Override
	public String toString() {
		String comentario = "";
		for (int i = 0; i < comentarios.size(); i ++) {
			comentario += comentarios.get(i) + "\n";
		}
		return "[" + idCheckIn + "]" + " " + dataHora + " - " + idUsuario + " " + nomeUser + " - " + atividade 
		+ " - " + duracaoMin + "min - INTENSIDADE: " + intensidade + " - " + calorias + "kcal - " + distancia + "km\n" 
				+ "likes: " + usuariosCurtiram.size() + "\nComentários: \n" + comentario;
	}
}
