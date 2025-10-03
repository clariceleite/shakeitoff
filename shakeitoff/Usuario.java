package shakeitoff;

import java.util.Objects;

public class Usuario implements Comparable<Usuario>{
	private String nome;
	private String email;
	private String bio;
	private String senha;
	private String idUsuario;
	
	public Usuario(String idUsuario,String nome, String email, String bio, String senha){
		this.nome = nome;
		this.email = email;
		this.bio = bio;
		this.senha = senha;
		this.idUsuario = idUsuario;
	}
	
	public void setNome(String nome) {
		this.nome = nome;
	}
	public String getNome() {
		return nome;
	}
	public void setBio(String bio) {
		this.bio = bio;
	}
	public void setSenha(String senha) {
		this.senha = senha;
	}
	public String getSenha() {
		return senha;
	}
	public String getIdUsuario() {
		return idUsuario;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	
	@Override
	public int hashCode() {
		return Objects.hash(senha);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Usuario other = (Usuario) obj;
		return Objects.equals(senha, other.senha);
	}
	
	@Override
	public String toString() {
		return "[" + idUsuario + "] " + nome + "(" + email + ") " + bio;
	}
	@Override
    public int compareTo(Usuario o) {
        return this.nome.compareTo(o.nome);
    }
	
}