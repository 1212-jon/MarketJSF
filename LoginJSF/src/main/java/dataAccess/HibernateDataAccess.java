package dataAccess;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import eredua.JPAUtil;
import eredua.domeinua.Erabiltzailea;
import eredua.domeinua.Produtkua;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

public class HibernateDataAccess {

	public HibernateDataAccess() {
	}

	public Erabiltzailea login(String email, String pasahitza) {
		if (email == null || pasahitza == null) {
			return null;
		}
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			TypedQuery<Erabiltzailea> q = em.createQuery(
					"SELECT u FROM Erabiltzailea u WHERE u.email = :email AND u.pasahitza = :pasahitza",
					Erabiltzailea.class);
			q.setParameter("email", email);
			q.setParameter("pasahitza", pasahitza);
			Erabiltzailea u = q.getSingleResult();
			em.getTransaction().commit();
			return u;
		} catch (NoResultException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			return null;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			e.printStackTrace();
			return null;
		} finally {
			if (em.isOpen()) {
				em.close();
			}
		}
	}

	public Erabiltzailea register(String email, String izena, String pasahitza) {
		if (email == null || izena == null || pasahitza == null
				|| email.trim().isEmpty() || izena.trim().isEmpty() || pasahitza.trim().isEmpty()) {
			return null;
		}
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Erabiltzailea existing = em.find(Erabiltzailea.class, email);
			if (existing != null) {
				em.getTransaction().rollback();
				return null;
			}
			Erabiltzailea berria = new Erabiltzailea(email, izena, pasahitza);
			em.persist(berria);
			em.getTransaction().commit();
			return berria;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			e.printStackTrace();
			return null;
		} finally {
			if (em.isOpen()) {
				em.close();
			}
		}
	}

	public Produtkua createSale(String title, String description, int status, float price,
			Date pubDate, String sellerEmail, File imageFile)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {

		if (title == null || title.isBlank() || sellerEmail == null || sellerEmail.isBlank()) {
			throw new ParamNullException("Titulua edo saltzailearen emaila ezin da hutsik egon.");
		}
		if (pubDate != null && pubDate.before(new Date())) {
			// Egokitu zure aplikazioaren salbuespen-logikaren arabera
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Erabiltzailea saltzailea = em.find(Erabiltzailea.class, sellerEmail);
			if (saltzailea == null) {
				em.getTransaction().rollback();
				throw new ParamNullException("Ez da saltzailea aurkitu: " + sellerEmail);
			}

			Produtkua produtkua = new Produtkua();
			// Egokitu beheko setter-ak zure Produtkua klasearen metodoetara:
			produtkua.setTitulua(title);
			produtkua.setDeskribapena(description);
			produtkua.setEgoera(status);
			produtkua.setPrezioa(price);
			produtkua.setArgitaratzeData(pubDate);
			produtkua.setSaltzailea(saltzailea);
			if (imageFile != null) {
				produtkua.setIrudia(imageFile.getName());
			}

			em.persist(produtkua);
			em.getTransaction().commit();
			return produtkua;
		} catch (ParamNullException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			e.printStackTrace();
			return null;
		} finally {
			if (em.isOpen()) {
				em.close();
			}
		}
	}

	public List<Produtkua> getSales() {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Produtkua> q = em.createQuery("SELECT p FROM Produtkua p", Produtkua.class);
			return q.getResultList();
		} finally {
			if (em.isOpen()) {
				em.close();
			}
		}
	}
	
	public List<Produtkua> getSalesBySeller(String sellerEmail) {
		if (sellerEmail == null || sellerEmail.isBlank()) {
			return List.of();
		}
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Produtkua> q = em.createQuery(
					"SELECT p FROM Produtkua p WHERE p.saltzailea.email = :email",
					Produtkua.class);
			q.setParameter("email", sellerEmail);
			return q.getResultList();
		} finally {
			if (em.isOpen()) {
				em.close();
			}
		}
	}

	public boolean deleteSale(Long id, String sellerEmail) {
		if (id == null || sellerEmail == null || sellerEmail.isBlank()) {
			return false;
		}
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Produtkua p = em.find(Produtkua.class, id);
			if (p != null && p.getSaltzailea() != null
					&& sellerEmail.equals(p.getSaltzailea().getEmail())) {
				em.remove(p);
				em.getTransaction().commit();
				return true;
			}
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			return false;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			e.printStackTrace();
			return false;
		} finally {
			if (em.isOpen()) {
				em.close();
			}
		}
	}
	
public List<Produtkua> getProductsByPrice(String prezioa) {
	    List<Produtkua> emaitzak = new ArrayList<>();
		EntityManager em = JPAUtil.getEntityManager();

	    try {
	    	TypedQuery<Produtkua> q = em.createQuery(
	            "SELECT p FROM Produtkua p WHERE p.prezioa = :prezioa",
	            Produtkua.class
	        );
	        q.setParameter("prezioa", prezioa);
	        emaitzak = q.getResultList();
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    return emaitzak;
	}
}

