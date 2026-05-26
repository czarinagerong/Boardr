package com.boardr.model;

import java.util.Arrays;
import java.util.List;

public class Listing {
    private String id;
    private String name;
    private String landlordEmail;
    private String barangay;
    private String roomType;
    private double price;
    private String description;
    private String amenities;
    private String genderPref;
    private double latitude;
    private double longitude;
    private String imagePath;
    private boolean wifiIncluded;
    private boolean aircon;
    private boolean waterIncluded;
    private boolean electricityIncluded;
    private String bathroom; // "Shared CR" or "Private CR"
    private boolean petsAllowed;
    private boolean visitorsAllowed;
    private boolean cctv;

    public Listing(String id, String name, String landlordEmail, String barangay, String roomType,
                   double price, String description, String amenities, String genderPref,
                   double latitude, double longitude, String imagePath,
                   boolean wifiIncluded, boolean aircon, boolean waterIncluded,
                   boolean electricityIncluded, String bathroom,
                   boolean petsAllowed, boolean visitorsAllowed, boolean cctv) {
        this.id = id;
        this.name = name;
        this.landlordEmail = landlordEmail;
        this.barangay = barangay;
        this.roomType = roomType;
        this.price = price;
        this.description = description;
        this.amenities = amenities;
        this.genderPref = genderPref;
        this.latitude = latitude;
        this.longitude = longitude;
        this.imagePath = imagePath;
        this.wifiIncluded = wifiIncluded;
        this.aircon = aircon;
        this.waterIncluded = waterIncluded;
        this.electricityIncluded = electricityIncluded;
        this.bathroom = bathroom;
        this.petsAllowed = petsAllowed;
        this.visitorsAllowed = visitorsAllowed;
        this.cctv = cctv;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getLandlordEmail() { return landlordEmail; }
    public String getBarangay() { return barangay; }
    public String getRoomType() { return roomType; }
    public double getPrice() { return price; }
    public String getDescription() { return description; }
    public String getAmenities() { return amenities; }
    public String getGenderPref() { return genderPref; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getImagePath() { return imagePath; }
    public boolean isWifiIncluded() { return wifiIncluded; }
    public boolean isAircon() { return aircon; }
    public boolean isWaterIncluded() { return waterIncluded; }
    public boolean isElectricityIncluded() { return electricityIncluded; }
    public String getBathroom() { return bathroom; }
    public boolean isPetsAllowed() { return petsAllowed; }
    public boolean isVisitorsAllowed() { return visitorsAllowed; }
    public boolean isCctv() { return cctv; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setLandlordEmail(String landlordEmail) { this.landlordEmail = landlordEmail; }
    public void setBarangay(String barangay) { this.barangay = barangay; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public void setPrice(double price) { this.price = price; }
    public void setDescription(String description) { this.description = description; }
    public void setAmenities(String amenities) { this.amenities = amenities; }
    public void setGenderPref(String genderPref) { this.genderPref = genderPref; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getPriceRange() {
        if (price < 3000) return "Under ₱3,000";
        else if (price <= 5000) return "₱3,000–₱5,000";
        else if (price <= 8000) return "₱5,000–₱8,000";
        else return "₱8,000+";
    }

    public List<String> getAmenitiesList() {
        if (amenities == null || amenities.isEmpty()) return List.of();
        return Arrays.asList(amenities.split(";"));
    }

    public String toCSV() {
        return String.join(",",
            id, name, landlordEmail, barangay, roomType,
            String.valueOf(price), description.replace(",", ";"), amenities.replace(",", ";"),
            genderPref, String.valueOf(latitude), String.valueOf(longitude), imagePath,
            String.valueOf(wifiIncluded), String.valueOf(aircon), String.valueOf(waterIncluded),
            String.valueOf(electricityIncluded), bathroom.replace(",", ";"),
            String.valueOf(petsAllowed), String.valueOf(visitorsAllowed), String.valueOf(cctv));
    }

    public static Listing fromCSV(String csv) {
        String[] p = csv.split(",", -1);
        if (p.length < 20) return null;
        return new Listing(p[0], p[1], p[2], p[3], p[4],
            Double.parseDouble(p[5]), p[6].replace(";", ","), p[7], p[8],
            Double.parseDouble(p[9]), Double.parseDouble(p[10]), p[11],
            Boolean.parseBoolean(p[12]), Boolean.parseBoolean(p[13]),
            Boolean.parseBoolean(p[14]), Boolean.parseBoolean(p[15]),
            p[16], Boolean.parseBoolean(p[17]),
            Boolean.parseBoolean(p[18]), Boolean.parseBoolean(p[19]));
    }
}
