import ua.model.Post;
import ua.model.User;
import ua.model.Comment;
import ua.model.FriendRequest;
import ua.util.PostUtils;
import ua.util.CommentUtils;
import ua.util.FriendRequestUtils;
import ua.exceptions.InvalidDataException;
import  ua.service.FileReaderService;
import java.util.List;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {

        // --- USERS ---
        User user1 = new User("Ivan", "ivan@example.com",LocalDate.of(2025,9,16));
        User user2 = new User("Anna", "anna@example.com", LocalDate.of(2025,9,16));

        System.out.println("Users:");
        System.out.println(user1);
        System.out.println(user2);

        // --- POSTS ---
        Post post1 = new Post(user1, "Hello world!", LocalDate.of(2025,9,16));
        Post post2 = new Post(user2, "This is my first post", LocalDate.of(2025,9,16));

        System.out.println("\nPosts:");
        System.out.println(post1);
        System.out.println(post2);

        // --- POST UTILS ---
        String formattedName = PostUtils.formatName("  ivan  ");
        System.out.println("\nFormatted name: " + formattedName);
        //System.out.println("Valid content check for post2: " + PostUtils.isValidContent(post2.getContent()));

        // Перевірка сеттера з помилкою
        try {
            post1.setContent("");  // invalid
        } catch (IllegalArgumentException e) {
            System.out.println("Caught exception for invalid post content: " + e.getMessage());
        }

        // equals & hashCode
        Post anotherPost = new Post(user1, "Hello world!", LocalDate.of(2025,9,16));
        System.out.println("\npost1 equals anotherPost? " + post1.equals(anotherPost));

        // --- COMMENTS ---
        Comment comment1 = new Comment("Post1", user2, "Nice post!", LocalDate.now());
        Comment comment2 = new Comment("Post1", user1, "Thanks!", LocalDate.now().minusDays(10));

        System.out.println("\nComments:");
        System.out.println(comment1);
        System.out.println(comment2);

        // --- COMMENT UTILS ---
        System.out.println("\nComment1 is recent? " + CommentUtils.isRecent(comment1.commentDate()));
        System.out.println("Comment2 is recent? " + CommentUtils.isRecent(comment2.commentDate()));
        System.out.println("Formatted comment1: " + CommentUtils.format(comment1));

        // --- FRIEND REQUESTS ---
        FriendRequest request = new FriendRequest(user1, user2, LocalDate.now(), "Let's be friends!");

        System.out.println("\nFriendRequest:");
        System.out.println(request);


        // --- FRIEND REQUEST UTILS ---
        System.out.println("\nFriendRequest is active? " + FriendRequestUtils.isActive(request));
        System.out.println("FriendRequest not self? " + FriendRequestUtils.isNotSelfRequest(user1, user2));
        System.out.println("Formatted request: " + FriendRequestUtils.format(request));

        FriendRequest.FriendRequestStatus requestStatus = FriendRequest.FriendRequestStatus.PENDING;
        switch (requestStatus) {
            case PENDING:
                System.out.println("The friend request is pending.");
                break;
            case ACCEPTED:
                System.out.println("The friend request has been accepted.");
                break;
            case DECLINED:
                System.out.println("The friend request has been declined.");
                break;
            case CANCELED:
                System.out.println("The friend request was canceled.");
                break;
        }

        FriendRequest.FriendRequestStatus requestStatus1 = FriendRequest.FriendRequestStatus.CANCELED;
        String message = switch (requestStatus1) {
            case PENDING -> "Pending request...";
            case ACCEPTED -> "Accepted request!";
            case DECLINED -> "Declined request!";
            case CANCELED -> "Canceled request.";
        };
        System.out.println("Switch expression message: " + message);


        // Перевірка помилкових даних
        try {
            new FriendRequest(user1, user1, LocalDate.now(), "Self request"); // не можна самому собі
        } catch (IllegalArgumentException e) {
            System.out.println("Caught exception for invalid FriendRequest: " + e.getMessage());
        }

        FileReaderService fileReaderService = new FileReaderService();

        try {
            String path = Main.class.getClassLoader().getResource("user.txt").getPath();
            List<User> users = fileReaderService.readUsersFromFile(path);
            System.out.println("Users from file:");
            for (User user : users) {
                System.out.println(user);
            }
        } catch (InvalidDataException e) {
            System.out.println("Error reading users: " + e.getMessage());
        }
    }
}
