
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;



public class LibraryManagementSystem extends JFrame {

    private Library library;

    private JTable bookTable, memberTable, loanTable;
    private DefaultTableModel bookModel, memberModel, loanModel;

    public LibraryManagementSystem() {

        library = Library.loadData();

        setTitle("Library Management System");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createGUI();
        refreshTables();
    }
    private void createGUI() {

        JPanel mainPanel = new JPanel(new BorderLayout());

        JLabel heading = new JLabel(
                "LIBRARY MANAGEMENT SYSTEM",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(42, 62, 85));
        heading.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        mainPanel.add(heading, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        JPanel bookPanel = new JPanel(new BorderLayout());

        bookModel = new DefaultTableModel(
                new String[]{"ID", "Title", "Author", "Quantity", "Available"}, 0
        );

        bookTable = new JTable(bookModel);

        JButton addBook = new JButton("Add Book");
        JButton deleteBook = new JButton("Delete Book");

        JPanel bookButtons = new JPanel();
        bookButtons.add(addBook);
        bookButtons.add(deleteBook);

        bookPanel.add(new JScrollPane(bookTable), BorderLayout.CENTER);
        bookPanel.add(bookButtons, BorderLayout.SOUTH);

        addBook.addActionListener(e -> addBook());
        deleteBook.addActionListener(e -> deleteBook());

        // MEMBER TAB
        JPanel memberPanel = new JPanel(new BorderLayout());

        memberModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Email", "Phone"}, 0
        );

        memberTable = new JTable(memberModel);

        JButton addMember = new JButton("Register Member");
        JButton deleteMember = new JButton("Delete Member");

        JPanel memberButtons = new JPanel();
        memberButtons.add(addMember);
        memberButtons.add(deleteMember);

        memberPanel.add(new JScrollPane(memberTable), BorderLayout.CENTER);
        memberPanel.add(memberButtons, BorderLayout.SOUTH);

        addMember.addActionListener(e -> addMember());
        deleteMember.addActionListener(e -> deleteMember());

        // BORROW AND RETURN TAB
        JPanel loanPanel = new JPanel(new BorderLayout());

        loanModel = new DefaultTableModel(
                new String[]{"Loan ID", "Book", "Member", "Status"}, 0
        );

        loanTable = new JTable(loanModel);

        JButton borrowButton = new JButton("Borrow Book");
        JButton returnButton = new JButton("Return Book");

        JPanel loanButtons = new JPanel();
        loanButtons.add(borrowButton);
        loanButtons.add(returnButton);

        loanPanel.add(new JScrollPane(loanTable), BorderLayout.CENTER);
        loanPanel.add(loanButtons, BorderLayout.SOUTH);

        borrowButton.addActionListener(e -> borrowBook());
        returnButton.addActionListener(e -> returnBook());

        tabs.addTab("Books", bookPanel);
        tabs.addTab("Members", memberPanel);
        tabs.addTab("Borrow / Return", loanPanel);

        mainPanel.add(tabs, BorderLayout.CENTER);

        add(mainPanel);
    }
// BOOK OPERATIONS

    private void addBook() {

        JTextField title = new JTextField();
        JTextField author = new JTextField();
        JTextField quantity = new JTextField();

        Object[] fields = {
                "Book Title:", title,
                "Author:", author,
                "Quantity:", quantity
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Add New Book",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            try {
                if (title.getText().trim().isEmpty() ||
                        author.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("All fields are required.");
                }

                int qty = Integer.parseInt(quantity.getText().trim());

                if (qty <= 0) {
                    throw new IllegalArgumentException(
                            "Quantity must be greater than zero."
                    );
                }

                library.addBook(title.getText().trim(),
                        author.getText().trim(), qty);

                refreshTables();

                JOptionPane.showMessageDialog(this, "Book added successfully!");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid quantity.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void deleteBook() {

        int row = bookTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a book first.");
            return;
        }

        int id = (int) bookModel.getValueAt(row, 0);

        try {
            library.deleteBook(id);
            refreshTables();
            JOptionPane.showMessageDialog(this, "Book deleted successfully!");
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    //  MEMBER OPERATIONS

    private void addMember() {

        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JTextField phone = new JTextField();

        Object[] fields = {
                "Member Name:", name,
                "Email:", email,
                "Phone:", phone
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Register Member",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            if (name.getText().trim().isEmpty() ||
                    email.getText().trim().isEmpty() ||
                    phone.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this, "Please fill in all fields."
                );
                return;
            }

            library.addMember(
                    name.getText().trim(),
                    email.getText().trim(),
                    phone.getText().trim()
            );

            refreshTables();

            JOptionPane.showMessageDialog(
                    this, "Member registered successfully!"
            );
        }
    }

    private void deleteMember() {

        int row = memberTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a member first.");
            return;
        }

        int id = (int) memberModel.getValueAt(row, 0);

        try {
            library.deleteMember(id);
            refreshTables();
            JOptionPane.showMessageDialog(this, "Member deleted successfully!");
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }