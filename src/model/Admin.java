package model;

/** Admin / AJK reviewer account: reviews the pending queue. */
public class Admin extends User {
    public Admin(String id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public String[] getMenuOptions() {
        return new String[] { "Pending Review Queue" };
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
