package orders;

public class Order {
    private Integer id;
    private Integer courierId;
    private String firstName;
    private String lastName;
    private String address;
    private String metroStation;
    private String phone;
    private Integer rentTime;
    private String deliveryDate;
    private Integer track;
    private String[] color;
    private String comment;
    private String createdAt;
    private String updatedAt;
    private Integer status;

    // Геттеры
    public Integer getId() { return id; }
    public Integer getCourierId() { return courierId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getAddress() { return address; }
    public String getMetroStation() { return metroStation; }
    public String getPhone() { return phone; }
    public Integer getRentTime() { return rentTime; }
    public String getDeliveryDate() { return deliveryDate; }
    public Integer getTrack() { return track; }
    public String[] getColor() { return color; }
    public String getComment() { return comment; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public Integer getStatus() { return status; }

    // Сеттеры
    public void setId(Integer id) { this.id = id; }
    public void setCourierId(Integer courierId) { this.courierId = courierId; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setAddress(String address) { this.address = address; }
    public void setMetroStation(String metroStation) { this.metroStation = metroStation; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setRentTime(Integer rentTime) { this.rentTime = rentTime; }
    public void setDeliveryDate(String deliveryDate) { this.deliveryDate = deliveryDate; }
    public void setTrack(Integer track) { this.track = track; }
    public void setColor(String[] color) { this.color = color; }
    public void setComment(String comment) { this.comment = comment; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
    public void setStatus(Integer status) { this.status = status; }
}