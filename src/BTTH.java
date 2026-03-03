import java.util.*;

interface IRepository<T> {
    boolean add(T item);
    boolean removeById(String id);
    T findById(String id);
    List<T> findAll();
}
abstract class Product {
    protected String id;
    protected String name;
    protected double price;

    public Product(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public double getPrice() {
        return price;
    }

    public abstract double calculateFinalPrice();

    public void displayInfo() {
        System.out.println("Mã: " + id);
        System.out.println("Tên: " + name);
        System.out.println("Giá gốc: " + price);
    }
}
class ElectronicProduct extends Product {
    private int warrantyMonths;

    public ElectronicProduct(String id, String name, double price, int warrantyMonths) {
        super(id, name, price);
        this.warrantyMonths = warrantyMonths;
    }

    @Override
    public double calculateFinalPrice() {
        if (warrantyMonths > 12) {
            return price + 1000000;
        }
        return price;
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Bảo hành: " + warrantyMonths + " tháng");
    }
}
class FoodProduct extends Product {
    private int discountPercent;

    public FoodProduct(String id, String name, double price, int discountPercent) {
        super(id, name, price);
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateFinalPrice() {
        return price  - (price * discountPercent / 100.0);
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Giảm giá: " + discountPercent + "%");
    }
}
class ProductRepository implements IRepository<Product> {

    private List<Product> list = new ArrayList<>();
    private Map<String, Product> map = new HashMap<>();

    @Override
    public boolean add(Product item) {
        if (item == null || map.containsKey(item.getId())) {
            return false;
        }
        list.add(item);
        map.put(item.getId(), item);
        return true;
    }

    @Override
    public boolean removeById(String id) {
        if (id == null || !map.containsKey(id)) {
            return false;
        }
        Product p = map.remove(id);
        list.remove(p);
        return true;
    }

    @Override
    public Product findById(String id) {
        if (id == null) return null;
        return map.get(id);
    }

    @Override
    public List<Product> findAll() {
        return list;
    }
}

// main
public class BTTH {
    public static void main(String[] args) {

        ProductRepository repo = new ProductRepository();

        // Thêm sản phẩm
        repo.add(new ElectronicProduct("E01", "Laptop", 15000000, 24));
        repo.add(new ElectronicProduct("E02", "Tai nghe", 2000000, 6));
        repo.add(new FoodProduct("F01", "Bánh kẹo", 50000, 10));
        repo.add(new FoodProduct("F02", "Sữa", 30000, 5));

        // hiển thị toàn bộ sản phẩm
        System.out.println("danh sách sản phẩm");
        for (Product p : repo.findAll()) {
            p.displayInfo();
            System.out.println("thành tiền: " + p.calculateFinalPrice());
            System.out.println("-----------------------");
        }

        // tìm theo id
        System.out.println("tìm sản phầm có id là E01");
        Product found = repo.findById("E01");
        if (found != null) {
            found.displayInfo();
            System.out.println("Thành tiền: " + found.calculateFinalPrice());
        } else {
            System.out.println("không tìm thấy");
        }

        // Sắp xếp theo giá tăng dần
        Collections.sort(repo.findAll(), new Comparator<Product>() {
            @Override
            public int compare(Product o1, Product o2) {
                return Double.compare(o1.getPrice(), o2.getPrice());
            }
        });

        System.out.println("Sau khi sắp xếp theo giá tăng dần ");
        for (Product p : repo.findAll()) {
            System.out.println(p.getId() + " - " + p.getPrice());
        }

        // thống kê theo loại
        Map<String, Integer> statistics = new HashMap<>();

        for (Product p : repo.findAll()) {
            String type = p.getClass().getSimpleName();
            statistics.put(type, statistics.getOrDefault(type, 0) + 1);
        }

        System.out.println("thống kê số lượng");
        for (Map.Entry<String, Integer> entry : statistics.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
    }
}