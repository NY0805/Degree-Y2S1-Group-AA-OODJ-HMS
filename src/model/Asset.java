/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Represents one physical hospital asset (room/ward/equipment).
 * Encapsulates the assets.txt record: private fields, validated setters, read-only accessors.
 */
public class Asset {

    private String assetId, assetType, nameNumber, location, department, status, capacity;

    private static final String[] assetHeader =
            {"Asset ID", "Asset Type", "Name/Number", "Location", "Department", "Status", "Capacity"};

    public Asset(String assetId, String assetType, String nameNumber, String location,
                 String department, String status, String capacity) {
        this.assetId = assetId;
        this.assetType = assetType;
        this.nameNumber = nameNumber;
        this.location = location;
        this.department = department;
        setStatus(status);      // validated — see below
        this.capacity = capacity;
    }

    public static String[] getAssetHeader() { return assetHeader; }

    public String getAssetId()    { return assetId; }
    public String getAssetType()  { return assetType; }
    public String getNameNumber() { return nameNumber; }
    public String getLocation()   { return location; }
    public String getDepartment() { return department; }
    public String getStatus()     { return status; }
    public String getCapacity()   { return capacity; }

    public boolean isAllocated() { return "Allocated".equalsIgnoreCase(status); }

    /** Only the three workflow statuses are accepted; anything else is rejected (field stays null-safe). */
    public final void setStatus(String status) {
        if (status == null) { this.status = "Available"; return; }
        switch (status.trim().toLowerCase()) {
            case "allocated"  -> this.status = "Allocated";
            case "maintenance"-> this.status = "Maintenance";
            default           -> this.status = "Available";
        }
    }

    public String[] getData() {
        return new String[]{assetId, assetType, nameNumber, location, department, status, capacity};
    }
}