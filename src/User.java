import java.util.Objects;

public final class User {

    private final long id;
    private final String email;
    private final int age;

    public User(long id, String email, int age) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new InvalidFieldException("плохой email: " + email);
        }
        if (age < 0) {
            throw new InvalidFieldException("возраст не может быть отрицательным: " + age);
        }
        this.id = id;
        this.email = email;
        this.age = age;
    }

    public static User parse(String id, String email, String age) {
        try {
            long parsedId = Long.parseLong(id);
            int parsedAge = Integer.parseInt(age);
            return new User(parsedId, email, parsedAge);
        } catch (NumberFormatException e) {
            throw new InvalidFieldException("не получилось распарсить id или age", e);
        }
    }

    public long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public int getAge() {
        return age;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id && age == user.age && email.equals(user.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email, age);
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", email='" + email + "', age=" + age + "}";
    }
}
