package businessLogic;

import java.io.File;
import java.util.Date;
import java.util.List;

import eredua.domeinua.Erabiltzailea;
import eredua.domeinua.Produtkua;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

public interface BLFacade {

	Erabiltzailea login(String email, String pasahitza);

	Erabiltzailea register(String email, String izena, String pasahitza);

	Produtkua createSale(String title, String description, int status, float price,
			Date pubDate, String sellerEmail, File imageFile)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException;

	List<Produtkua> getSales();

	List<Produtkua> getSales(String filtroa);

	List<Produtkua> getSalesBySeller(String sellerEmail);

	boolean deleteSale(Long id, String sellerEmail);
	
	public List<Produtkua> getProductsByPrice(String prezioa);
}