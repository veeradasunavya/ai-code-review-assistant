// Intentionally flawed sample used to demonstrate the review engine.
public class BadExample {

    private String password = "superSecret123"; // hardcoded secret

    public void process(int value) {
        if (value > 42) { // magic number
            System.out.println("big value"); // console output
        }
        try {
            risky();
        } catch (Exception e) {
        }
        // TODO: handle edge cases
    }

    private void risky() throws Exception {
        throw new Exception("boom");
    }
}
