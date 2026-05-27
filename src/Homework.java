import java.util.function.DoubleUnaryOperator;

public class Homework {

    public static void main(String[] args) {
        double res = calcIntegral(1, 2, x -> x * 2, 0.1);
        System.out.println(res);

        double r1 = calcIntegral(0, 1, x -> x, 0.0001);
        System.out.println("интеграл x на [0,1] (~0.5): " + r1);
        assert Math.abs(r1 - 0.5) < 1e-3;

        double r2 = calcIntegral(0, Math.PI, Math::sin, 0.0001);
        System.out.println("интеграл sin на [0,pi] (~2): " + r2);
        assert Math.abs(r2 - 2.0) < 1e-3;

        double r3 = calcIntegral(1, 2, x -> x * 2, 0.001);
        System.out.println("интеграл 2x на [1,2] (~3): " + r3);
        assert Math.abs(r3 - 3.0) < 1e-2;

        try {
            calcIntegral(0, 1, x -> x, -0.1);
            System.out.println("ОШИБКА: ожидали исключение для delta<=0");
        } catch (IllegalArgumentException e) {
            System.out.println("delta<=0: " + e.getMessage());
        }

        try {
            calcIntegral(2, 1, x -> x, 0.1);
            System.out.println("ОШИБКА: ожидали исключение для a>b");
        } catch (IllegalArgumentException e) {
            System.out.println("a>b: " + e.getMessage());
        }
    }

    private static double calcIntegral(double a, double b, DoubleUnaryOperator function, double delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("delta должна быть > 0");
        }
        if (a > b) {
            throw new IllegalArgumentException("a должно быть <= b");
        }

        double sum = 0;
        double x = a;
        while (x < b) {
            double step = delta;
            if (x + step > b) {
                step = b - x;
            }
            sum += function.applyAsDouble(x) * step;
            x += step;
        }
        return sum;
    }
}
