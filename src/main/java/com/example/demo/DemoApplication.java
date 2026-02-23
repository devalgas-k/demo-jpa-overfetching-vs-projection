package com.example.demo;

import com.example.demo.domain.Article;
import com.example.demo.domain.Category;
import com.example.demo.repository.ArticleRepository;
import com.example.demo.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.IntStream;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	@Bean
	CommandLineRunner initData(ArticleRepository articleRepository, CategoryRepository categoryRepository) {
		return args -> {
			// Create Categories
			Set<Category> categories = new HashSet<>();
			for (int i = 1; i <= 5; i++) {
				Category category = new Category();
				category.setName("Category " + i);
				categories.add(categoryRepository.save(category));
			}

			// Create Articles with Categories
			String longContent = "This is a very long content used to demonstrate the cost of fetching unnecessary columns. ".repeat(100);
			IntStream.rangeClosed(1, 100).forEach(i -> {
				Article article = new Article();
				article.setTitle("Article Title " + i);
				article.setContent(longContent);
				article.setCategories(new HashSet<>(categories)); // Add all categories to each article for the demo
				articleRepository.save(article);
			});
		};
	}
}
