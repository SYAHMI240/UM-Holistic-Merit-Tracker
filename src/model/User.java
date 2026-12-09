package model;

/** Abstract parent of all accounts (Hierarchy B). Subclasses override getMenuOptions(). */
public abstract class User {
    private String id;
    private String name;
    private String password;

    public User(String id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    /** Menu / tab names this role is allowed to see. */
    public abstract String[] getMenuOptions();

    /** Role tag stored in users.txt: "STUDENT" or "ADMIN". */
    public abstract String getRole();

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPassword() { return password; }
}
