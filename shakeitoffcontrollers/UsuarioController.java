package shakeitoffcontrollers;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import excecoes.*;
import shakeitoff.*;;

public class UsuarioController {
	private Map<String, Usuario> usuarios;
	
	public UsuarioController() {
		usuarios = new HashMap<>();
	}
	
	public String cadastrarUsuario(String nome, String email, String bio, String senha) {
		if(nome.isBlank() || email.isBlank() || bio.isBlank() || senha.isBlank()) {
			throw new ShakeItOffException("Erro ao cadastrar usuário.");
		}
		if(existeEmail(email)) return  "Email já cadastrado.";
		if(senha.length() < 6) throw new ShakeItOffException("Não é possível registrar senha menor que 6 caracteres.");
		String idUsuario = "USR"+ (usuarios.size()+1);
		Usuario u = new Usuario(idUsuario, nome, email, bio, senha);
		usuarios.put(idUsuario, u);
		return idUsuario;
	}
	
	
	public String editarUsuario(String idUsuario, String senha, String novaSenha, String novoNome, String novoEmail, String novabio) {
		if(!autenticadorUsuario(idUsuario, senha)) {
			throw new ShakeItOffException("Erro de autenticação de usuário.");
		}if(novaSenha != null && !novaSenha.isBlank()) {
			if(novaSenha.length() < 6) throw new ShakeItOffException("Não é possível registrar senha menor que 6 caracteres.");
			usuarios.get(idUsuario).setSenha(novaSenha);;
		}
		if(novoNome != null && !novoNome.isBlank()) {
			usuarios.get(idUsuario).setNome(novoNome);
		}
		if(novoEmail != null && !novoEmail.isBlank()) {
			if(verificarEmailDoUsuario(novoEmail, idUsuario)) {
                return "Não foi possível atualizar o perfil: email já cadastrado.";
            }
			usuarios.get(idUsuario).setEmail(novoEmail);
		}
		if(novabio != null && !novabio.isBlank()) {
			usuarios.get(idUsuario).setBio(novabio);
		}
		return "Perfil atualizado";
	}
	
	public String listarUsuarios(String idUsuario, String senha) {
		if(!autenticadorUsuario(idUsuario, senha)) {
			throw new ShakeItOffException("Erro de autenticação de usuário.");
		}
		List<Usuario> listaUsuarios = ordenarListaUsuarios();
		String saida = "";
        for(int i = 0; i < listaUsuarios.size(); i++) {
            saida += (listaUsuarios.get(i).toString());
            if(i < listaUsuarios.size() - 1) {
                saida += "\n";
            }
        }
        return saida;
	}
	
	private List<Usuario> ordenarListaUsuarios() {
		List<Usuario> listaOrdenada = new ArrayList<>();
		for (Usuario usuario : usuarios.values()) {
	        listaOrdenada.add(usuario);
	    }
	    Collections.sort(listaOrdenada);
	    return listaOrdenada;
	}
	
	private boolean verificarEmailDoUsuario(String email, String idUsuario) {
		for (Usuario u : usuarios.values()) {
            if (!u.getIdUsuario().equals(idUsuario) && u.getEmail().equals(email)) {
                return true;
            }
        }
        return false;
	}
	
	private boolean existeEmail(String email) {
		for(Usuario emails : usuarios.values()) {
			if(email.equals(emails.getEmail())) return true;
		}
		return false;
	}
	
	public boolean autenticadorUsuario(String idUsuario, String senha) {
		if (idUsuario == null || idUsuario.isBlank() || senha == null || senha.isBlank()) {
            return false;
        }
		Usuario u = usuarios.get(idUsuario);
        return u != null && u.getSenha().equals(senha);
	}
	
	public boolean existeIdUsuario(String idUsuario) {
		if (idUsuario == null || idUsuario.isBlank()) {
	            return false;
	    }
		return usuarios.containsKey(idUsuario);
	}
	
	public Usuario encontrarUsuario(String idUsuario) {
		return usuarios.get(idUsuario);
	}
	
	public String obterNomeUsuario(String idUsuario) {
        if (idUsuario == null || idUsuario.isBlank()) {
            throw new ShakeItOffException("ID do usuario nao pode ser nulo ou vazio.");
        }
        Usuario u = usuarios.get(idUsuario);
        if (u == null) {
            throw new ShakeItOffException("Usuario nao encontrado.");
        }
        return u.getNome();
    }
}