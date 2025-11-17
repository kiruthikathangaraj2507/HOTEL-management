public class Guest {
    private int id;
    private String name;
    private String phone;
    private String address;
    private int days;

    public Guest(int id, String name, String phone, String address, int days) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.days = days;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public int getDays() {
        return days;
    }
}