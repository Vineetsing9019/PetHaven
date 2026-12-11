package com.itvedant.pethaven;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.itvedant.pethaven.models.AdoptionRequest;
import com.itvedant.pethaven.models.Animal;
import com.itvedant.pethaven.models.Category;
import com.itvedant.pethaven.models.User;
import com.itvedant.pethaven.repositories.AdoptionRequestRepository;
import com.itvedant.pethaven.repositories.AnimalRepository;
import com.itvedant.pethaven.repositories.CategoryRepository;
import com.itvedant.pethaven.repositories.UserRepository;

/**
 * Sample data for the online demo (profile "demo" only): 2 logins, 5 categories,
 * 10 animals and 3 adoption requests, created every time the app starts.
 */
@Component
@Profile("demo")
public class DemoData implements CommandLineRunner {

	private final UserRepository users;
	private final CategoryRepository categories;
	private final AnimalRepository animals;
	private final AdoptionRequestRepository requests;
	private final PasswordEncoder encoder;

	public DemoData(UserRepository users, CategoryRepository categories, AnimalRepository animals,
			AdoptionRequestRepository requests, PasswordEncoder encoder) {
		this.users = users;
		this.categories = categories;
		this.animals = animals;
		this.requests = requests;
		this.encoder = encoder;
	}

	@Override
	public void run(String... args) {
		user("Admin", "admin@pethaven.com", "admin@123", "ROLE_ADMIN");
		User demo = user("Demo User", "demo@pethaven.com", "demo@123", "ROLE_USER");
		User amit = user("Amit Sharma", "amit@pethaven.com", "amit@123", "ROLE_USER");

		Category dog = category("Dog"), cat = category("Cat"), bird = category("Bird"),
				rabbit = category("Rabbit"), fish = category("Fish");

		animal("Bruno", "Labrador Retriever", 2, "Male", "Friendly and playful, loves children and long walks.", "AVAILABLE", dog);
		animal("Sheru", "Indian Pariah", 3, "Male", "Healthy street dog, vaccinated and very loyal.", "AVAILABLE", dog);
		Animal daisy = animal("Daisy", "Beagle", 1, "Female", "Curious and gentle, good with other pets.", "PENDING", dog);
		animal("Rocky", "German Shepherd", 4, "Male", "Trained guard dog, calm and obedient.", "AVAILABLE", dog);
		Animal kitty = animal("Kitty", "Persian", 2, "Female", "Quiet indoor cat with a soft long coat.", "ADOPTED", cat);
		animal("Simba", "Indian Cat", 1, "Male", "Active kitten, litter trained.", "AVAILABLE", cat);
		animal("Mithu", "Indian Parrot", 3, "Male", "Talkative green parrot, can say a few words.", "AVAILABLE", bird);
		animal("Snowy", "Lovebird", 1, "Female", "Colourful and cheerful, comes with a cage.", "AVAILABLE", bird);
		animal("Bunny", "Holland Lop", 1, "Female", "Soft and friendly rabbit, eats vegetables.", "AVAILABLE", rabbit);
		animal("Goldie", "Goldfish", 1, "Male", "Easy to care for, comes with a small tank.", "AVAILABLE", fish);

		request(demo, daisy, "I have a big house with a garden and would love to adopt Daisy.", "PENDING", 6);
		request(amit, kitty, "I live in a flat and Kitty is perfect for me.", "APPROVED", 16);
	}

	private User user(String name, String email, String password, String role) {
		User u = new User();
		u.setName(name);
		u.setEmail(email);
		u.setPassword(encoder.encode(password));
		u.setPhone("9000000000");
		u.setRole(role);
		return users.save(u);
	}

	private Category category(String name) {
		Category c = new Category();
		c.setName(name);
		return categories.save(c);
	}

	private Animal animal(String name, String breed, int age, String gender, String description, String status, Category category) {
		Animal a = new Animal();
		a.setName(name);
		a.setBreed(breed);
		a.setAge(age);
		a.setGender(gender);
		a.setDescription(description);
		a.setStatus(status);
		a.setCategory(category);
		return animals.save(a);
	}

	private void request(User user, Animal animal, String message, String status, int daysAgo) {
		AdoptionRequest r = new AdoptionRequest();
		r.setUser(user);
		r.setAnimal(animal);
		r.setMessage(message);
		r.setStatus(status);
		r.setRequestDate(LocalDate.now().minusDays(daysAgo));
		requests.save(r);
	}
}
