import java.awt.GridLayout;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.PlainDocument;

/** Displays a welcome form. */
public class Main {
  /**
   * Creates and displays the registration form.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    // Create the frame
    JFrame frame = new JFrame("A Welcoming App...");
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.setSize(250, 250);
    frame.setLayout(new GridLayout(4, 2));
    frame.setResizable(false);

    // Create components
    JLabel firstNameLabel = new JLabel("First Name:");
    JTextField firstNameField = new LimitedTextField(9);

    firstNameLabel.setLabelFor(firstNameField);

    JLabel lastNameLabel = new JLabel("Last Name:");
    JTextField lastNameField = new LimitedTextField(6);
    lastNameLabel.setLabelFor(lastNameField);

    JLabel studentNumberLabel = new JLabel("Student Number:");
    JTextField studentNumberField = new LimitedTextField(10);
    studentNumberLabel.setLabelFor(studentNumberField);

    JButton submitButton = new JButton("Submit");

    // Add components to frame
    frame.add(firstNameLabel);
    frame.add(firstNameField);
    frame.add(lastNameLabel);
    frame.add(lastNameField);
    frame.add(studentNumberLabel);
    frame.add(studentNumberField);
    frame.add(new JLabel()); // Empty cell
    frame.add(submitButton);

    // Add action listener to the button
    submitButton.addActionListener(e -> {
      String firstName = firstNameField.getText();
      String lastName = lastNameField.getText();

      if (firstName.isEmpty() || lastName.isEmpty()) {
        JOptionPane.showMessageDialog(
            frame,
            "Please enter both your first and last name.",
            "Error",
            JOptionPane.ERROR_MESSAGE);
      } else {
        try {
          // Create a temporary file
          File tempFile = File.createTempFile("names", ".txt");
          tempFile.deleteOnExit(); // Ensure the file is deleted when the program exits

          // Save the names to the temporary file using StandardCharsets.US_ASCII encoding
          OutputStreamWriter osw;
          try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            osw = new OutputStreamWriter(fos, StandardCharsets.US_ASCII);

            BufferedWriter writer = new BufferedWriter(osw);
            writer.write(firstName + " " + lastName);
            writer.close();
          }

          // Load the names from the temporary file
          InputStreamReader isr;
          String fullName;
          try (FileInputStream fis = new FileInputStream(tempFile)) {
            isr = new InputStreamReader(fis, StandardCharsets.US_ASCII);

            BufferedReader reader = new BufferedReader(isr);
            fullName = reader.readLine();
            reader.close();
          }

          // do something with student number
          int studentNumber = Integer.parseInt(studentNumberField.getText());

          JOptionPane.showMessageDialog(
              frame, "Welcome, " + fullName + "\n(" + studentNumber + ")!");
        } catch (Exception ex) {
          ex.printStackTrace();
          JOptionPane.showMessageDialog(
              frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
      }
    });

    // Make the frame visible
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }

  private static class LimitedTextField extends JTextField {
    private final int limit;

    LimitedTextField(int limit) {
      super();
      this.limit = limit;
    }

    @Override
    protected Document createDefaultModel() {
      return new LimitDocument();
    }

    private class LimitDocument extends PlainDocument {

      @Override
      public void insertString(int offset, String str, AttributeSet attr)
          throws BadLocationException {
        if (str == null) {
          return;
        }

        if (str.equals(" ")) {
          return;
        }

        if (getLength() + str.length() <= limit) {
          if (offset == 0) {
            super.insertString(offset, str.toUpperCase(), attr);
          } else {
            super.insertString(offset, str, attr);
          }
        }
      }
    }
  }
}