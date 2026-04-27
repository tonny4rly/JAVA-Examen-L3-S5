package res.project.reservation_place;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import res.project.reservation_place.model.User;
import res.project.reservation_place.model.Role;
import res.project.reservation_place.service.UserService;

@SpringBootApplication
@EnableScheduling
public class ReservationPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReservationPlaceApplication.class, args);
	}

	@Bean
	public CommandLineRunner createDefaultAdmin(UserService userService) {
		return args -> {
			try {
				var admins = userService.getUsersByRole(Role.ADMIN);
				if (admins == null || admins.isEmpty()) {
					User admin = new User();
					admin.setEmail("admin@example.com");
					admin.setPassword("admin123");
					userService.createAdmin(admin);
					System.out.println("Default admin created: admin@example.com / admin123");
				}
			} catch (Exception e) {
				System.out.println("Could not create default admin: " + e.getMessage());
			}
		};
	}

}
