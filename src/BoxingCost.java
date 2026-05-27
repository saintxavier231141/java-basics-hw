public class BoxingCost {

    static long sumWithBoxing(Integer[] values) {
        long sum = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == null) {
                throw new IllegalArgumentException("null element at index " + i);
            }
            sum += values[i];
        }
        return sum;
    }

    static long sumWithoutBoxing(int[] values) {
        long sum = 0;
        for (int i = 0; i < values.length; i++) {
            sum += values[i];
        }
        return sum;
    }

    static int[] toIntArray(Integer[] values) {
        int[] result = new int[values.length];
        for (int i = 0; i < values.length; i++) {
            if (values[i] == null) {
                throw new IllegalArgumentException("null element at index " + i);
            }
            result[i] = values[i];
        }
        return result;
    }

    public static void main(String[] args) {
        Integer[] boxed = {1, 2, 3, 4, 5, 10, 20};
        int[] primitive = toIntArray(boxed);

        long s1 = sumWithBoxing(boxed);
        long s2 = sumWithoutBoxing(primitive);
        System.out.println("sumWithBoxing    = " + s1);
        System.out.println("sumWithoutBoxing = " + s2);
        System.out.println("суммы совпадают: " + (s1 == s2));
        assert s1 == s2 : "суммы должны совпадать";

        Integer[] withNull = {1, 2, null, 4};

        try {
            toIntArray(withNull);
            System.out.println("ОШИБКА: toIntArray не кинул исключение");
        } catch (IllegalArgumentException e) {
            System.out.println("toIntArray бросил IllegalArgumentException: " + e.getMessage());
        }

        try {
            sumWithBoxing(withNull);
            System.out.println("ОШИБКА: sumWithBoxing не кинул исключение");
        } catch (IllegalArgumentException e) {
            System.out.println("sumWithBoxing бросил IllegalArgumentException: " + e.getMessage());
        }
    }
}
