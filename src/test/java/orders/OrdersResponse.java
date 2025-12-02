package orders;

public class OrdersResponse {
    private Order[] orders;
    private PageInfo pageInfo;
    private Station[] availableStations;

    public Order[] getOrders() { return orders; }
    public void setOrders(Order[] orders) { this.orders = orders; }

    public PageInfo getPageInfo() { return pageInfo; }
    public void setPageInfo(PageInfo pageInfo) { this.pageInfo = pageInfo; }

    public Station[] getAvailableStations() { return availableStations; }
    public void setAvailableStations(Station[] availableStations) { this.availableStations = availableStations; }
}