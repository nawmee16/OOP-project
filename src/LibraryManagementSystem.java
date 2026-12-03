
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