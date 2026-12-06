import java.util.Scanner;
import java.util.StringTokenizer;

public class Parser {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        System.out.print("Enter Tokens: ");
        String line = input.nextLine();

        StringTokenizer tokenizer = new StringTokenizer(line);
        boolean correct = false;

        if (tokenizer.countTokens() == 5) {
            correct = tokenizer.nextToken().equals("<data_type>")
                    && tokenizer.nextToken().equals("<identifier>")
                    && tokenizer.nextToken().equals("<assignment_operator>")
                    && tokenizer.nextToken().equals("<value>")
                    && tokenizer.nextToken().equals("<delimiter>");
        }

        if (correct) {
            System.out.println("Syntax is Correct!");
        } else {
            System.out.println("Syntax is Error!");
        }
    }
}
