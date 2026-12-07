package bridge2care.ui;

import java.awt.*;
import javax.swing.*;

public class CancellationHelper {

    public static String promptCancellationReason(Component parent, String itemTitle) {
        String[] reasons = {
            "Item unavailable",
            "Already donated",
            "Receiver not responding",
            "Donor not responding",
            "Donable item damaged",
            "Personal reasons",
            "Other"
        };

        JComboBox<String> cmbReason = new JComboBox<>(reasons);
        cmbReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTextField txtOtherNote = new JTextField();
        txtOtherNote.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.add(new JLabel("Cancelling: " + itemTitle));
        panel.add(new JLabel("Select Mandatory Cancellation Reason:"));
        panel.add(cmbReason);
        panel.add(new JLabel("Additional Remarks (required if 'Other'):"));
        panel.add(txtOtherNote);

        int result = JOptionPane.showConfirmDialog(
                parent,
                panel,
                "Confirm Cancellation",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String selected = cmbReason.getSelectedItem().toString();
            String note = txtOtherNote.getText().trim();
            if (selected.equals("Other") && note.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "Please enter a remark when selecting 'Other'.", "Reason Required", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return note.isEmpty() ? selected : selected + " (" + note + ")";
        }
        return null;
    }
}
