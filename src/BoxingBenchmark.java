public class BoxingBenchmark {

    public static void main(String[] args) {
        int n = 5_000_000;
        int repeat = 20;
        Integer[] boxed = new Integer[n];
        int[] primitive = new int[n];
        for (int i = 0; i < n; i++) {
            boxed[i] = i;
            primitive[i] = i;
        }

        BoxingCost.sumWithBoxing(boxed);
        BoxingCost.sumWithoutBoxing(primitive);

        long s1 = 0;
        long t1 = System.nanoTime();
        for (int k = 0; k < repeat; k++) {
            s1 = BoxingCost.sumWithBoxing(boxed);
        }
        long t2 = System.nanoTime();

        long s2 = 0;
        for (int k = 0; k < repeat; k++) {
            s2 = BoxingCost.sumWithoutBoxing(primitive);
        }
        long t3 = System.nanoTime();

        System.out.println("элементов: " + n + ", прогонов: " + repeat);
        System.out.println("с boxing:   sum=" + s1 + ", time=" + (t2 - t1) / 1_000_000.0 + " ms");
        System.out.println("без boxing: sum=" + s2 + ", time=" + (t3 - t2) / 1_000_000.0 + " ms");
    }
}
