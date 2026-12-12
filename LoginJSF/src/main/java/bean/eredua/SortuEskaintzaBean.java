package bean.eredua;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.primefaces.model.file.UploadedFile;

import businessLogic.BLFacade;
import eredua.domeinua.Produtkua;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("sortuEskaintzaBean")
@RequestScoped
public class SortuEskaintzaBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String title;
    private String description;
    private int selectedStatus = 1;
    private Double price;
    private LocalDate publicationDate = LocalDate.now();
    private transient UploadedFile uploadedFile;
    private String message;

    private List<SelectItem> statusList = Arrays.asList(
            new SelectItem(1, "Berria"),
            new SelectItem(2, "Oso ona"),
            new SelectItem(3, "Ona"),
            new SelectItem(4, "Erabilia")
    );

    @Inject
    private LoginBean loginBean;

    public SortuEskaintzaBean() {
    }

    public String sortuEskaintza() {
        File tempFile = null;
        try {
            BLFacade facade = FacadeBean.getBusinessLogic();
            if (facade == null) {
                jakinaraziErrorea("Errorea: ezin izan da negozio-logika (BLFacade) eskuratu.");
                return null;
            }

            String sellerEmail = (loginBean != null) ? loginBean.getEmail() : null;
            if (sellerEmail == null || sellerEmail.isBlank()) {
                jakinaraziErrorea("Errorea: ez dago saioa hasitako erabiltzailerik.");
                return null;
            }

            Date pubDateAsDate = null;
            if (publicationDate != null) {
                pubDateAsDate = Date.from(publicationDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            }

            if (uploadedFile != null && uploadedFile.getSize() > 0) {
                String submittedName = uploadedFile.getFileName();
                String prefix = "eskaintza_";
                String suffix = (submittedName != null && submittedName.contains("."))
                        ? submittedName.substring(submittedName.lastIndexOf('.'))
                        : ".png";

                String realImagesPath = FacesContext.getCurrentInstance()
                        .getExternalContext()
                        .getRealPath("/images/");
                if (realImagesPath != null) {
                    File deployedImagesDir = new File(realImagesPath);
                    if (!deployedImagesDir.exists()) {
                        deployedImagesDir.mkdirs();
                    }
                    File deployedFile = File.createTempFile(prefix, suffix, deployedImagesDir);
                    try (InputStream is = uploadedFile.getInputStream()) {
                        Files.copy(is, deployedFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                    tempFile = deployedFile;
                } else {
                    tempFile = File.createTempFile(prefix, suffix);
                    try (InputStream is = uploadedFile.getInputStream()) {
                        Files.copy(is, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }

            float prezioaFloat = (price != null) ? price.floatValue() : 0f;

            Produtkua created = facade.createSale(
                    title,
                    description,
                    selectedStatus,
                    prezioaFloat,
                    pubDateAsDate,
                    sellerEmail,
                    tempFile
            );

            if (created != null) {
                jakinaraziArrakasta("Eskaintza ondo sortu da!");
                garbituEremuak();
            } else {
                jakinaraziErrorea("Ezin izan da eskaintza sortu.");
            }

        } catch (ParamNullException | MustBeLaterThanTodayException | SaleAlreadyExistException e) {
            jakinaraziErrorea("Errorea: " + e.getMessage());
        } catch (IOException e) {
            jakinaraziErrorea("Errorea fitxategia prozesatzean: " + e.getMessage());
        } catch (Exception e) {
            jakinaraziErrorea("Errorea eskaintza sortzean: " + e.getMessage());
        } finally {
            this.uploadedFile = null;
        }

        return null;
    }

    private void jakinaraziArrakasta(String testua) {
        this.message = testua;
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Ondo", testua));
    }

    private void jakinaraziErrorea(String testua) {
        this.message = testua;
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea", testua));
    }

    private void garbituEremuak() {
        this.title = null;
        this.description = null;
        this.selectedStatus = 1;
        this.price = null;
        this.publicationDate = LocalDate.now();
        this.uploadedFile = null;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getSelectedStatus() { return selectedStatus; }
    public void setSelectedStatus(int selectedStatus) { this.selectedStatus = selectedStatus; }

    public List<SelectItem> getStatusList() { return statusList; }
    public void setStatusList(List<SelectItem> statusList) { this.statusList = statusList; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public LocalDate getPublicationDate() { return publicationDate; }
    public void setPublicationDate(LocalDate publicationDate) { this.publicationDate = publicationDate; }

    public UploadedFile getUploadedFile() { return uploadedFile; }
    public void setUploadedFile(UploadedFile uploadedFile) { this.uploadedFile = uploadedFile; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}