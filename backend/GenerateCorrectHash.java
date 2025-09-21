import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerateCorrectHash {
    public static void main(String[] args) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        
        // Generate correct hash for "admin123"
        String admin123Hash = passwordEncoder.encode("admin123");
        System.out.println("Correct hash for 'admin123': " + admin123Hash);
        
        // Verify it works
        boolean matches = passwordEncoder.matches("admin123", admin123Hash);
        System.out.println("Verification: " + matches);
    }
}


