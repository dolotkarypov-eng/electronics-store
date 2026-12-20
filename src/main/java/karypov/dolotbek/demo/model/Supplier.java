package karypov.dolotbek.demo.model;

import java.util.Objects;

public class Supplier {
    private Long id;
    private String companyName;
    private String contactEmail;

    public Supplier() {}

    public Supplier(Long id, String companyName, String contactEmail) {
        this.id = id;
        this.companyName = companyName;
        this.contactEmail = contactEmail;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(id, ((Supplier) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return companyName; }
}