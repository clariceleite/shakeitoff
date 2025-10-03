package shakeitoffcontrollers;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

import excecoes.*;
import shakeitoff.*;

public class DesafioCheckInController {
	private Map<String, Desafio> desafios;
	private Map<String, CheckIn> checkins;
	private Map<String, Map<String, Double>> rankings;
	private UsuarioController usuarioctrl;
	
	public DesafioCheckInController() {
		this.desafios = new HashMap<>();
		this.checkins = new HashMap<>();
		this.rankings = new HashMap<>();
	}
	public DesafioCheckInController(UsuarioController usuarioController) {
		this.desafios = new HashMap<>();
		this.checkins = new HashMap<>();
		this.rankings = new HashMap<>();
		this.usuarioctrl = usuarioController;
	}
	
	//MÉTODOS DESAFIO:
	public String criacaoDesafio(String idUsuario,  String senha, String nome, String titulo, String descricao, String inicio, String fim,
			int metaDiariaMin, String estrategiaPontuacao) {
		if(titulo == null|| titulo.isBlank() || descricao == null|| descricao.isBlank()) {
			throw new ShakeItOffException("Erro ao cadastrar desafio.");
		}
		estrategiaPontuacao = estrategiaPontuacao.toUpperCase();
		autenticarUsuario(idUsuario, senha);
        validarPeriodoDesafio(LocalDate.parse(inicio), LocalDate.parse(fim));
        validarEstrategiaPontuacao(estrategiaPontuacao);
		if (metaDiariaMin < 0) {
			throw new ShakeItOffException("Meta diária inválida:\nNão é aceita meta com valor negativo.");
		}
		String idDesafio = "DSF" + (desafios.size() + 1);
		desafios.put(idDesafio, new Desafio(idUsuario, nome, titulo, descricao, LocalDate.parse(inicio), LocalDate.parse(fim), metaDiariaMin, estrategiaPontuacao, idDesafio));
		return idDesafio;
	}

	public String ingressoNoDesafio(String idUsuario, String senha, String idDesafio) {
		autenticarUsuario(idUsuario, senha);
        validarDesafio(idDesafio);
        existeDesafio(idDesafio);
		if (desafios.get(idDesafio).existeUsuarioDesafio(idUsuario)) {
			return "Você já está participando do desafio!";
		}
		LocalDate hoje = LocalDate.now();
		if (!desafios.get(idDesafio).estaDentroPeriodoDesafio(hoje)) {
			return "Não foi possível entrar no desafio.";
		}
		desafios.get(idDesafio).setParticipantesDesafio(idUsuario);
		return "Você está participando!";
	}
	
	public String listarDesafiosCriados(String idUsuario, String senha) {
		autenticarUsuario(idUsuario, senha);
		List<Desafio> listaDesafios = ordenarDesafios();
		if (listaDesafios.isEmpty()) {
			return "Nenhum desafio cadastrado.";
		}
		String todosDesafios = "";
        for(int i = 0; i < listaDesafios.size(); i++) {
           todosDesafios += listaDesafios.get(i).toString() + "\nParticipantes: " + listaDesafios.get(i).quantParticipantes();
           if (i < listaDesafios.size() - 1) {
        	   todosDesafios += "\n";
           }
        }
        return todosDesafios;
	}
	
	public String listarDesafiosCriadosAtivos(String idUsuario, String senha) {
		autenticarUsuario(idUsuario, senha);
		List<Desafio> listaDesafiosAtivos = ordenarDesafios();
		String todosDesafiosAtivos = "";
		LocalDate hoje = LocalDate.now();
        for(int i = 0; i < listaDesafiosAtivos.size(); i++) {
        	Desafio desafio = listaDesafiosAtivos.get(i);
        	verificarTerminoDesafio(desafio);
        	if (desafio.estaDentroPeriodoDesafio(hoje) && !desafio.desafioFinalizado()) {
        		todosDesafiosAtivos += desafio.toString() + "\nParticipantes: " + desafio.quantParticipantes();
                if (i < listaDesafiosAtivos.size() - 1) {
              	  todosDesafiosAtivos += "\n";
                }
        	}
        }
        if (todosDesafiosAtivos.isBlank()) {
			return "Nenhum desafio ativo cadastrado.";
		}
        return todosDesafiosAtivos;
	}
	 	
	private void existeDesafio(String idDesafio) {
		if(!(desafios.containsKey(idDesafio))) {
			throw new ShakeItOffException("o desafio nao existe.");
		}
	}
	
	private List<Desafio> ordenarDesafios() {
		List<Desafio> desafiosOrdenados = new ArrayList<>();
		for (Desafio desafio : desafios.values()) {
	        desafiosOrdenados.add(desafio);
	    }
	    Collections.sort(desafiosOrdenados);
	    return desafiosOrdenados;
	}
	
	private String obterTituloDesafio(String idDesafio) {
        if (idDesafio == null || idDesafio.isBlank()) {
            throw new ShakeItOffException("ID do desafio nao pode ser nulo ou vazio.");
        }
        Desafio d = desafios.get(idDesafio);
        if (d == null) {
            throw new ShakeItOffException("Desafio nao encontrado.");
        }
        return d.getTitulo();
    }
	
	private boolean usuarioTemDesafio(String idUsuario) {
        if (idUsuario == null || idUsuario.isBlank()) {
            return false;
        }
        for (Desafio d : desafios.values()) {
            if (d.getParticipantesDesafio().contains(idUsuario)) {
                return true;
            }
        }
        return false;
    }
	
    private boolean usuarioInscritoNoDesafio(String idUsuario, String idDesafio) {
        if (idUsuario == null || idUsuario.isBlank() || idDesafio == null || idDesafio.isBlank()) {
            return false;
        }
        Desafio d = desafios.get(idDesafio);
        if (d== null) {
            return false;
        }
        return d.getParticipantesDesafio().contains(idUsuario);
    }
	
	// MÉTODOS CHECKIN:
	
	public String registrarCheckIn(String idUsuario, String senha, String nomeUser, String idDesafio, String dataHora, 
			String atividade, int duracaoMin, String intensidade, String calorias, String distancia) {
		autenticarUsuario(idUsuario, senha);
        validarDesafio(idDesafio);
        existeDesafio(idDesafio);
        if (!LocalDateTime.parse(dataHora).toLocalDate().equals(LocalDate.now())) {
            throw new ShakeItOffException("Check-in deve ser do dia de hoje.");
        }
		if (intensidade == null || intensidade.isBlank()) {
			intensidade = "";
		}
		else if (!(intensidade.equals("LEVE") || intensidade.equals("MODERADA") || intensidade.equals("ALTA"))) {
			throw new ShakeItOffException("Intensidade invalida.");
		}
		if (calorias == null || calorias.isBlank()) {
			calorias = "0";
		}
		else if (Integer.parseInt(calorias) < 0) {
			throw new ShakeItOffException("As calorias nao podem ser menor que 0");
		}
		if (distancia == null || distancia.isBlank()) {
            distancia = "0";
        }
		else if (Integer.parseInt(distancia) < 0) {
			throw new ShakeItOffException("A distancia nao podem ser menor que 0");
		}
		if (duracaoMin <= 0) {
			throw new ShakeItOffException("Duracao em minutos invalida.");
		}
		Desafio d = desafios.get(idDesafio);
        verificarTerminoDesafio(d);
        if (d.desafioFinalizado()) {
            throw new ShakeItOffException("Não é possível registrar check-in em desafio finalizado.");
        }
        if (!usuarioInscritoNoDesafio(idUsuario, idDesafio)) {
            throw new ShakeItOffException("Usuário não participa do desafio.");
        }
		if (!checkInDentroDoPeriodo(idDesafio, LocalDateTime.parse(dataHora))) {
            throw new ShakeItOffException("Check-in fora do período do desafio.");
        }
		String idCheckIn = "CHK" + (checkins.size() + 1);
		checkins.put(idCheckIn, new CheckIn(idCheckIn, idUsuario, nomeUser, idDesafio, dataHora, atividade, duracaoMin,
				intensidade, calorias, distancia));
		return idCheckIn;
	}
	
	
	public String listarCheckinsDoDesafio(String idUsuario, String senha, String idDesafio) {
		autenticarUsuario(idUsuario, senha);
        validarDesafio(idDesafio);
        existeDesafio(idDesafio);
        List<CheckIn> listaCheckIns = checkInsDoDesafio(idDesafio);
        if (listaCheckIns.isEmpty()) {
            return "Ainda não houve registro de check-in.";
        }
        Collections.sort(listaCheckIns);
		String checkInsDesafio = "";
		for (int i = 0; i < listaCheckIns.size(); i++) {
			checkInsDesafio += listaCheckIns.get(i).toString();
			if (i < listaCheckIns.size() - 1) {
				checkInsDesafio += "\n";
			}
		}
		return checkInsDesafio;
	}
	public String listarCheckInsDoUsuario(String idUsuario, String senha, String idUsuarioConsulta) {
		autenticarUsuario(idUsuario, senha);
        if (!usuarioTemDesafio(idUsuarioConsulta)) {
            return "Usuário não participa de nenhum desafio.";
        }
        List<CheckIn> chkU = checkInsDoUsuario(idUsuarioConsulta);
        if (chkU.isEmpty()) {
            return "Ainda não houve registro de check-in.";
        }
        String saida = "";
        for (int i = 0; i < chkU.size(); i++) {
            CheckIn checkIn = chkU.get(i);
            saida += checkIn.toString();
            saida += "\nDesafio: " + obterTituloDesafio(checkIn.getIdDesafio());
            if (i < chkU.size() - 1) {
                saida += "\n";
            }
        }
        return saida;
    }
	
	private boolean checkInDentroDoPeriodo(String idDesafio, LocalDateTime dataHora) {
		if (idDesafio == null || idDesafio.isBlank() || dataHora == null) {
            return false;
        }
        Desafio d = desafios.get(idDesafio);
        if (d == null) {
            return false;
        }
        LocalDate dataCheckIn = dataHora.toLocalDate();
        return !dataCheckIn.isBefore(d.getInicio()) && !dataCheckIn.isAfter(d.getFim());
    }
	
	private List<CheckIn> checkInsDoUsuario(String idUsuario) {
        List<CheckIn> listaCheckIns = new ArrayList<>();
        for (CheckIn c : checkins.values()) {
            if (c.getIdUsuario().equals(idUsuario)) {
                listaCheckIns.add(c);
            }
        }
        Collections.sort(listaCheckIns);
        return listaCheckIns;
    }
	
	private List<CheckIn> checkInsDoDesafio(String idDesafio) {
        List<CheckIn> listaCheckIns = new ArrayList<>();
        for (CheckIn c : checkins.values()) {
            if (c.getIdDesafio().equals(idDesafio)) {
                listaCheckIns.add(c);
            }
        }
        Collections.sort(listaCheckIns);
        return listaCheckIns;
    }
	
	// RANKING E RELATÓRIOS
	public String finalizarDesafio(String idUsuario, String senha, String idDesafio) {
		autenticarUsuario(idUsuario, senha);
        validarDesafio(idDesafio);
        existeDesafio(idDesafio);
        Desafio d = desafios.get(idDesafio);
        if (!d.getIdCriador().equals(idUsuario)) {
            return "Apenas o criador pode finalizar o desafio.";
        }
        LocalDate hoje = LocalDate.now();
        if (!d.estaDentroPeriodoDesafio(hoje)) {
            return "Não é possível finalizar o desafio nesse momento.";
        }
        d.setFinalizacao("FINALIZADO");
        return "Desafio finalizado.";
    }
	
	public String calcularRanking(String idUsuario, String senha, String idDesafio) {
		autenticarUsuario(idUsuario, senha);
        validarDesafio(idDesafio);
        existeDesafio(idDesafio);
        Desafio d = desafios.get(idDesafio);
        if (!usuarioInscritoNoDesafio(idUsuario, idDesafio)) {
            return "Deve participar do desafio para calcular ranking.";
        }
        verificarTerminoDesafio(d);
        if (d.desafioFinalizado() && rankings.containsKey(idDesafio)) {
            return "Ranking calculado.";
        }
        Map<String, Double> ranking = calcularPontos(idDesafio, d.getEstrategiaPontuacao());
        if (d.desafioFinalizado()) {
            rankings.put(idDesafio, ranking);
        }
        return "Ranking calculado.";
    }
	private Map<String, Double> calcularPontos(String idDesafio, String estrategia) {
        Map<String, Double> pontuacao = new HashMap<>();
        List<CheckIn> chkD = checkInsDoDesafio(idDesafio);
        Map<String, List<CheckIn>> chkU = new HashMap<>();
        
        for (CheckIn c : chkD) {
            String idUsuario = c.getIdUsuario();
            if (!chkU.containsKey(idUsuario)) {
                chkU.put(idUsuario, new ArrayList<>());
            }
            chkU.get(idUsuario).add(c);
        }
        for (String idUsuario : chkU.keySet()) {
            List<CheckIn> chkins = chkU.get(idUsuario);
            double p = 0;
            switch (estrategia.toUpperCase()) {
                case "TEMPO":
                    p = calcularTempo(chkins);
                    break;
                case "FREQUENCIA":
                    p = chkins.size();
                    break;
                case "DISTANCIA":
                    p = calcularDistancia(chkins);
                    break;
            }
            pontuacao.put(idUsuario, p);
        }
        return pontuacao;
    }
	private double calcularTempo(List<CheckIn> checkIns) {
		double total = 0;
        for (CheckIn checkIn : checkIns) {
        	double minutos = checkIn.getDuracaoMin();
            String intensidade = checkIn.getIntensidade();
            switch (intensidade.toUpperCase()) {
            	case "ALTA":
            		minutos *= 1.20;
            		break;
                case "MODERADA":
                    minutos *= 1.10;
                    break;
                case "LEVE":
                default:
                    break;
                }
                total += minutos;
            }
            return total;
    }
	private double calcularDistancia(List<CheckIn> checkIns) {
        double total = 0;
        for (CheckIn checkIn : checkIns) {
            String dstr = checkIn.getDistancia();
            if (dstr != null && !dstr.isBlank()) {
                try {
                    total += Double.parseDouble(dstr);
                } catch (NumberFormatException e) {
                }
            }
        }
        return total;
    }
	
	private Map<String, Double> temRanking(String idDesafio) {
        return rankings.get(idDesafio);
    }
	
	//VIZUALIZAR RANKING: 
	public String visualizarRankingDesafio(String idUsuario, String senha, String idDesafio, int topN) {
		autenticarUsuario(idUsuario, senha);
	    validarDesafio(idDesafio);
	    existeDesafio(idDesafio);
	    Map<String, Double> usersRankingsDesafio = temRanking(idDesafio);
	    if (usersRankingsDesafio == null) {
	    	calcularRanking(idUsuario, senha, idDesafio);
	    	usersRankingsDesafio = temRanking(idDesafio);
	    }
	    if (!usuarioInscritoNoDesafio(idUsuario, idDesafio)) {
            return "Você deve estar participando do desafio para vizualizar ranking.";
        }
	    if (!rankings.containsKey(idDesafio)) {
	    	calcularRanking(idUsuario, senha, idDesafio);
	    }
	    
	    List<String> rkgn = ordenaRanking(usersRankingsDesafio, checkInsDoDesafio(idDesafio));
	    
	    int chegouLimite = 0;
	    String representacaoRankings = desafios.get(idDesafio).getTitulo();
	    for (int i = 0; i < rkgn.size(); i++) {
	    	if (chegouLimite == topN) {
	    		break;
	    	}
	    	Usuario user = usuarioctrl.encontrarUsuario(rkgn.get(i));
	    	representacaoRankings += "| #" + (i+1) + " " + user.getIdUsuario() + " " + user.getNome() + " - " + usersRankingsDesafio.get(rkgn.get(i))
	    	+ " pts";
	    	chegouLimite++;
	    }
		return representacaoRankings;
	}
	
	private List<String> ordenaRanking(Map<String, Double> usersRankingDesafio, List<CheckIn> checkInsDoDesafio) {
		 List<String> rankingOrdenado =  new ArrayList<>(usersRankingDesafio.keySet());
		 Collections.sort(rankingOrdenado, new Comparator<String>() {
			    @Override
			    public int compare(String user1, String user2) {
			    	int comparacaoPontuacao = Double.compare(usersRankingDesafio.get(user2), usersRankingDesafio.get(user1));
			    	if (comparacaoPontuacao != 0) {
			    		return comparacaoPontuacao;
			    	}

			    	List<CheckIn> checkInsUser1 = checkInsDoDesafio(user1);
					List<CheckIn> checkInsUser2 = checkInsDoDesafio(user2);

					int numCheckins1 = checkInsUser1.size();
					int numCheckins2 = checkInsUser2.size();

					int comparacaoCheckin = Integer.compare(numCheckins2, numCheckins1);
					if (comparacaoCheckin != 0) {
						return comparacaoCheckin;
					}
					if (numCheckins1 == 0 && numCheckins2 == 0) {
						return 0;
					}
					if (numCheckins1 == 0) {
						return 1;
					}
					if (numCheckins2 == 0) {
						return -1;
					}

					LocalDateTime chkMaisAntigo1 = checkInsUser1.get(0).getDataHora();
					LocalDateTime chkMaisAntigo2 = checkInsUser2.get(0).getDataHora();
					return chkMaisAntigo1.compareTo(chkMaisAntigo2);
			    }
		 });

		    return rankingOrdenado;
		}
	
	//Gerar relatorios de atividade:
	public String gerarRelatorioAtividades(String idUsuario, String senha, LocalDate inicio, LocalDate fim) {
		autenticarUsuario(idUsuario, senha);
		
		if(fim.isBefore(inicio)) {
		    throw new ShakeItOffException("A data de fim da atividade não pode anteceder a de início.");
		}
		if(ChronoUnit.DAYS.between(inicio, fim) > 90) {
		    throw new ShakeItOffException("O período máximo para geração de relatórios é de 90 dias.");
		}
		
		List<CheckIn> checkInsUser = new ArrayList<>();
		for (CheckIn checkIn : checkInsDoUsuario(idUsuario)) {
			if (usuarioInscritoNoDesafio(idUsuario, checkIn.getIdDesafio())) {
				 LocalDate dataCheckIn = checkIn.getDataHora().toLocalDate();
			     if (!dataCheckIn.isBefore(inicio) && !dataCheckIn.isAfter(fim)) {
			    	 checkInsUser.add(checkIn);
			     }
			}
		}
		
		List<CheckIn> checkInsUserOrdenados = ordenaCheckIns(checkInsUser);
		String representacaoRelatorioAtv = "Atividades de " + usuarioctrl.encontrarUsuario(idUsuario).getNome() + " (" + inicio + " a " + fim + ")";
		
		for (CheckIn c: checkInsUserOrdenados) {
			String tituloDesafio = desafios.get(c.getIdDesafio()).getTitulo();
			representacaoRelatorioAtv += "| " + c.getDataHora().toLocalDate() + " " + tituloDesafio + " " + c.getIdCheckIn()
			+ " " + c.getAtividade() + " " + c.getDuracaoMin() + " " + c.getIntensidade();
		}
		
		return representacaoRelatorioAtv;
	}
	
	private List<CheckIn> ordenaCheckIns(List<CheckIn> checkInsUser) {
		List<CheckIn> checkInsUserOrdenados = new ArrayList<>(checkInsUser);
		Collections.sort(checkInsUserOrdenados, new Comparator<CheckIn>() {
		    @Override
		    public int compare(CheckIn chekin1, CheckIn checkin2) {
		    	  String titulo1 = desafios.get(chekin1.getIdDesafio()).getTitulo();
		          String titulo2 = desafios.get(checkin2.getIdDesafio()).getTitulo();
		          int comparaTitulo = titulo1.compareTo(titulo2);
		          if(comparaTitulo != 0) {
		        	  return comparaTitulo;
		          }
		          return chekin1.getDataHora().compareTo(checkin2.getDataHora());
		    }
		});
		return checkInsUserOrdenados;
}
	
	// INTERAÇÕES SOCIAIS	
	public void curtirCheckIn(String idUsuario, String senha, String idDesafio, String idCheckIn) {
		autenticarUsuario(idUsuario, senha);
		validarDesafio(idDesafio);
		existeDesafio(idDesafio);
		if (idCheckIn == null || idCheckIn.isBlank()) {
			throw new ShakeItOffException("ID do CheckIn nao pode ser nulo ou vazio.");
		}
		if (checkins.get(idCheckIn) == null) {
		    throw new ShakeItOffException("Checkin inexistente!");
		}
		if (!usuarioInscritoNoDesafio(idUsuario, idDesafio)) {
			throw new ShakeItOffException("Deve participar do desafio para curtir check in dele.");
		}
		if (!checkins.get(idCheckIn).adicionarCurtida(idUsuario)) {
		    throw new ShakeItOffException("Este usuário já curtiu este check-in.");
		}
	}
	

	public String adicionarComentario(String idUsuario, String senha, String idDesafio, String idCheckin, String nomeUser, String comentario) {
		autenticarUsuario(idUsuario, senha);
		validarDesafio(idDesafio);
		existeDesafio(idDesafio);
		if (idCheckin == null || idCheckin.isBlank()) {
			throw new ShakeItOffException("ID do CheckIn nao pode ser nulo ou vazio.");
		}
		if (checkins.get(idCheckin) == null) {
		    throw new ShakeItOffException("Checkin inexistente!");
		}
		if (!usuarioInscritoNoDesafio(idUsuario, idDesafio)) {
			return "Deve participar do desafio para comentar check in dele.";
		}
		if (comentario == null || comentario.isBlank()) {
			throw new ShakeItOffException("Comentário não pode ser vazio.");
		}
		checkins.get(idCheckin).adicionarComentario(idUsuario, nomeUser, comentario);
		return "Comentario adicionado.";
	}
	private void autenticarUsuario(String idUsuario, String senha) {
        if (!usuarioctrl.autenticadorUsuario(idUsuario, senha)) {
            throw new ShakeItOffException("Falha na autenticacao.");
        }
    }
    private void validarPeriodoDesafio(LocalDate inicio, LocalDate fim) {
        if (fim.isBefore(inicio) || fim.isEqual(inicio)) {
            throw new ShakeItOffException("Data de término de desafio inválida:\nNão é aceita data de término que anteceda a de início.");
        }
    }
    private void validarDesafio(String idDesafio) {
        if (idDesafio == null || idDesafio.isBlank()) {
            throw new ShakeItOffException("O id do desafio nao pode ser vazio.");
        }
    }
    private void verificarTerminoDesafio(Desafio desafio) {
        LocalDate hoje = LocalDate.now();
        if (hoje.isAfter(desafio.getFim()) && !desafio.desafioFinalizado()) {
            desafio.setFinalizacao("FINALIZADO");
        }
    }
    private void validarEstrategiaPontuacao(String estrategia) {
        estrategia = estrategia.toUpperCase();
        if (!estrategia.equals("FREQUENCIA") && !estrategia.equals("DISTANCIA") && !estrategia.equals("TEMPO")) {
            throw new ShakeItOffException("Estratégia de pontuação inválida:\nEscolha entre Frequência, Distância ou tempo.");
        }
    }
}
