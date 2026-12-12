package bean.eredua;

import java.io.Serializable;

import dataAccess.HibernateDataAccess;
import eredua.domeinua.Erabiltzailea;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("loginBean")
@SessionScoped
public class LoginBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private String email;
	private String password;
	private Erabiltzailea erabiltzailea;

	private HibernateDataAccess hibernateDA = new HibernateDataAccess();

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Erabiltzailea getErabiltzailea() {
		return erabiltzailea;
	}

	public String sartu() {
		FacesContext context = FacesContext.getCurrentInstance();

		try {
			String garbiEmail = (email != null) ? email.trim() : null;
			Erabiltzailea u = hibernateDA.login(garbiEmail, password);

			if (u != null) {
				this.erabiltzailea = u;
				this.email = u.getEmail();
				System.out.println("Saioa hasita Hibernate/MariaDB erabiltzailearekin: " + u.getEmail());
				return "ok";
			} else {
				context.addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR,
								"Posta elektronikoa edo pasahitza ez dira zuzenak.", null));
				return "error";
			}
		} catch (Exception e) {
			e.printStackTrace();
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"Errorea saioa hastean: " + e.getMessage(), null));
			return "error";
		}
	}

	public String irten() {
		this.erabiltzailea = null;
		this.email = null;
		this.password = null;
		FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
		return "/Hasiera.xhtml?faces-redirect=true";
	}
}