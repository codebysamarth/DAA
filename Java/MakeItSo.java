public class MakeItSo {
    public static void main(String[] args) {
        System.out.println("I am Z87534");
        System.out.println(args.length + " arguments:");
        for (String arg : args) {
            System.out.println("* " + arg);
        }
    }
}