package bean.eredua;

import java.io.Serializable;

import java.util.ArrayList;
import java.util.List;

import businessLogic.BLFacade;
import eredua.domeinua.Produtkua;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

@Named("kontsultatuEskaintzakBean")
@SessionScoped
public class KontsultatuEskaintzakBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String filtroa = "";
    private List<Produtkua> eskaintzak = new ArrayList<>();
    private Produtkua aukeratutakoEskaintza;

    public KontsultatuEskaintzakBean() {
    }

    @PostConstruct
    public void init() {
        bilatu();
    }

    public String bilatu() {
        this.eskaintzak = new ArrayList<>();
        try {
            BLFacade facade = FacadeBean.getBusinessLogic();
            if (facade != null) {
                String testua = (filtroa == null) ? "" : filtroa.trim();
                List<Produtkua> emaitzak = facade.getSales(testua);
                if (emaitzak != null) {
                    this.eskaintzak = emaitzak;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            this.eskaintzak = new ArrayList<>();
        }
        return null;
    }
    
    public String bilatuPrezioArabera() {
        this.eskaintzak = new ArrayList<>();
        try {
            BLFacade facade = FacadeBean.getBusinessLogic();
            if (facade != null) {
                String prezioa = (filtroa == null) ? "" : filtroa.trim();
                List<Produtkua> emaitzak = facade.getProductsByPrice(prezioa);
                if (emaitzak != null) {
                    this.eskaintzak = emaitzak;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            this.eskaintzak = new ArrayList<>();
        }
        return null;
    }

    public String ikusiXehetasuna(Produtkua eskaintza) {
        this.aukeratutakoEskaintza = eskaintza;
        return "/EskaintzaXehetasuna.xhtml?faces-redirect=true";
    }

    public String getFiltroa() {
        return filtroa;
    }

    public void setFiltroa(String filtroa) {
        this.filtroa = filtroa;
    }

    public List<Produtkua> getEskaintzak() {
        return eskaintzak;
    }

    public void setEskaintzak(List<Produtkua> eskaintzak) {
        this.eskaintzak = eskaintzak;
    }

    public Produtkua getAukeratutakoEskaintza() {
        return aukeratutakoEskaintza;
    }

    public void setAukeratutakoEskaintza(Produtkua aukeratutakoEskaintza) {
        this.aukeratutakoEskaintza = aukeratutakoEskaintza;
    }
}