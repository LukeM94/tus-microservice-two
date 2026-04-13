package com.tus.eventservice.dto;

public class VenueDTO {

    private Long id;
    private String type;
    private String name;
    private int capacity;
    private Boolean hasRoof;   // stadiums
    private Boolean hasBar;    // clubs

    public VenueDTO() {}

    public VenueDTO(Long id, String type, String name, int capacity, Boolean hasRoof, Boolean hasBar) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.capacity = capacity;
        this.hasRoof = hasRoof;
        this.hasBar = hasBar;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public Boolean getHasRoof() { return hasRoof; }
    public void setHasRoof(Boolean hasRoof) { this.hasRoof = hasRoof; }
    public Boolean getHasBar() { return hasBar; }
    public void setHasBar(Boolean hasBar) { this.hasBar = hasBar; }
}
