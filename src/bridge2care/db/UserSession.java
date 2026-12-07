package bridge2care.db;

public class UserSession {
    public static int currentUserId = 0;
    public static String currentUserName = "";
    public static String currentUserEmail = "";
    public static String currentUserPhone = "";

    public static void clear() {
        currentUserId = 0;
        currentUserName = "";
        currentUserEmail = "";
        currentUserPhone = "";
    }
}
