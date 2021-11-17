package es.gossan.be.clients.parlem.dto;

import java.util.Date;
import java.util.List;

public class PimContract {

    public static class Rate {

        public static class Product {
            private String id;
            private String sourceChannel;
            private String installationAddress;
            private String name;
            private Date statusDate;
            private Date activationDate;
            private Date installationDate;
            private String contractStatus;
            private String installationStatus;
            private String currentPaymentMethod;
            private String currentICC;
            private String iccPalem;
            private Long fiberNumber;
            private String mobileNumber;
            private String providerNetwork;
            private String typeOfProduct;
            private String typeOfSale;
            private String tvUser;
            private String productCode;

            public String getId() {
                return id;
            }

            public void setId(String id) {
                this.id = id;
            }

            public String getSourceChannel() {
                return sourceChannel;
            }

            public void setSourceChannel(String sourceChannel) {
                this.sourceChannel = sourceChannel;
            }

            public String getInstallationAddress() {
                return installationAddress;
            }

            public void setInstallationAddress(String installationAddress) {
                this.installationAddress = installationAddress;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public Date getStatusDate() {
                return statusDate;
            }

            public void setStatusDate(Date statusDate) {
                this.statusDate = statusDate;
            }

            public Date getActivationDate() {
                return activationDate;
            }

            public void setActivationDate(Date activationDate) {
                this.activationDate = activationDate;
            }

            public Date getInstallationDate() {
                return installationDate;
            }

            public void setInstallationDate(Date installationDate) {
                this.installationDate = installationDate;
            }

            public String getContractStatus() {
                return contractStatus;
            }

            public void setContractStatus(String contractStatus) {
                this.contractStatus = contractStatus;
            }

            public String getInstallationStatus() {
                return installationStatus;
            }

            public void setInstallationStatus(String installationStatus) {
                this.installationStatus = installationStatus;
            }

            public String getCurrentPaymentMethod() {
                return currentPaymentMethod;
            }

            public void setCurrentPaymentMethod(String currentPaymentMethod) {
                this.currentPaymentMethod = currentPaymentMethod;
            }

            public String getCurrentICC() {
                return currentICC;
            }

            public void setCurrentICC(String currentICC) {
                this.currentICC = currentICC;
            }

            public String getIccPalem() {
                return iccPalem;
            }

            public void setIccPalem(String iccPalem) {
                this.iccPalem = iccPalem;
            }

            public Long getFiberNumber() {
                return fiberNumber;
            }

            public void setFiberNumber(Long fiberNumber) {
                this.fiberNumber = fiberNumber;
            }

            public String getMobileNumber() {
                return mobileNumber;
            }

            public void setMobileNumber(String mobileNumber) {
                this.mobileNumber = mobileNumber;
            }

            public String getProviderNetwork() {
                return providerNetwork;
            }

            public void setProviderNetwork(String providerNetwork) {
                this.providerNetwork = providerNetwork;
            }

            public String getTypeOfProduct() {
                return typeOfProduct;
            }

            public void setTypeOfProduct(String typeOfProduct) {
                this.typeOfProduct = typeOfProduct;
            }

            public String getTypeOfSale() {
                return typeOfSale;
            }

            public void setTypeOfSale(String typeOfSale) {
                this.typeOfSale = typeOfSale;
            }

            public String getTvUser() {
                return tvUser;
            }

            public void setTvUser(String tvUser) {
                this.tvUser = tvUser;
            }

            public String getProductCode() {
                return productCode;
            }

            public void setProductCode(String productCode) {
                this.productCode = productCode;
            }
        }

        private String id;
        private String contractingChannel;
        private String name;
        private String rateName;
        private String promotionalPriceDuration;
        private Date promotionalPriceEndDate;
        private Long promotionalPrice;
        private Date contractDate;
        private Long currentPrice;
        private Long regularPrice;
        private String sourceChannel;
        private String rateCode;
        private List<Product> products;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getContractingChannel() {
            return contractingChannel;
        }

        public void setContractingChannel(String contractingChannel) {
            this.contractingChannel = contractingChannel;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getRateName() {
            return rateName;
        }

        public void setRateName(String rateName) {
            this.rateName = rateName;
        }

        public String getPromotionalPriceDuration() {
            return promotionalPriceDuration;
        }

        public void setPromotionalPriceDuration(String promotionalPriceDuration) {
            this.promotionalPriceDuration = promotionalPriceDuration;
        }

        public Date getPromotionalPriceEndDate() {
            return promotionalPriceEndDate;
        }

        public void setPromotionalPriceEndDate(Date promotionalPriceEndDate) {
            this.promotionalPriceEndDate = promotionalPriceEndDate;
        }

        public Long getPromotionalPrice() {
            return promotionalPrice;
        }

        public void setPromotionalPrice(Long promotionalPrice) {
            this.promotionalPrice = promotionalPrice;
        }

        public Date getContractDate() {
            return contractDate;
        }

        public void setContractDate(Date contractDate) {
            this.contractDate = contractDate;
        }

        public Long getCurrentPrice() {
            return currentPrice;
        }

        public void setCurrentPrice(Long currentPrice) {
            this.currentPrice = currentPrice;
        }

        public Long getRegularPrice() {
            return regularPrice;
        }

        public void setRegularPrice(Long regularPrice) {
            this.regularPrice = regularPrice;
        }

        public String getSourceChannel() {
            return sourceChannel;
        }

        public void setSourceChannel(String sourceChannel) {
            this.sourceChannel = sourceChannel;
        }

        public String getRateCode() {
            return rateCode;
        }

        public void setRateCode(String rateCode) {
            this.rateCode = rateCode;
        }

        public List<Product> getProducts() {
            return products;
        }

        public void setProducts(List<Product> products) {
            this.products = products;
        }
    }

    private String externalId;
    private String name;
    private String id;
    private String channelId;
    private String company;
    private String contractStatus;
    private String trademark;
    private Long currentPrice;
    private String soldby;
    private String customerId;
    private List<Rate> rates;

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getChannelId() {
        return channelId;
    }

    public void setChannelId(String channelId) {
        this.channelId = channelId;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getContractStatus() {
        return contractStatus;
    }

    public void setContractStatus(String contractStatus) {
        this.contractStatus = contractStatus;
    }

    public String getTrademark() {
        return trademark;
    }

    public void setTrademark(String trademark) {
        this.trademark = trademark;
    }

    public Long getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Long currentPrice) {
        this.currentPrice = currentPrice;
    }

    public String getSoldby() {
        return soldby;
    }

    public void setSoldby(String soldby) {
        this.soldby = soldby;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public List<Rate> getRates() {
        return rates;
    }

    public void setRates(List<Rate> rates) {
        this.rates = rates;
    }
}
