package com.nutriscan.dto;

public class ProductResponse {

    private String barcode;
    private String productName;
    private String servingSize;
    private Integer caloriesPerServing;
    private String imageUrl;

    public ProductResponse() {
    }

    public ProductResponse(String barcode, String productName, String servingSize, Integer caloriesPerServing, String imageUrl) {
        this.barcode = barcode;
        this.productName = productName;
        this.servingSize = servingSize;
        this.caloriesPerServing = caloriesPerServing;
        this.imageUrl = imageUrl;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getServingSize() {
        return servingSize;
    }

    public void setServingSize(String servingSize) {
        this.servingSize = servingSize;
    }

    public Integer getCaloriesPerServing() {
        return caloriesPerServing;
    }

    public void setCaloriesPerServing(Integer caloriesPerServing) {
        this.caloriesPerServing = caloriesPerServing;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
