package bean.eredua;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import businessLogic.BLFacade;
import eredua.domeinua.Produtkua;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("nireEskaintzakBean")
@ViewScoped
public class NireEskaintzakBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Produtkua> nireEskaintzak = new ArrayList<>();

    @Inject
    private LoginBean loginBean;

    public NireEskaintzakBean() {
    }

    @PostConstruct
    public void init() {
        kargatuNireEskaintzak();
    }

    public void kargatuNireEskaintzak() {
        this.nireEskaintzak = new ArrayList<>();
        try {
            String email = (loginBean != null) ? loginBean.getEmail() : null;
            if (email == null || email.isBlank()) {
                return;
            }
            BLFacade facade = FacadeBean.getBusinessLogic();
            if (facade != null) {
                List<Produtkua> emaitzak = facade.getSalesBySeller(email);
                if (emaitzak != null) {
                    this.nireEskaintzak = emaitzak;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ezabatuEskaintza(Produtkua p) {
        try {
            String email = (loginBean != null) ? loginBean.getEmail() : null;
            if (p == null || email == null || email.isBlank()) {
                return;
            }
            BLFacade facade = FacadeBean.getBusinessLogic();
            boolean ezabatuta = facade.deleteSale(p.getId(), email);
            if (ezabatuta) {
                this.nireEskaintzak.remove(p);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Ondo", "Eskaintza ezabatu da."));
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea", "Ezin izan da eskaintza ezabatu."));
            }
        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea", "Errorea eskaintza ezabatzean."));
        }
    }

    public List<Produtkua> getNireEskaintzak() {
        return nireEskaintzak;
    }

    public void setNireEskaintzak(List<Produtkua> nireEskaintzak) {
        this.nireEskaintzak = nireEskaintzak;
    }
}