package hibernate;

public class AddressDTO {

    private String line_1;
    private String line_2;
    private String postal_code;
    private String mobile;
    private String city;
    private String province;
    private String user_first_name;

    public AddressDTO(Address address) {
        this.line_1 = address.getLine_1();
        this.line_2 = address.getLine_2();
        this.postal_code = address.getPostal_code();
        this.city = address.getCity().getCity_name(); // Make sure getName() exists
        this.province = address.getProvince().getCity_name(); // Make sure getName() exists
        this.user_first_name = address.getUser().getFirst_name();
    }
}
