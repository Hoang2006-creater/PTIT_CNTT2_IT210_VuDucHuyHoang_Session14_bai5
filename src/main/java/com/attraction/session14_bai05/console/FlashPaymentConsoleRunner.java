package com.attraction.session14_bai05.console;

import com.attraction.session14_bai05.exception.BusinessException;
import com.attraction.session14_bai05.model.CheckoutResult;
import com.attraction.session14_bai05.model.OrderLineRequest;
import com.attraction.session14_bai05.model.ProductView;
import com.attraction.session14_bai05.model.RevenueRow;
import com.attraction.session14_bai05.service.PaymentService;
import com.attraction.session14_bai05.service.ProductService;
import com.attraction.session14_bai05.service.RevenueService;
import com.attraction.session14_bai05.service.WalletService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "flash.console.enabled", havingValue = "true")
public class FlashPaymentConsoleRunner implements CommandLineRunner {

    private final WalletService walletService;
    private final ProductService productService;
    private final PaymentService paymentService;
    private final RevenueService revenueService;

    public FlashPaymentConsoleRunner(
            WalletService walletService,
            ProductService productService,
            PaymentService paymentService,
            RevenueService revenueService
    ) {
        this.walletService = walletService;
        this.productService = productService;
        this.paymentService = paymentService;
        this.revenueService = revenueService;
    }

    @Override
    public void run(String... args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt(scanner, "Chon chuc nang: ");

            try {
                switch (choice) {
                    case 1 -> topUp(scanner);
                    case 2 -> showProducts();
                    case 3 -> checkout(scanner);
                    case 4 -> showRevenue();
                    case 5 -> {
                        System.out.println("Thoat he thong. Tam biet!");
                        running = false;
                    }
                    default -> System.out.println("Lua chon khong hop le. Vui long chon lai.");
                }
            } catch (BusinessException ex) {
                System.out.println("[THAT BAI] " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("[THAT BAI] Loi he thong: " + ex.getMessage());
            }

            if (running) {
                System.out.println();
            }
        }
    }

    private void printMenu() {
        System.out.println("================ RIKKEI FLASH-PAYMENT ================");
        System.out.println("So du hien tai: " + walletService.customerBalance());
        System.out.println("1. Nap tien vi khach hang");
        System.out.println("2. Xem danh sach san pham & kho");
        System.out.println("3. Thanh toan don hang da vendor");
        System.out.println("4. Thong ke doanh thu vendor");
        System.out.println("5. Thoat");
        System.out.println("=======================================================");
    }

    private void topUp(Scanner scanner) {
        BigDecimal amount = readMoney(scanner, "Nhap so tien muon nap: ");
        BigDecimal newBalance = walletService.topUpCustomerWallet(amount);
        System.out.println("[THANH CONG] Nap tien thanh cong. So du moi: " + newBalance);
    }

    private void showProducts() {
        List<ProductView> products = productService.listProducts();
        System.out.println("ID | San pham | Vendor | Gia | Ton kho");
        for (ProductView product : products) {
            System.out.printf(
                    "%d | %s | %s | %s | %d%n",
                    product.id(),
                    product.name(),
                    product.vendorName(),
                    product.price(),
                    product.stock()
            );
        }
    }

    private void checkout(Scanner scanner) {
        System.out.println("Nhap gio hang dang: productId:quantity,productId:quantity");
        System.out.println("Vi du: 1:1,2:2");
        System.out.print("Nhap gio hang: ");
        String raw = scanner.nextLine();

        List<OrderLineRequest> lines = parseLines(raw);
        CheckoutResult result = paymentService.checkoutMultiVendor(WalletService.CUSTOMER_WALLET_ID, lines);
        System.out.println("[THANH CONG] Order #" + result.orderId() + " - Tong tien: " + result.totalAmount());
    }

    private void showRevenue() {
        List<RevenueRow> rows = revenueService.getRevenueSummary();
        System.out.println("Vendor ID | Vendor | Doanh thu");
        for (RevenueRow row : rows) {
            System.out.printf("%d | %s | %s%n", row.vendorId(), row.vendorName(), row.revenue());
        }
    }

    private int readInt(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException ex) {
                System.out.println("Vui long nhap so nguyen hop le.");
            }
        }
    }

    private BigDecimal readMoney(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();
            try {
                BigDecimal amount = new BigDecimal(input.trim());
                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("So tien phai lon hon 0.");
                    continue;
                }
                return amount;
            } catch (NumberFormatException ex) {
                System.out.println("Vui long nhap so tien hop le.");
            }
        }
    }

    private List<OrderLineRequest> parseLines(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessException("Don hang rong");
        }

        String[] chunks = raw.split(",");
        List<OrderLineRequest> lines = new ArrayList<>();
        for (String chunk : chunks) {
            String[] pair = chunk.trim().split(":");
            if (pair.length != 2) {
                throw new BusinessException("Dinh dang gio hang sai. Dung productId:quantity");
            }

            try {
                long productId = Long.parseLong(pair[0].trim());
                int quantity = Integer.parseInt(pair[1].trim());
                if (productId <= 0 || quantity <= 0) {
                    throw new BusinessException("Product ID va quantity phai lon hon 0");
                }
                lines.add(new OrderLineRequest(productId, quantity));
            } catch (NumberFormatException ex) {
                throw new BusinessException("Gio hang chi duoc nhap so");
            }
        }
        return lines;
    }
}

