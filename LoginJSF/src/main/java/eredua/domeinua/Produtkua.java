package eredua.domeinua;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

@Entity
public class Produtkua implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String titulua;
	private String deskribapena;
	private int egoera;
	private float prezioa;

	@Temporal(TemporalType.DATE)
	private Date argitaratzeData;

	private String irudia;

	@ManyToOne
	private Erabiltzailea saltzailea;

	public Produtkua() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitulua() {
		return titulua;
	}

	public void setTitulua(String titulua) {
		this.titulua = titulua;
	}

	public String getDeskribapena() {
		return deskribapena;
	}

	public void setDeskribapena(String deskribapena) {
		this.deskribapena = deskribapena;
	}

	public int getEgoera() {
		return egoera;
	}

	public void setEgoera(int egoera) {
		this.egoera = egoera;
	}

	public float getPrezioa() {
		return prezioa;
	}

	public void setPrezioa(float prezioa) {
		this.prezioa = prezioa;
	}

	public Date getArgitaratzeData() {
		return argitaratzeData;
	}

	public void setArgitaratzeData(Date argitaratzeData) {
		this.argitaratzeData = argitaratzeData;
	}

	public String getIrudia() {
		return irudia;
	}

	public void setIrudia(String irudia) {
		this.irudia = irudia;
	}

	public Erabiltzailea getSaltzailea() {
		return saltzailea;
	}

	public void setSaltzailea(Erabiltzailea saltzailea) {
		this.saltzailea = saltzailea;
	}
}