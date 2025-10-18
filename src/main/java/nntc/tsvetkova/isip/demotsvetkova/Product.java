package nntc.tsvetkova.isip.demotsvetkova;


public class Product {
    private String productarticlenumber;
    private String name;
    private String description;
    private String category;
    private int price;


    public Product(String productarticlenumber, String name , String description, String category, int price) {
        this.productarticlenumber = productarticlenumber;
        this.name = name;
        this.category = category;
        this.description = description;
        this.price = price;
    }

    public String getId() {
        return productarticlenumber;
    }

    public String getName() {
        return name;
    }
    public String getCategory() {
        return category;
    }
    public String getDescription() {
        return description;
    }

    public int getPrice() {
        return price;
    }

}
