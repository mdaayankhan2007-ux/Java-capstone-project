
import java.util.*;
import java.util.stream.Collectors;




class LibraryException extends Exception {
    public LibraryException(String message) {
        super(message);
    }
}

class ItemNotFoundException extends LibraryException {
    public ItemNotFoundException(String message) {
        super(message);
    }
}

class MemberNotFoundException extends LibraryException {
    public MemberNotFoundException(String message) {
        super(message);
    }
}

class ItemNotAvailableException extends LibraryException {
    public ItemNotAvailableException(String message) {
        super(message);
    }
}

class BorrowLimitExceededException extends LibraryException {
    public BorrowLimitExceededException(String message) {
        super(message);
    }
}

class ItemNotOnLoanException extends LibraryException {
    public ItemNotOnLoanException(String message) {
        super(message);
    }
}




interface Borrowable {
    boolean isBorrowable();
}



abstract class LibraryItem {
    int duedate;
    private String id;
    private String title;

    public LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public abstract int findFine(int today);

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
}


// ================= BOOK =================

class Book extends LibraryItem implements Borrowable {
    private String author;
    public boolean isBorrowed;

    public Book(String id, String title, String author) {
        super(id, title);
        this.author = author;
    }
    public int getDueDate() {
        return duedate;
    }
    public String getAuthor() {
        return author;
    }
    public boolean isBorrowable() {
        return true;
    }
    public int findFine(int today) {
        if (isBorrowed) {
            int dayslate = Math.max(0, today - duedate);
            return dayslate * 2;
        } else {
            return 0;
        }
    }
}


class Magazine extends LibraryItem implements Borrowable {
    private String issue;
    public boolean isBorrowed;
    public Magazine(String id, String title, String issue) {
        super(id, title);
        this.issue = issue;
    }
    public int getDueDate() {
        return duedate;
    }
    public String getIssue() {
        return issue;
    }

    public boolean isBorrowable() {
        return true;
    }

    public int findFine(int today) {
        if (isBorrowed) {
            int dayslate = Math.max(0, today - duedate);
            return dayslate;
        } else {
            return 0;
        }
    }
}


class ReferenceBook extends LibraryItem {
    private String author;

    public ReferenceBook(String id, String title, String author) {
        super(id, title);
        this.author = author;
    }

    public String getAuthor() {
        return author;
    }
    public int findFine(int today) {
        return 0;
    }
}



class Member {
    String id;
    String name;
    int noOfItems;

    int maxItem;
    int loanPeriod;

    List<LibraryItem> items;

    public Member(String id, String name) {
        this.id = id;
        this.name = name;
        noOfItems = 0;
        items = new ArrayList<>();
    }
    public String getId() {
        return id;
    }

    public void addBorrowedItem(LibraryItem item) {
        items.add(item);
        noOfItems++;
    }
}




class Staff extends Member {
    public Staff(String id, String name) {
        super(id, name);
        maxItem = 4;
        loanPeriod = 21;
    }
}



class Student extends Member {
    public Student(String id, String name) {
        super(id, name);
        maxItem = 3;
        loanPeriod = 14;
    }
}




class Faculty extends Member {
    public Faculty(String id, String name) {
        super(id, name);
        maxItem = 5;
        loanPeriod = 30;
    }
}




class Main {

    List<LibraryItem> items;
    int noOfItems = 0;
    int noOfMembers = 0;

    List<Member> members;

    int today = 0;

    Map<LibraryItem, String> mpp;

    public Main() {
        items = new ArrayList<>();
        members = new ArrayList<>();
        mpp = new HashMap<>();
    }

    public void addBook(String id, String title, String author) {
        items.add(new Book(id, title, author));
        noOfItems++;
        System.out.println("OK");
    }


    public void addMagazine(String id, String title, String issue) {
        items.add(new Magazine(id, title, issue));
        noOfItems++;
        System.out.println("OK");
    }


    public void addReference(String id, String title, String author) {
        items.add(new ReferenceBook(id, title, author));
        noOfItems++;
        System.out.println("OK");
    }


    public void addMember(String id, String name, String type) {

        if (type.equalsIgnoreCase("Student")) {
            members.add(new Student(id, name));
        }
        else if (type.equalsIgnoreCase("Staff")) {
            members.add(new Staff(id, name));
        }
        else if (type.equalsIgnoreCase("Faculty")) {
            members.add(new Faculty(id, name));
        }

        noOfMembers++;
        System.out.println("OK");
    }


    public void borrowItem(String memberId, String itemId)
            throws LibraryException {
        int c = 0;
        int c2 = 0;

        Member mb = null;
        LibraryItem it = null;
        for (Member m : members) {
            if (m.getId().equals(memberId)) {

                c = 1;
                if (m.noOfItems >= m.maxItem) {
                    throw new BorrowLimitExceededException(
                            memberId + " has reached the limit of " + m.maxItem);
                }
                mb = m;
                break;
            }
        }

        if (c == 0) {
            throw new MemberNotFoundException(
                    "member " + memberId + " not found");
        }
        for (LibraryItem i : items) {

            if (i.getId().equals(itemId)) {

                c2 = 1;

                if (i instanceof Book) {

                    Book b = (Book) i;

                    if (b.isBorrowed) {
                        throw new ItemNotAvailableException(
                                itemId + " is on loan");
                    }
                }
                else if (i instanceof Magazine) {
                    Magazine mag = (Magazine) i;

                    if (mag.isBorrowed) {
                        throw new ItemNotAvailableException(
                                 itemId + " is on loan");
                    }
                }

                else if (i instanceof ReferenceBook) {
                    throw new ItemNotAvailableException(
                             itemId + " cannot be borrowed");
                }
                it = i;
                break;
            }
        }

        if (c2 == 0) {
            throw new ItemNotFoundException(
                    "item " + itemId + " not found");
        }
        mpp.put(it, mb.getId());
        if (it instanceof Book) {

            Book b = (Book) it;

            b.duedate = today + mb.loanPeriod;
            b.isBorrowed = true;

            mb.addBorrowedItem(b);

            System.out.println("OK due on day " + b.duedate);
        }

        else if (it instanceof Magazine) {

            Magazine mag = (Magazine) it;

            mag.duedate = today + mb.loanPeriod;
            mag.isBorrowed = true;

            mb.addBorrowedItem(mag);

            System.out.println("OK due on day " + mag.duedate);
        }
    }


    public void returnItem(String itemId) throws LibraryException {

        int c2 = 0;
        LibraryItem it = null;
        Member mb = null;

        for (LibraryItem i : items) {

            if (i.getId().equals(itemId)) {
                c2 = 1;

                if (i instanceof Book) {
                    Book b = (Book) i;

                    if (!b.isBorrowed) {
                        throw new ItemNotOnLoanException(
                                itemId + " is not on loan");
                    }
                }

                else if (i instanceof Magazine) {
                    Magazine mag = (Magazine) i;

                    if (!mag.isBorrowed) {
                        throw new ItemNotOnLoanException(
                                itemId + " is not on loan");
                    }
                }

                else if (i instanceof ReferenceBook) {
                    throw new ItemNotAvailableException(
                              itemId + " cannot be borrowed");
                }

                it = i;
                break;
            }
        }

        if (c2 == 0) {
            throw new ItemNotFoundException(
                    "item " + itemId + " not found");
        }

        String memberId = mpp.get(it);

        for (Member m : members) {

            if (m.getId().equals(memberId)) {
                mb = m;
                break;
            }
        }
        // CALCULATE FINE BEFORE CHANGING STATUS

        int fine = it.findFine(today);


        // UPDATE STATUS AND REMOVE FROM MEMBER

        if (it instanceof Book) {

            Book b = (Book) it;

            b.isBorrowed = false;

            mb.items.remove(b);
            mb.noOfItems--;

            System.out.println("OK fine " + fine);
        }

        else if (it instanceof Magazine) {

            Magazine mag = (Magazine) it;

            mag.isBorrowed = false;

            mb.items.remove(mag);
            mb.noOfItems--;

            System.out.println("OK fine " + fine);
        }

        mpp.remove(it);
    }




    public void advanceDays(int days) {

        today += days;

        System.out.println("OK today is day " + today);
    }



    public void search(String text) {

        ArrayList<LibraryItem> matchedItems = new ArrayList<>();

        for (LibraryItem i : items) {

            if (i.getTitle().toLowerCase().contains(text.toLowerCase())) {
                matchedItems.add(i);
            }
        }



        matchedItems.sort(
                Comparator.comparing(
                        LibraryItem::getTitle,
                        String.CASE_INSENSITIVE_ORDER
                )
        );


        if (matchedItems.size() == 0) {
            System.out.println("NONE");
            return;
        }


        for (LibraryItem i : matchedItems) {

            if (i instanceof Book) {
                System.out.println(i.getId() + "|BOOK|" + i.getTitle());
            }

            else if (i instanceof ReferenceBook) {
                System.out.println(i.getId() + "|REFERENCE|" + i.getTitle());
            }

            else if (i instanceof Magazine) {
                System.out.println(i.getId() + "|MAGAZINE|" + i.getTitle());
            }
        }
    }


    // LOANS

    public void loans(String memberId) throws LibraryException {

        int c = 0;
        Member mb = null;


        for (Member m : members) {
            if (m.getId().equals(memberId)) {

                c = 1;
                mb = m;
                break;
            }
        }

        if (c == 0) {
            throw new MemberNotFoundException(
                    "member " + memberId + " not found");
        }


        // SORT BY DUE DATE, THEN ITEM ID

        ArrayList<LibraryItem> sorteditems =
                mb.items.stream()
                        .sorted(
                                Comparator.comparingInt(
                                        (LibraryItem l) -> l.duedate)
                                        .thenComparing(LibraryItem::getId)
                        )
                        .collect(Collectors.toCollection(ArrayList::new));


        if (sorteditems.size() == 0) {
            System.out.println("NONE");
            return;
        }

        for (LibraryItem i : sorteditems) {

            System.out.println(
                    i.getId() + "|" +
                    i.getTitle() + "|" +
                    i.duedate);
        }
    }



    public void overdue() {

        ArrayList<LibraryItem> overdueItems = new ArrayList<>();


        for (LibraryItem i : mpp.keySet()) {

            if (today > i.duedate) {
                overdueItems.add(i);
            }
        }


        overdueItems.sort(
                Comparator.comparingInt(
                        (LibraryItem i) -> today - i.duedate
                )
                .reversed()
                .thenComparing(LibraryItem::getId)
        );


        if (overdueItems.size() == 0) {
            System.out.println("NONE");
            return;
        }


        for (LibraryItem i : overdueItems) {

            System.out.println(
                    i.getId() + "|" +
                    mpp.get(i) + "|" +
                    (today - i.duedate) + "|" +
                    i.findFine(today)
            );
        }
    }


    public void inventory() {

        if (items.size() == 0) {
            System.out.println("NONE");
            return;
        }


        ArrayList<LibraryItem> sortedItems = new ArrayList<>(items);

        sortedItems.sort(
                Comparator.comparing(LibraryItem::getId)
        );


        for (LibraryItem i : sortedItems) {

            if (i instanceof Book) {

                Book b = (Book) i;

                String status;

                if (b.isBorrowed) {
                    status = "ON_LOAN|" + mpp.get(b);
                } else {
                    status = "AVAILABLE";
                }

                System.out.println(
                        b.getId() + "|BOOK|" + status);
            }

            else if (i instanceof Magazine) {

                Magazine mag = (Magazine) i;

                String status;

                if (mag.isBorrowed) {
                    status = "ON_LOAN|" + mpp.get(mag);
                } else {
                    status = "AVAILABLE";
                }

                System.out.println(
                        mag.getId() + "|MAGAZINE|" + status);
            }

            else if (i instanceof ReferenceBook) {

                ReferenceBook ref = (ReferenceBook) i;

                System.out.println(
                        ref.getId() + "|REFERENCE|NOT_BORROWABLE");
            }
        }
    }


    // EXECUTE

    public void executeCommand() {

        Scanner sc = new Scanner(System.in);

        while (sc.hasNextLine()) {
            try {
                String input[] = sc.nextLine().split("\\s*\\|\\s*", -1);

                if (input[0].equalsIgnoreCase("ADD_BOOK")) {
                    addBook(input[1], input[2], input[3]);
                }

                else if (input[0].equalsIgnoreCase("ADD_MAGAZINE")) {
                    addMagazine(input[1], input[2], input[3]);
                }

                else if (input[0].equalsIgnoreCase("ADD_REFERENCE")) {
                    addReference(input[1], input[2], input[3]);
                }

                else if (input[0].equalsIgnoreCase("ADD_MEMBER")) {
                    addMember(input[1], input[2], input[3]);
                }

                else if (input[0].equalsIgnoreCase("BORROW")) {
                    borrowItem(input[1], input[2]);
                }

                else if (input[0].equalsIgnoreCase("RETURN")) {
                    returnItem(input[1]);
                }

                else if (input[0].equalsIgnoreCase("ADVANCE")) {
                    advanceDays(Integer.parseInt(input[1]));
                }

                else if (input[0].equalsIgnoreCase("SEARCH")) {
                    search(input[1]);
                }

                else if (input[0].equalsIgnoreCase("LOANS")) {
                    loans(input[1]);
                }

                else if (input[0].equalsIgnoreCase("OVERDUE")) {
                    overdue();
                }

                else if (input[0].equalsIgnoreCase("INVENTORY")) {
                    inventory();
                }

            }

            catch (LibraryException e) {
                System.out.println("ERROR " + e.getMessage());
            }
        }
    }

    public static void main(String args[]) {
        Main ex = new Main();
        ex.executeCommand();
    }
}
