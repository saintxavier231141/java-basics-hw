public class UserDemo {

    public static void main(String[] args) {
        User u1 = new User(1, "anna@mail.com", 20);
        User u2 = new User(1, "anna@mail.com", 20);
        User u3 = new User(2, "boris@mail.com", 35);

        System.out.println(u1);

        System.out.println("u1.equals(u1)          = " + u1.equals(u1));
        System.out.println("u1.equals(null)        = " + u1.equals(null));
        System.out.println("u1.equals(new Object) = " + u1.equals(new Object()));
        System.out.println("u1.equals(u2)          = " + u1.equals(u2));
        System.out.println("u1.equals(u3)          = " + u1.equals(u3));

        assert u1.equals(u1);
        assert !u1.equals(null);
        assert !u1.equals(new Object());
        assert u1.equals(u2);
        assert !u1.equals(u3);

        System.out.println("hashCode у u1 и u2 равны: " + (u1.hashCode() == u2.hashCode()));
        assert u1.hashCode() == u2.hashCode();

        System.out.println("toString содержит id=: " + u1.toString().contains("id="));
        assert u1.toString().contains("id=");

        try {
            new User(5, null, 20);
            System.out.println("ОШИБКА: ожидали InvalidFieldException");
        } catch (InvalidFieldException e) {
            System.out.println("поймали на email: " + e.getMessage());
        }

        try {
            User.parse("not_a_number", "x@mail.com", "20");
            System.out.println("ОШИБКА: ожидали InvalidFieldException");
        } catch (InvalidFieldException e) {
            System.out.println("поймали при parse: " + e.getMessage());
            System.out.println("причина (cause): " + e.getCause());
        }
    }
}
