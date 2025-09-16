import ua.model.Post;
import ua.util.PostUtils;
import ua.model.User;

import java.time.LocalDate;

public class Main{
    public static void main(String[] args) {

        // 1️⃣ Створюємо користувачів
        User user1 = new User("Ivan", "ivan@example.com", LocalDate.now());
        User user2 = new User("Anna", "anna@example.com", LocalDate.now());

        System.out.println("Users:");
        System.out.println(user1);
        System.out.println(user2);

        // 2️⃣ Створюємо пости
        Post post1 = new Post(user1, "Hello world!", "2025-09-16");
        Post post2 = new Post(user2, "This is my first post","2025-09-16");

        System.out.println("\nPosts:");
        System.out.println(post1);
        System.out.println(post2);

        // 3️⃣ Перевірка форматування і валідації через PostUtils
        String formattedName = PostUtils.formatName("  ivan  ");
        System.out.println("\nFormatted name: " + formattedName);


        // 4️⃣ Демонстрація сеттерів і валідації
        try {
            post1.setContent("");  // invalid content
        } catch (IllegalArgumentException e) {
            System.out.println("Caught exception for invalid post content: " + e.getMessage());
        }

        // 5️⃣ equals і hashCode
        Post anotherPost = new Post(user1, "Hello world!", "2025-09-16");
        System.out.println("\npost1 equals anotherPost? " + post1.equals(anotherPost));
        System.out.println("post1 hashCode: " + post1.hashCode());
        System.out.println("anotherPost hashCode: " + anotherPost.hashCode());
    }
}
