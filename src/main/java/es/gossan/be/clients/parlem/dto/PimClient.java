package es.gossan.be.clients.parlem.dto;

import java.util.Date;
import java.util.List;

public class PimClient {

    public static class Address {
        private String country;
        private String postalCode;
        private String state;
        private String city;
        private String street;

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public String getPostalCode() {
            return postalCode;
        }

        public void setPostalCode(String postalCode) {
            this.postalCode = postalCode;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getStreet() {
            return street;
        }

        public void setStreet(String street) {
            this.street = street;
        }
    }

    public static class ExternalSystemInfo {
        private String externalSystem;
        private String externalId;
        private String customerId;

        public String getExternalSystem() {
            return externalSystem;
        }

        public void setExternalSystem(String externalSystem) {
            this.externalSystem = externalSystem;
        }

        public String getExternalId() {
            return externalId;
        }

        public void setExternalId(String externalId) {
            this.externalId = externalId;
        }

        public String getCustomerId() {
            return customerId;
        }

        public void setCustomerId(String customerId) {
            this.customerId = customerId;
        }
    }

    private Address shippingAddress;
    private Address billingAddress;
    private String phone;
    private String administratorDocumentNumber;
    private String companyManager;
    private Date foundationDate;
    private String nationality;
    private String personBirthdate;
    private String gender;
    private String secondName;
    private String lastName;
    private String firstName;
    private String iban;
    private String documentType;
    private String documentNumber;
    private String clientType;
    private String sendBill;
    private Boolean acceptAdvertising;
    private String name;
    private String brand;
    private String company;
    private String ownerId;
    private String id;
    private String companyParlem;
    private String email;
    private String tradeCompany;
    private String trademark;
    private List<PimContract> contracts;
    private List<ExternalSystemInfo> externalSystemInfos;

    public Address getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(Address shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public Address getBillingAddress() {
        return billingAddress;
    }

    public void setBillingAddress(Address billingAddress) {
        this.billingAddress = billingAddress;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAdministratorDocumentNumber() {
        return administratorDocumentNumber;
    }

    public void setAdministratorDocumentNumber(String administratorDocumentNumber) {
        this.administratorDocumentNumber = administratorDocumentNumber;
    }

    public String getCompanyManager() {
        return companyManager;
    }

    public void setCompanyManager(String companyManager) {
        this.companyManager = companyManager;
    }

    public Date getFoundationDate() {
        return foundationDate;
    }

    public void setFoundationDate(Date foundationDate) {
        this.foundationDate = foundationDate;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getPersonBirthdate() {
        return personBirthdate;
    }

    public void setPersonBirthdate(String personBirthdate) {
        this.personBirthdate = personBirthdate;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getSecondName() {
        return secondName;
    }

    public void setSecondName(String secondName) {
        this.secondName = secondName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getIban() {
        return iban;
    }

    public void setIban(String iban) {
        this.iban = iban;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public String getClientType() {
        return clientType;
    }

    public void setClientType(String clientType) {
        this.clientType = clientType;
    }

    public String getSendBill() {
        return sendBill;
    }

    public void setSendBill(String sendBill) {
        this.sendBill = sendBill;
    }

    public Boolean getAcceptAdvertising() {
        return acceptAdvertising;
    }

    public void setAcceptAdvertising(Boolean acceptAdvertising) {
        this.acceptAdvertising = acceptAdvertising;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCompanyParlem() {
        return companyParlem;
    }

    public void setCompanyParlem(String companyParlem) {
        this.companyParlem = companyParlem;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTradeCompany() {
        return tradeCompany;
    }

    public void setTradeCompany(String tradeCompany) {
        this.tradeCompany = tradeCompany;
    }

    public String getTrademark() {
        return trademark;
    }

    public void setTrademark(String trademark) {
        this.trademark = trademark;
    }

    public List<PimContract> getContracts() {
        return contracts;
    }

    public void setContracts(List<PimContract> contracts) {
        this.contracts = contracts;
    }

    public List<ExternalSystemInfo> getExternalSystemInfos() {
        return externalSystemInfos;
    }

    public void setExternalSystemInfos(List<ExternalSystemInfo> externalSystemInfos) {
        this.externalSystemInfos = externalSystemInfos;
    }
}
