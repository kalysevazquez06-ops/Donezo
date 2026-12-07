import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.List;

//main window
public class DonezoApp extends JFrame {

    //statuses for the dropdown
    private static final String[] STATUSES = {"To Do", "In Progress", "Done"};

    //handles all database work
    private final TaskDatabase db = new TaskDatabase();

    //screen controls
    private final JTextField titleField = new JTextField(25);
    private final JComboBox<String> statusBox = new JComboBox<>(STATUSES);
    private final JLabel messageLabel = new JLabel(" ");  //bottom message
    private final DefaultTableModel tableModel;           //table data
    private final JTable table;

    //build the window
    public DonezoApp() {
        super("Donezo - To-Do List");   //title bar text

        //make sure the table exists first
        try {
            db.createTableIfNeeded();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null,
                    "Donezo could not open its database, so it has to close.\n\n"
                            + "Details: " + ex.getMessage() + "\n\n"
                            + "Tip: make sure the SQLite driver .jar file is in the lib folder "
                            + "and is included when you run the app (see README.md).",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        //readonly table, editing up top 
        String[] columnNames = {"ID", "Task", "Status", "Created"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable();

        setLayout(new BorderLayout());

        JPanel north = new JPanel(new BorderLayout());
        north.add(buildHeader(), BorderLayout.NORTH);
        north.add(buildControls(), BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        //scrollbar for long lists
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        add(scrollPane, BorderLayout.CENTER);

        messageLabel.setBorder(BorderFactory.createEmptyBorder(8, 14, 10, 14));
        add(messageLabel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });

        //window settings
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  //closing ends the program
        setSize(720, 520);
        setMinimumSize(new Dimension(620, 400));
        setLocationRelativeTo(null);                     //centers

        loadTasks();
    }

    //top banner
    private JPanel buildHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        header.setBackground(new Color(31, 111, 120));   //teal

        JLabel title = new JLabel("Donezo");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Your simple daily to-do list");
        subtitle.setForeground(new Color(220, 240, 240));

        header.add(title);
        header.add(subtitle);
        return header;
    }

    //text box, dropdown, buttons
    private JPanel buildControls() {
        //top row: text box + dropdown
        JPanel formRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        formRow.add(new JLabel("Task:"));
        formRow.add(titleField);
        formRow.add(new JLabel("Status:"));
        formRow.add(statusBox);

        //buttons
        JButton addButton = new JButton("Add Task");
        JButton updateButton = new JButton("Update Selected");
        JButton doneButton = new JButton("Mark as Done");
        JButton deleteButton = new JButton("Delete Selected");
        JButton clearButton = new JButton("Clear");

        //buttsfunction 
        addButton.addActionListener(e -> addTask());
        updateButton.addActionListener(e -> updateSelectedTask());
        doneButton.addActionListener(e -> markSelectedDone());
        deleteButton.addActionListener(e -> deleteSelectedTask());
        clearButton.addActionListener(e -> clearForm());

        //enter key function
        titleField.addActionListener(e -> addTask());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttonRow.add(addButton);
        buttonRow.add(updateButton);
        buttonRow.add(doneButton);
        buttonRow.add(deleteButton);
        buttonRow.add(clearButton);

        JPanel controls = new JPanel(new BorderLayout());
        controls.setBorder(BorderFactory.createEmptyBorder(10, 8, 8, 8));
        controls.add(formRow, BorderLayout.NORTH);
        controls.add(buttonRow, BorderLayout.CENTER);
        return controls;
    }

    //table looks
    private void styleTable() {
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);  //one row at a time
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        //column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);

        //grey out done tasks
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component cell = super.getTableCellRendererComponent(
                        t, value, isSelected, hasFocus, row, column);
                String status = (String) t.getValueAt(row, 2);
                if (!isSelected) {
                    cell.setForeground("Done".equals(status) ? Color.GRAY : Color.BLACK);
                }
                return cell;
            }
        });
    }

    private void loadTasks() {
        try {
            List<Task> tasks = db.getAllTasks();
            tableModel.setRowCount(0);   //clear old rows
            for (Task task : tasks) {
                tableModel.addRow(new Object[]{
                        task.getId(), task.getTitle(), task.getStatus(), task.getCreatedAt()});
            }
            showMessage(tasks.size() + " task(s) loaded.");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    //create
    private void addTask() {
        String title = titleField.getText().trim();   //cuts extra spaces

        //no empty names
        if (title.isEmpty()) {
            showWarning("Please type a task name before adding it.");
            return;   //nothing saves
        }

        try {
            db.addTask(title, (String) statusBox.getSelectedItem());
            clearForm();
            loadTasks();
            showMessage("Task added.");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    //update
    private void updateSelectedTask() {
        int id = getSelectedTaskId();
        if (id == -1) {
            showWarning("Please click a task in the table first.");
            return;
        }

        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showWarning("The task name cannot be empty.");
            return;
        }

        try {
            db.updateTask(id, title, (String) statusBox.getSelectedItem());
            clearForm();
            loadTasks();
            showMessage("Task updated.");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    //mark done
    private void markSelectedDone() {
        int id = getSelectedTaskId();
        if (id == -1) {
            showWarning("Please click a task in the table first.");
            return;
        }

        try {
            db.markDone(id);
            clearForm();
            loadTasks();
            showMessage("Task marked as done.");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    //delete
    private void deleteSelectedTask() {
        int id = getSelectedTaskId();
        if (id == -1) {
            showWarning("Please click a task in the table first.");
            return;
        }

        //ask first
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete this task? This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;   //clicked no
        }

        try {
            db.deleteTask(id);
            clearForm();
            loadTasks();
            showMessage("Task deleted.");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    //id of the selected row
    private int getSelectedTaskId() {
        int row = table.getSelectedRow();   //-1 means nothing selected
        if (row == -1) {
            return -1;
        }
        return (Integer) tableModel.getValueAt(row, 0);   //column 0 is the id
    }

    //selected row into the form
    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return;
        }
        titleField.setText((String) tableModel.getValueAt(row, 1));
        statusBox.setSelectedItem(tableModel.getValueAt(row, 2));
    }

    //reset the form
    private void clearForm() {
        titleField.setText("");
        statusBox.setSelectedIndex(0);
        table.clearSelection();
        titleField.requestFocusInWindow();   //cursor back in the box
    }

    //bottom message
    private void showMessage(String text) {
        messageLabel.setText(text);
    }

    //warning popup
    private void showWarning(String text) {
        JOptionPane.showMessageDialog(this, text, "Check your input", JOptionPane.WARNING_MESSAGE);
    }

    //error window
    private void showDatabaseError(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Something went wrong with the database.\n\nDetails: " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        showMessage("Database error. Please try again.");
    }

    //prog start
    public static void main(String[] args) {
        //opens the window safely
        SwingUtilities.invokeLater(() -> {
            //normal program look
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                //failsafe - revert to default
            }
            new DonezoApp().setVisible(true);
        });
    }
}
