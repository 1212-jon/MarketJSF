package eredua.domeinua;

import java.io.Serializable;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Erabiltzailea implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	private String email;
	private String izena;
	private String pasahitza;

	public Erabiltzailea() {
	}

	public Erabiltzailea(String email, String izena, String pasahitza) {
		this.email = email;
		this.izena = izena;
		this.pasahitza = pasahitza;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getIzena() {
		return izena;
	}

	public void setIzena(String izena) {
		this.izena = izena;
	}

	public String getPasahitza() {
		return pasahitza;
	}

	public void setPasahitza(String pasahitza) {
		this.pasahitza = pasahitza;
	}
}