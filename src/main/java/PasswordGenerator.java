import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println("ADMIN: " + encoder.encode("Admin@123"));
        System.out.println("STAFF: " + encoder.encode("Staff@123"));
        System.out.println("CUSTOMER: " + encoder.encode("Customer@123"));
    }
}
