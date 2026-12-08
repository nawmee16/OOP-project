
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
    //  BORROW OPERATION

    private void borrowBook() {

        ArrayList<Book> availableBooks = library.getAvailableBooks();
        ArrayList<Member> members = library.getMembers();

        if (availableBooks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No books available.");
            return;
        }

        if (members.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Register a member first.");
            return;
        }

        JComboBox<Book> bookChoice = new JComboBox<>();

        for (Book book : availableBooks) {
            bookChoice.addItem(book);
        }

        JComboBox<Member> memberChoice = new JComboBox<>();

        for (Member member : members) {
            memberChoice.addItem(member);
        }

        Object[] fields = {
                "Select Book:", bookChoice,
                "Select Member:", memberChoice
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Borrow Book",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            Book book = (Book) bookChoice.getSelectedItem();
            Member member = (Member) memberChoice.getSelectedItem();

            if (book != null && member != null) {

                try {
                    library.borrowBook(book.getId(), member.getId());
                    refreshTables();

                    JOptionPane.showMessageDialog(
                            this, "Book borrowed successfully!"
                    );
                } catch (IllegalStateException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        }
    }

    //  RETURN OPERATION

    private void returnBook() {

        int row = loanTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Select a borrowed book first."
            );
            return;
        }

        int loanId = (int) loanModel.getValueAt(row, 0);

        try {
            library.returnBook(loanId);
            refreshTables();

            JOptionPane.showMessageDialog(
                    this, "Book returned successfully!"
            );
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    //  TABLE REFRESH

    private void refreshTables() {

        bookModel.setRowCount(0);

        for (Book b : library.getBooks()) {

            bookModel.addRow(new Object[]{
                    b.getId(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getQuantity(),
                    b.getAvailable()
            });
        }

        memberModel.setRowCount(0);

        for (Member m : library.getMembers()) {

            memberModel.addRow(new Object[]{
                    m.getId(),
                    m.getName(),
                    m.getEmail(),
                    m.getPhone()
            });
        }

        loanModel.setRowCount(0);

        for (Loan l : library.getLoans()) {

            Book book = library.findBook(l.getBookId());
            Member member = library.findMember(l.getMemberId());

            loanModel.addRow(new Object[]{
                    l.getId(),
                    book == null ? "Deleted book" : book.getTitle(),
                    member == null ? "Deleted member" : member.getName(),
                    l.isReturned() ? "Returned" : "Borrowed"
            });
        }
    }

    //  MAIN METHOD

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LibraryManagementSystem().setVisible(true);
        });
    }
}


//  BOOK CLASS

class Book implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String title;
    private String author;
    private int quantity;
    private int available;

    public Book(int id, String title, String author, int quantity) {

        this.id = id;
        this.title = title;
        this.author = author;
        this.quantity = quantity;
        this.available = quantity;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getAvailable() {
        return available;
    }

    public void borrow() {

        if (available <= 0) {
            throw new IllegalStateException("Book is not available.");
        }

        available--;
    }

    public void giveBack() {

        if (available >= quantity) {
            throw new IllegalStateException("All copies are already available.");
        }

        available++;
    }

    @Override
    public String toString() {
        return title + " (Available: " + available + ")";
    }
}


//  MEMBER CLASS

class Member implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String email;
    private String phone;

    public Member(int id, String name, String email, String phone) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return name + " (ID: " + id + ")";
    }
}


//  LOAN CLASS

class Loan implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int bookId;
    private int memberId;
    private boolean returned;

    public Loan(int id, int bookId, int memberId) {

        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.returned = false;
    }

    public int getId() {
        return id;
    }

    public int getBookId() {
        return bookId;
    }

    public int getMemberId() {
        return memberId;
    }

    public boolean isReturned() {
        return returned;
    }

    public void setReturned(boolean returned) {
        this.returned = returned;
    }
}


//  LIBRARY CLASS

class Library implements Serializable {

    private static final long serialVersionUID = 1L;

    private ArrayList<Book> books = new ArrayList<>();
    private ArrayList<Member> members = new ArrayList<>();
    private ArrayList<Loan> loans = new ArrayList<>();

    private int bookCounter = 1;
    private int memberCounter = 1;
    private int loanCounter = 1;

    private static final String FILE_NAME = "library-data.ser";

    // Add book
    public void addBook(String title, String author, int quantity) {

        Book book = new Book(bookCounter++, title, author, quantity);

        books.add(book);
        saveData();
    }

    // Delete book
    public void deleteBook(int id) {

        Book book = findBook(id);

        if (book == null) {
            throw new IllegalStateException("Book not found.");
        }

        for (Loan loan : loans) {
            if (loan.getBookId() == id && !loan.isReturned()) {
                throw new IllegalStateException(
                        "Cannot delete a book that is currently borrowed."
                );
            }
        }

        books.remove(book);
        saveData();
    }
    // Add member
    public void addMember(String name, String email, String phone) {

        Member member = new Member(
                memberCounter++, name, email, phone
        );

        members.add(member);
        saveData();
    }

    // Delete member
    public void deleteMember(int id) {

        Member member = findMember(id);

        if (member == null) {
            throw new IllegalStateException("Member not found.");
        }

        for (Loan loan : loans) {
            if (loan.getMemberId() == id && !loan.isReturned()) {
                throw new IllegalStateException(
                        "Cannot delete a member with an unreturned book."
                );
            }
        }

        members.remove(member);
        saveData();
    }
    // Borrow book
    public void borrowBook(int bookId, int memberId) {

        Book book = findBook(bookId);
        Member member = findMember(memberId);

        if (book == null || member == null) {
            throw new IllegalStateException("Invalid book or member.");
        }

        book.borrow();

        Loan loan = new Loan(
                loanCounter++, bookId, memberId
        );

        loans.add(loan);
        saveData();
    }

    // Return book
    public void returnBook(int loanId) {

        for (Loan loan : loans) {

            if (loan.getId() == loanId) {

                if (loan.isReturned()) {
                    throw new IllegalStateException(
                            "This book has already been returned."
                    );
                }

                Book book = findBook(loan.getBookId());

                if (book == null) {
                    throw new IllegalStateException("Book not found.");
                }

                book.giveBack();
                loan.setReturned(true);

                saveData();
                return;
            }
        }

        throw new IllegalStateException("Loan record not found.");
    }

    // Find book by ID
    public Book findBook(int id) {

        for (Book book : books) {
            if (book.getId() == id) {
                return book;
            }
        }

        return null;
    }

    // Find member by ID
    public Member findMember(int id) {

        for (Member member : members) {
            if (member.getId() == id) {
                return member;
            }
        }

        return null;
    }

    // Get available books
    public ArrayList<Book> getAvailableBooks() {

        ArrayList<Book> availableBooks = new ArrayList<>();

        for (Book book : books) {
            if (book.getAvailable() > 0) {
                availableBooks.add(book);
            }
        }

        return availableBooks;
    }

    public ArrayList<Book> getBooks() {
        return books;
    }

    public ArrayList<Member> getMembers() {
        return members;
    }

    public ArrayList<Loan> getLoans() {
        return loans;
    }

    // Save data using serialization
    public void saveData() {

        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(FILE_NAME))) {

            out.writeObject(this);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    null, "Error saving data: " + e.getMessage()
            );
        }
    }

    // Load saved data
    public static Library loadData() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return new Library();
        }

        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(FILE_NAME))) {

            return (Library) in.readObject();

        } catch (IOException | ClassNotFoundException e) {

            JOptionPane.showMessageDialog(
                    null, "Could not load saved data: " + e.getMessage()
            );

            return new Library();
        }
    }
}