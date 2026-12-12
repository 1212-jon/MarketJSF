package businessLogic;

import java.io.File;
import java.util.Date;
import java.util.List;

import dataAccess.HibernateDataAccess;
import eredua.domeinua.Erabiltzailea;
import eredua.domeinua.Produtkua;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

public class BLFacadeImplementation implements BLFacade {

	private HibernateDataAccess dbManager;

	public BLFacadeImplementation(HibernateDataAccess da) {
		this.dbManager = da;
	}

	@Override
	public Erabiltzailea login(String email, String pasahitza) {
		return dbManager.login(email, pasahitza);
	}

	@Override
	public Erabiltzailea register(String email, String izena, String pasahitza) {
		return dbManager.register(email, izena, pasahitza);
	}

	@Override
	public Produtkua createSale(String title, String description, int status, float price,
			Date pubDate, String sellerEmail, File imageFile)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		return dbManager.createSale(title, description, status, price, pubDate, sellerEmail, imageFile);
	}

	@Override
	public List<Produtkua> getSales() {
		return dbManager.getSales();
	}
	
	@Override
	public List<Produtkua> getSales(String filtroa) {
		List<Produtkua> guztiak = dbManager.getSales();
		if (filtroa == null || filtroa.isBlank()) {
			return guztiak;
		}
		String f = filtroa.trim().toLowerCase();
		return guztiak.stream()
				.filter(p -> (p.getTitulua() != null && p.getTitulua().toLowerCase().contains(f))
						|| (p.getDeskribapena() != null && p.getDeskribapena().toLowerCase().contains(f)))
				.toList();
	}
	
	@Override
	public List<Produtkua> getSalesBySeller(String sellerEmail) {
		return dbManager.getSalesBySeller(sellerEmail);
	}

	@Override
	public boolean deleteSale(Long id, String sellerEmail) {
		return dbManager.deleteSale(id, sellerEmail);
	}
	
	public List<Produtkua> getProductsByPrice(String prezioa){
		return dbManager.getProductsByPrice(prezioa);
	};

}